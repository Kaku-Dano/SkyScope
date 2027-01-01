import java.time.LocalDate;
import java.util.*;
import java.io.*;

/**
 * Central manager for observing sites, observation session logs, search/filter/sort analytics,
 * site comparison rankings, and local CSV file persistence.
 */
public class ObservationManager {
    private final ArrayList<ObservingSite> sites = new ArrayList<>();
    private final ArrayList<ObservationSession> logs = new ArrayList<>();
    private final HashMap<String, ObservingSite> siteById = new HashMap<>();

    /**
     * Value object representing a ranked observing site in comparison reports.
     */
    public static class SiteSummary {
        private final ObservingSite site;
        private final double averageScore;
        private final int sessionCount;

        public SiteSummary(ObservingSite site, double averageScore, int sessionCount) {
            this.site = site;
            this.averageScore = averageScore;
            this.sessionCount = sessionCount;
        }

        public ObservingSite getSite() { return site; }
        public double getAverageScore() { return averageScore; }
        public int getSessionCount() { return sessionCount; }

        /**
         * Gives the average score a plain-language label for quick site comparisons.
         *
         * <p>Added after astronomical review to make the site's calculated score
         * easier to interpret at a glance. The label describes SkyScope's score;
         * it is not a promise about conditions on any particular observing night.</p>
         *
         * @return Highly Suitable, Moderately Suitable, or Limited Conditions
         */
        public String getSuitabilityLabel() {
            if (averageScore >= 80.0) return "Highly Suitable";
            if (averageScore >= 55.0) return "Moderately Suitable";
            return "Limited Conditions";
        }

        @Override
        public String toString() {
            return String.format("%-28s | Bortle %d | Avg Score: %5.1f/100 (%d logs) | %s | %s",
                    site.getName(), site.getBortleClass(), averageScore, sessionCount,
                    getSuitabilityLabel(), site.getFormattedCoordinates());
        }
    }

    public void registerSite(ObservingSite site) {
        if (site == null) {
            throw new IllegalArgumentException("Site cannot be null.");
        }
        if (siteById.containsKey(site.getId())) {
            throw new IllegalArgumentException("Duplicate site ID: " + site.getId());
        }
        sites.add(site);
        siteById.put(site.getId(), site);
    }

    public boolean updateSite(String siteId, String newName, int newBortle, double newLat, double newLon, String newBestFor) {
        ObservingSite site = siteById.get(siteId);
        if (site == null) {
            return false;
        }
        site.updateSite(newName, newBortle, newLat, newLon, newBestFor);
        return true;
    }

    public ObservingSite getSiteById(String id) {
        return siteById.get(id);
    }

    public List<ObservingSite> getSites() {
        return Collections.unmodifiableList(sites);
    }

    public List<ObservationSession> getLogs() {
        return Collections.unmodifiableList(logs);
    }

    /**
     * Finds the first available ID in the OBS-number sequence.
     *
     * <p>Improved after Java code review: the method checks the IDs already in
     * the log instead of using the number of records. This prevents duplicate
     * IDs when observations have been removed or imported out of sequence.</p>
     *
     * @return the first unused ID, such as {@code OBS-1} or {@code OBS-4}
     */
    public String generateNextSessionId() {
        int candidate = 1;
        Set<String> existing = new HashSet<>();
        for (ObservationSession session : logs) existing.add(session.getSessionId());
        while (existing.contains("OBS-" + candidate)) candidate++;
        return "OBS-" + candidate;
    }

    public double addSession(ObservationSession session) {
        if (session == null) {
            throw new IllegalArgumentException("Session cannot be null.");
        }
        if (!siteById.containsKey(session.getSite().getId())) {
            registerSite(session.getSite());
        }
        logs.add(session);
        return session.calculateScore(); // Polymorphic dispatch
    }

    public List<ObservationSession> searchLogs(String keyword) {
        List<ObservationSession> results = new ArrayList<>();
        if (keyword == null || keyword.isBlank()) {
            results.addAll(logs);
            return results;
        }
        String q = keyword.trim().toLowerCase();
        for (ObservationSession session : logs) {
            if (session.getSite().getName().toLowerCase().contains(q)
                    || session.getTargetObject().toLowerCase().contains(q)
                    || session.getSessionType().toLowerCase().contains(q)
                    || session.getSessionId().toLowerCase().contains(q)) {
                results.add(session);
            }
        }
        return results;
    }

