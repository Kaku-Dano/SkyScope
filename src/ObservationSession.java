import java.time.LocalDate;

/**
 * Abstract base class for all astronomical observation sessions.
 * Subclasses override calculateScore() to provide polymorphic quality scoring (0-100).
 */
public abstract class ObservationSession {
    // Unique identifier for the session record.
    private String sessionId;
    // Date on which the observation occurred.
    private LocalDate date;
    // Location where the session was conducted.
    private ObservingSite site;
    // Observed object, pass, or survey label.
    private String targetObject;
    // Atmospheric and lunar conditions for the session.
    private SkyConditions conditions;

    // Initializes a new observation session and validates its information using setters.
    protected ObservationSession(String sessionId, LocalDate date, ObservingSite site,
                                 String targetObject, SkyConditions conditions) {
        setSessionId(sessionId);
        setDate(date);
        setSite(site);
        setTargetObject(targetObject);
        setConditions(conditions);
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        // Reject null or whitespace-only IDs before trimming.
        if (sessionId == null || sessionId.isBlank()) {
            throw new IllegalArgumentException("Session ID must not be null or blank.");
        }
        this.sessionId = sessionId.trim();
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        // Require a non-null observation date.
        if (date == null) {
            throw new IllegalArgumentException("Observation date must not be null.");
        }
        this.date = date;
    }

    public ObservingSite getSite() {
        return site;
    }

    public void setSite(ObservingSite site) {
        // Require a registered site reference.
        if (site == null) {
            throw new IllegalArgumentException("ObservingSite must not be null.");
        }
        this.site = site;
    }

    public String getTargetObject() {
        return targetObject;
    }

    public void setTargetObject(String targetObject) {
        // Reject blank target names and normalize surrounding whitespace.
        if (targetObject == null || targetObject.isBlank()) {
            throw new IllegalArgumentException("Target object must not be null or blank.");
        }
        this.targetObject = targetObject.trim();
    }

    public SkyConditions getConditions() {
        return conditions;
    }

    public void setConditions(SkyConditions conditions) {
        // Require sky condition measurements.
        if (conditions == null) {
            throw new IllegalArgumentException("SkyConditions must not be null.");
        }
        this.conditions = conditions;
    }

    /**
     * Polymorphic quality score in the range [0, 100].
     */
    public abstract double calculateScore();

    /**
     * Canonical session type identifier (e.g., "deep-sky", "satellite", "light-pollution").
     */
    public abstract String getSessionType();

    /**
     * Human-readable explanation of how penalties and bonuses shaped the score.
     */
    public abstract String getScoreBreakdown();

    /**
     * Subclass-specific numeric metric serialized to CSV.
     */
    public abstract String getExtraMetricCsv();

    // Keeps the observation quality score within the required range of 0 to 100.
    protected double clampScore(double rawScore) {
        // Map NaN scores to 0.0 instead of propagating invalid floats.
        if (Double.isNaN(rawScore)) {
            return 0.0;
        }
        // Round to nearest integer and clamp to [0.0, 100.0].
        return Math.max(0.0, Math.min(100.0, Math.round(rawScore)));
    }

    public String getQualityTier() {
        double score = calculateScore();
        // Thresholds: >= 80 Excellent, >= 55 Fair, otherwise Poor.
        if (score >= 80.0) return "Excellent";
        if (score >= 55.0) return "Fair";
        return "Poor";
    }

    @Override
    public String toString() {
        // Single-line summary combining metadata, conditions, and rounded score.
        return String.format("[%s] %s | %s | Type: %s | Target: %s | %s | Score: %.0f/100 (%s)",
                sessionId, date, site.getName(), getSessionType(), targetObject,
                conditions, calculateScore(), getQualityTier());
    }
}
