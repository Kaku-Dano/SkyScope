import java.time.LocalDate;

/**
 * Observation session for faint deep-sky objects (galaxies, nebulae, star clusters).
  * Heavily weights dark Bortle skies and low moonlight.
 */
public class DeepSkySession extends ObservationSession {
    private double targetMagnitude;

    public DeepSkySession(String sessionId, LocalDate date, ObservingSite site,
                          String targetObject, SkyConditions conditions, double targetMagnitude) {
        super(sessionId, date, site, targetObject, conditions);
        this.targetMagnitude = targetMagnitude;
    }

    public DeepSkySession(String sessionId, LocalDate date, ObservingSite site,
                          String targetObject, SkyConditions conditions) {
        this(sessionId, date, site, targetObject, conditions, 4.0);
    }

    public double getTargetMagnitude() {
        return targetMagnitude;
    }

    public void setTargetMagnitude(double targetMagnitude) {
        this.targetMagnitude = targetMagnitude;
    }

    @Override
    public double calculateScore() {
        double cloudPenalty = Math.round(getConditions().getCloudCoverPercent() * 0.65);
        double moonPenalty = Math.round(getConditions().getMoonIlluminationPercent() * 0.35);
        double bortlePenalty = (getSite().getBortleClass() - 1) * 5.0;
        double transBonus = getConditions().getTransparency() * 2.0;

        double raw = 86.0 - cloudPenalty - moonPenalty - bortlePenalty + transBonus;
        return clampScore(raw);
    }

    @Override
    public String getSessionType() {
        return "deep-sky";
    }

    @Override
    public String getScoreBreakdown() {
        long cloudPenalty = Math.round(getConditions().getCloudCoverPercent() * 0.65);
        long moonPenalty = Math.round(getConditions().getMoonIlluminationPercent() * 0.35);
        int bortlePenalty = (getSite().getBortleClass() - 1) * 5;
        int transBonus = getConditions().getTransparency() * 2;
        return String.format("Base 86 | Cloud -%d | Moon -%d | Bortle -%d | Transparency +%d | Mag %.1f => %.0f/100",
                cloudPenalty, moonPenalty, bortlePenalty, transBonus, targetMagnitude, calculateScore());
    }

    @Override
    public String getExtraMetricCsv() {
        return String.format("%.2f", targetMagnitude);
    }
}