    public List<ObservationSession> filterByType(String type) {
        List<ObservationSession> results = new ArrayList<>();
        if (type == null || type.isBlank() || type.equalsIgnoreCase("all")) {
            results.addAll(logs);
            return results;
        }
        String target = type.trim().toLowerCase();
        for (ObservationSession session : logs) {
            if (session.getSessionType().equalsIgnoreCase(target)) {
                results.add(session);
            }
        }
        return results;
    }

    public List<ObservationSession> sortLogsByScoreDescending() {
        List<ObservationSession> sorted = new ArrayList<>(logs);
        sorted.sort(Comparator.comparingDouble(ObservationSession::calculateScore).reversed());
        return sorted;
    }

    public List<ObservationSession> sortLogsByDateDescending() {
        List<ObservationSession> sorted = new ArrayList<>(logs);
        sorted.sort(Comparator.comparing(ObservationSession::getDate).reversed());
        return sorted;
    }

    public double getSiteAverageScore(ObservingSite site) {
        double sum = 0.0;
        int count = 0;
        for (ObservationSession session : logs) {
            if (session.getSite().getId().equals(site.getId())) {
                sum += session.calculateScore();
                count++;
            }
        }
        if (count > 0) {
            return Math.round((sum / count) * 10.0) / 10.0;
        }
        return Math.max(30.0, 98.0 - site.getBortleClass() * 7.0);
    }

    public List<SiteSummary> compareSites() {
        List<SiteSummary> ranked = new ArrayList<>();
        for (ObservingSite site : sites) {
            int count = 0;
            for (ObservationSession session : logs) {
                if (session.getSite().getId().equals(site.getId())) {
                    count++;
                }
            }
            ranked.add(new SiteSummary(site, getSiteAverageScore(site), count));
        }
        ranked.sort(Comparator.comparingDouble(SiteSummary::getAverageScore).reversed());
        return ranked;
    }

    public SiteSummary getTopRecommendedSite() {
        List<SiteSummary> ranked = compareSites();
        return ranked.isEmpty() ? null : ranked.get(0);
    }

    // =========================================================================
    // CSV Persistence (RFC-4180 safe quoting/parsing)
    // =========================================================================

