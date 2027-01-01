/**
 * Encapsulated atmospheric and lunar sky conditions recorded during an observation session.
 * Stores cloud cover, moon illumination, and atmospheric transparency.
 */
public class SkyConditions {
    private double cloudCoverPercent;
    private double moonIlluminationPercent;
    private int transparency;

    public SkyConditions(double cloudCoverPercent, double moonIlluminationPercent, int transparency) {
        setCloudCoverPercent(cloudCoverPercent);
        setMoonIlluminationPercent(moonIlluminationPercent);
        setTransparency(transparency);
    }

    public double getCloudCoverPercent() {
        return cloudCoverPercent;
    }
// Ensures cloud cover is between 0 and 100 percent before storing the value.
    public void setCloudCoverPercent(double cloudCoverPercent) {
        if (Double.isNaN(cloudCoverPercent) || cloudCoverPercent < 0.0 || cloudCoverPercent > 100.0) {
            throw new IllegalArgumentException("Cloud cover must be between 0.0 and 100.0.");
        }
        this.cloudCoverPercent = cloudCoverPercent;
    }

    public double getMoonIlluminationPercent() {
        return moonIlluminationPercent;
    }

    public void setMoonIlluminationPercent(double moonIlluminationPercent) {
        if (Double.isNaN(moonIlluminationPercent) || moonIlluminationPercent < 0.0 || moonIlluminationPercent > 100.0) {
            throw new IllegalArgumentException("Moon illumination must be between 0.0 and 100.0.");
        }
        this.moonIlluminationPercent = moonIlluminationPercent;
    }

    public int getTransparency() {
        return transparency;
    }

    public void setTransparency(int transparency) {
        if (transparency < 1 || transparency > 10) {
            throw new IllegalArgumentException("Transparency must be between 1 and 10.");
        }
        this.transparency = transparency;
    }

    @Override
    public String toString() {
        return String.format("Cloud %.0f%% | Moon %.0f%% | Transparency %d/10",
                cloudCoverPercent, moonIlluminationPercent, transparency);
    }
}

// end of line
