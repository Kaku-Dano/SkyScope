import java.util.Objects;

/**
 * Encapsulated domain model representing an astronomical observing site.
 * Validates site ID, name, Bortle dark-sky class (1-9), and geographic coordinates.
 */
public class ObservingSite {
    private String id;
    private String name;
    private int bortleClass;
    private double latitude;
    private double longitude;
    private String bestFor;
// Creates an observing site and automatically suggests its suitable observation type.
    public ObservingSite(String id, String name, int bortleClass, double latitude, double longitude) {
        this(id, name, bortleClass, latitude, longitude,
                bortleClass <= 3 ? "Deep-Sky & Light Survey" : "Satellite Pass & Planetary");
    }

    public ObservingSite(String id, String name, int bortleClass, double latitude, double longitude, String bestFor) {
        setId(id);
        setName(name);
        setBortleClass(bortleClass);
        setLatitude(latitude);
        setLongitude(longitude);
        setBestFor(bestFor);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Site ID must not be null or blank.");
        }
        this.id = id.trim();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Site name must not be null or blank.");
        }
        this.name = name.trim();
    }

    public int getBortleClass() {
        return bortleClass;
    }
// Checks that the Bortle class is within the valid range of 1 to 9.
    public void setBortleClass(int bortleClass) {
        if (bortleClass < 1 || bortleClass > 9) {
            throw new IllegalArgumentException("Bortle class must be between 1 and 9.");
        }
        this.bortleClass = bortleClass;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        if (Double.isNaN(latitude) || latitude < -90.0 || latitude > 90.0) {
            throw new IllegalArgumentException("Latitude must be between -90.0 and 90.0.");
        }
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        if (Double.isNaN(longitude) || longitude < -180.0 || longitude > 180.0) {
            throw new IllegalArgumentException("Longitude must be between -180.0 and 180.0.");
        }
        this.longitude = longitude;
    }

    public String getBestFor() {
        return bestFor;
    }

    public void setBestFor(String bestFor) {
        this.bestFor = (bestFor == null || bestFor.isBlank()) ? "General Observing" : bestFor.trim();
    }
// Updates the site's information while applying the validation rules of each setter.
    public void updateSite(String newName, int newBortleClass, double newLatitude, double newLongitude, String newBestFor) {
        setName(newName);
        setBortleClass(newBortleClass);
        setLatitude(newLatitude);
        setLongitude(newLongitude);
        setBestFor(newBestFor);
    }

    public String getFormattedCoordinates() {
        String latDir = latitude >= 0 ? "N" : "S";
        String lonDir = longitude >= 0 ? "E" : "W";
        return String.format("%.2f deg %s, %.2f deg %s", Math.abs(latitude), latDir, Math.abs(longitude), lonDir);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ObservingSite)) return false;
        ObservingSite that = (ObservingSite) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("%s [%s] (Bortle %d | %s | Best for: %s)",
                name, id, bortleClass, getFormattedCoordinates(), bestFor);
    }
}