    public boolean saveSitesToCsv(String filePath) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("id,name,bortleClass,latitude,longitude,bestFor");
            writer.newLine();
            for (ObservingSite s : sites) {
                writer.write(String.join(",",
                        escapeCsv(s.getId()),
                        escapeCsv(s.getName()),
                        String.valueOf(s.getBortleClass()),
                        String.valueOf(s.getLatitude()),
                        String.valueOf(s.getLongitude()),
                        escapeCsv(s.getBestFor())));
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            System.err.println("Error saving sites CSV: " + e.getMessage());
            return false;
        }
    }

    /**
     * Loads observing sites from a CSV file, checking each data row independently.
     *
     * <p>Improved after Java code review: a malformed row is reported and skipped
     * rather than stopping the import, allowing valid site records later in the
     * same file to load.</p>
     *
     * @param filePath path to the sites CSV file
     * @return number of site records successfully loaded
     */
    public int loadSitesFromCsv(String filePath) {
        int loaded = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line = reader.readLine(); // skip header
            if (line == null) return 0;

            sites.clear();
            siteById.clear();

            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                try {
                    List<String> cols = parseCsvLine(line);
                    if (cols.size() < 5) throw new IllegalArgumentException("Expected at least 5 columns");
                    String id = cols.get(0);
                    String name = cols.get(1);
                    int bortle = Integer.parseInt(cols.get(2));
                    double lat = Double.parseDouble(cols.get(3));
                    double lon = Double.parseDouble(cols.get(4));
                    String bestFor = cols.size() >= 6 ? cols.get(5) : "General Observing";
                    registerSite(new ObservingSite(id, name, bortle, lat, lon, bestFor));
                    loaded++;
                } catch (RuntimeException rowError) {
                    // One malformed row should not prevent the remaining valid sites
                    // from being restored from the same file.
                    System.err.println("Skipping invalid site CSV row: " + rowError.getMessage());
                }
            }
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Error loading sites CSV: " + e.getMessage());
        }
        return loaded;
    }

    public boolean saveLogsToCsv(String filePath) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            writer.write("sessionId,date,siteId,type,target,cloud,moon,transparency,extraMetric,score");
            writer.newLine();
            for (ObservationSession s : logs) {
                writer.write(String.join(",",
                        escapeCsv(s.getSessionId()),
                        s.getDate().toString(),
                        escapeCsv(s.getSite().getId()),
                        escapeCsv(s.getSessionType()),
                        escapeCsv(s.getTargetObject()),
                        String.valueOf(s.getConditions().getCloudCoverPercent()),
                        String.valueOf(s.getConditions().getMoonIlluminationPercent()),
                        String.valueOf(s.getConditions().getTransparency()),
                        escapeCsv(s.getExtraMetricCsv()),
                        String.format("%.0f", s.calculateScore())));
                writer.newLine();
            }
            return true;
        } catch (IOException e) {
            System.err.println("Error saving logs CSV: " + e.getMessage());
            return false;
        }
    }

    /**
     * Loads observation sessions from CSV and rebuilds each record as its proper
     * session subclass.
     *
     * <p>Improved after Java code review: invalid rows and unknown session types
     * are reported and skipped rather than silently treated as another kind of
     * observation. A problem in one row therefore does not block later valid rows.</p>
     *
     * @param filePath path to the observation-log CSV file
     * @return number of observation records successfully loaded
     */
    public int loadLogsFromCsv(String filePath) {
        int loaded = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line = reader.readLine(); // skip header
            if (line == null) return 0;

            logs.clear();

            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                try {
                    List<String> cols = parseCsvLine(line);
                    if (cols.size() < 8) throw new IllegalArgumentException("Expected at least 8 columns");
                    String sessionId = cols.get(0);
                    LocalDate date = LocalDate.parse(cols.get(1));
                    String siteId = cols.get(2);
                    String type = cols.get(3).toLowerCase(Locale.ROOT);
                    String target = cols.get(4);
                    double cloud = Double.parseDouble(cols.get(5));
                    double moon = Double.parseDouble(cols.get(6));
                    int transparency = Integer.parseInt(cols.get(7));
                    String extra = cols.size() >= 9 ? cols.get(8) : "";
                    ObservingSite site = siteById.get(siteId);
                    if (site == null) throw new IllegalArgumentException("Unknown site ID: " + siteId);
                    SkyConditions cond = new SkyConditions(cloud, moon, transparency);
                    ObservationSession session;
                    switch (type) {
                        case "satellite":
                            int elev = extra.isBlank() ? 65 : Integer.parseInt(extra);
                            session = new SatellitePassSession(sessionId, date, site, target, cond, elev);
                            break;
                        case "light-pollution":
                            double sqm = extra.isBlank() ? 20.5 : Double.parseDouble(extra);
                            session = new LightPollutionSurvey(sessionId, date, site, target, cond, sqm);
                            break;
                        case "deep-sky":
                            double mag = extra.isBlank() ? 4.0 : Double.parseDouble(extra);
                            session = new DeepSkySession(sessionId, date, site, target, cond, mag);
                            break;
                        default:
                            // Keep unknown record types visible as import errors; guessing
                            // their subclass could give the observation a misleading score.
                            throw new IllegalArgumentException("Unsupported session type: " + type);
                    }
                    logs.add(session);
                    loaded++;
                } catch (RuntimeException rowError) {
                    // Keep importing after a damaged row so one bad record does not
                    // hide the other valid observations in the file.
                    System.err.println("Skipping invalid observation CSV row: " + rowError.getMessage());
                }
            }
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Error loading logs CSV: " + e.getMessage());
        }
        return loaded;
    }

    private static String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    private static List<String> parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (inQuotes) {
                if (ch == '"' && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else if (ch == '"') {
                    inQuotes = false;
                } else {
                    current.append(ch);
                }
            } else if (ch == '"') {
                inQuotes = true;
            } else if (ch == ',') {
                fields.add(current.toString().trim());
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }
        fields.add(current.toString().trim());
        return fields;
    }

}
