import java.time.LocalDate;

/**
 * Observation session for faint deep-sky objects (galaxies, nebulae, star clusters).
 * Heavily weights dark Bortle skies and low moonlight.
 */
public class DeepSkySession extends ObservationSession {
    // Apparent magnitude of the target object; not used in calculateScore().
    private double targetMagnitude;

    public DeepSkySession(String sessionId, LocalDate date, ObservingSite site,
                          String targetObject, SkyConditions conditions, double targetMagnitude) {
        super(sessionId, date, site, targetObject, conditions);
        this.targetMagnitude = targetMagnitude;
    }

    // Convenience overload defaulting magnitude to 4.0.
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
        // Round cloud and moon penalties to nearest integer before subtracting.
        double cloudPenalty = Math.round(getConditions().getCloudCoverPercent() * 0.65);
        double moonPenalty = Math.round(getConditions().getMoonIlluminationPercent() * 0.35);
        // Bortle 1 incurs 0 penalty; each class above 1 adds 5 points.
        double bortlePenalty = (getSite().getBortleClass() - 1) * 5.0;
        double transBonus = getConditions().getTransparency() * 2.0;

        double raw = 86.0 - cloudPenalty - moonPenalty - bortlePenalty + transBonus;
        // Clamp final score to parent-defined bounds.
        return clampScore(raw);
    }

    @Override
    public String getSessionType() {
        return "deep-sky";
    }

    @Override
    public String getScoreBreakdown() {
        // Recompute integer terms separately for formatted output.
        long cloudPenalty = Math.round(getConditions().getCloudCoverPercent() * 0.65);
        long moonPenalty = Math.round(getConditions().getMoonIlluminationPercent() * 0.35);
        int bortlePenalty = (getSite().getBortleClass() - 1) * 5;
        int transBonus = getConditions().getTransparency() * 2;
        return String.format("Base 86 | Cloud -%d | Moon -%d | Bortle -%d | Transparency +%d | Mag %.1f => %.0f/100",
                cloudPenalty, moonPenalty, bortlePenalty, transBonus, targetMagnitude, calculateScore());
    }

    @Override
    public String getExtraMetricCsv() {
        // Fixed two-decimal formatting for CSV export.
        return String.format("%.2f", targetMagnitude);
    }
}
