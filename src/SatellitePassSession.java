import java.time.LocalDate;

/**
 * Observation session for artificial satellite passes (e.g., ISS, ETRSS-1).
 * Prioritizes low cloud cover and is more tolerant of moonlight and urban Bortle skies.
 */
public class SatellitePassSession extends ObservationSession {
    private int maxElevationDeg;

    public SatellitePassSession(String sessionId, LocalDate date, ObservingSite site,
                                String targetObject, SkyConditions conditions, int maxElevationDeg) {
        super(sessionId, date, site, targetObject, conditions);
        setMaxElevationDeg(maxElevationDeg);
    }

    public SatellitePassSession(String sessionId, LocalDate date, ObservingSite site,
                                String targetObject, SkyConditions conditions) {
        this(sessionId, date, site, targetObject, conditions, 65);
    }

    public int getMaxElevationDeg() {
        return maxElevationDeg;
    }

    public void setMaxElevationDeg(int maxElevationDeg) {
        if (maxElevationDeg < 0 || maxElevationDeg > 90) {
            throw new IllegalArgumentException("Max elevation must be between 0 and 90 degrees.");
        }
        this.maxElevationDeg = maxElevationDeg;
    }

    @Override
    public double calculateScore() {
        double cloudPenalty = Math.round(getConditions().getCloudCoverPercent() * 0.75);
        double moonPenalty = Math.round(getConditions().getMoonIlluminationPercent() * 0.10);
        double bortlePenalty = (getSite().getBortleClass() - 1) * 1.5;
        double transBonus = getConditions().getTransparency() * 2.0;

        double raw = 84.0 - cloudPenalty - moonPenalty - bortlePenalty + transBonus;
        return clampScore(raw);
    }

    @Override
    public String getSessionType() {
        return "satellite";
    }

    @Override
    public String getScoreBreakdown() {
        long cloudPenalty = Math.round(getConditions().getCloudCoverPercent() * 0.75);
        long moonPenalty = Math.round(getConditions().getMoonIlluminationPercent() * 0.10);
        double bortlePenalty = (getSite().getBortleClass() - 1) * 1.5;
        int transBonus = getConditions().getTransparency() * 2;
        return String.format("Base 84 | Cloud -%d | Moon -%d | Bortle -%.1f | Transparency +%d | MaxElev %d deg => %.0f/100",
                cloudPenalty, moonPenalty, bortlePenalty, transBonus, maxElevationDeg, calculateScore());
    }

    @Override
    public String getExtraMetricCsv() {
        return String.valueOf(maxElevationDeg);
    }
}
