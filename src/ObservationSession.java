import java.time.LocalDate;

/**
 * Abstract base class for all astronomical observation sessions.
 * Subclasses override calculateScore() to provide polymorphic quality scoring (0-100).
 */
public abstract class ObservationSession {
    private String sessionId;
    private LocalDate date;
    private ObservingSite site;
    private String targetObject;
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
        if (sessionId == null || sessionId.isBlank()) {
            throw new IllegalArgumentException("Session ID must not be null or blank.");
        }
        this.sessionId = sessionId.trim();
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Observation date must not be null.");
        }
        this.date = date;
    }

    public ObservingSite getSite() {
        return site;
    }

    public void setSite(ObservingSite site) {
        if (site == null) {
            throw new IllegalArgumentException("ObservingSite must not be null.");
        }
        this.site = site;
    }

    public String getTargetObject() {
        return targetObject;
    }

    public void setTargetObject(String targetObject) {
        if (targetObject == null || targetObject.isBlank()) {
            throw new IllegalArgumentException("Target object must not be null or blank.");
        }
        this.targetObject = targetObject.trim();
    }

    public SkyConditions getConditions() {
        return conditions;
    }

    public void setConditions(SkyConditions conditions) {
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
        if (Double.isNaN(rawScore)) {
            return 0.0;
        }
        return Math.max(0.0, Math.min(100.0, Math.round(rawScore)));
    }

    public String getQualityTier() {
        double score = calculateScore();
        if (score >= 80.0) return "Excellent";
        if (score >= 55.0) return "Fair";
        return "Poor";
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | %s | Type: %s | Target: %s | %s | Score: %.0f/100 (%s)",
                sessionId, date, site.getName(), getSessionType(), targetObject,
                conditions, calculateScore(), getQualityTier());
    }
}
