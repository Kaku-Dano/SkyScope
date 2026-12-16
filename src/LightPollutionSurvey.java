import java.time.LocalDate;

/**
 * Observation session for measuring skyglow baseline and atmospheric clarity (e.g., SQM-L survey).
 * Most sensitive to Bortle light-pollution class.
 */
public class LightPollutionSurvey extends ObservationSession {
    private double sqmReading;

    public LightPollutionSurvey(String sessionId, LocalDate date, ObservingSite site,
                                String targetObject, SkyConditions conditions, double sqmReading) {
        super(sessionId, date, site, targetObject, conditions);
        setSqmReading(sqmReading);
    }

    public LightPollutionSurvey(String sessionId, LocalDate date, ObservingSite site,
                                String targetObject, SkyConditions conditions) {
        this(sessionId, date, site, targetObject, conditions, 20.5);
    }

    public double getSqmReading() {
        return sqmReading;
    }

    public void setSqmReading(double sqmReading) {
        if (Double.isNaN(sqmReading) || sqmReading < 10.0 || sqmReading > 23.0) {
            throw new IllegalArgumentException("SQM reading must be between 10.0 and 23.0 mag/arcsec^2.");
        }
        this.sqmReading = sqmReading;
    }

    @Override
    public double calculateScore() {
        double cloudPenalty = Math.round(getConditions().getCloudCoverPercent() * 0.50);
        double moonPenalty = Math.round(getConditions().getMoonIlluminationPercent() * 0.25);
        double bortlePenalty = (getSite().getBortleClass() - 1) * 6.0;
        double transBonus = getConditions().getTransparency() * 2.0;

        double raw = 88.0 - cloudPenalty - moonPenalty - bortlePenalty + transBonus;
        return clampScore(raw);
    }

    @Override
    public String getSessionType() {
        return "light-pollution";
    }

    @Override
    public String getScoreBreakdown() {
        long cloudPenalty = Math.round(getConditions().getCloudCoverPercent() * 0.50);
        long moonPenalty = Math.round(getConditions().getMoonIlluminationPercent() * 0.25);
        int bortlePenalty = (getSite().getBortleClass() - 1) * 6;
        int transBonus = getConditions().getTransparency() * 2;
        return String.format("Base 88 | Cloud -%d | Moon -%d | Bortle -%d | Transparency +%d | SQM %.2f => %.0f/100",
                cloudPenalty, moonPenalty, bortlePenalty, transBonus, sqmReading, calculateScore());
    }

    @Override
    public String getExtraMetricCsv() {
        return String.format("%.2f", sqmReading);
    }
}
