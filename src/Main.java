import java.io.File;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Scanner;
import java.time.DateTimeException;

/**
 * Console CLI entry point for SkyScope (CS2010 Object-Oriented Programming - Group 05).
 */
public class Main {
    // Default CSV filenames in current working directory.
    private static final String SITES_CSV = "sites.csv";
    private static final String LOGS_CSV = "logs.csv";

    public static void main(String[] args) {
        ObservationManager manager = new ObservationManager();
        Scanner scanner = new Scanner(System.in);

        // Load saved CSV data if sites.csv exists; otherwise populate in-memory defaults.
        if (new File(SITES_CSV).exists()) {
            int sCount = manager.loadSitesFromCsv(SITES_CSV);
            // Only read logs.csv when present to avoid missing-file errors.
            int lCount = new File(LOGS_CSV).exists() ? manager.loadLogsFromCsv(LOGS_CSV) : 0;
            System.out.printf("Loaded %d sites and %d observation logs from CSV.%n", sCount, lCount);
        } else {
            seedDefaultEthiopianData(manager);
            System.out.println("Initialized SkyScope with default Ethiopian observing sites and sample records.");
        }

        boolean running = true;
        // Main CLI dispatch loop.
        while (running) {
            printMenu(manager);
            int choice = readInt(scanner, "Select an option (0-8): ", 0, 8);
            System.out.println();

            switch (choice) {
                case 1:
                    handleRegisterSite(scanner, manager);
                    break;
                case 2:
                    handleViewOrUpdateSites(scanner, manager);
                    break;
                case 3:
                    handleLogObservation(scanner, manager);
                    break;
                case 4:
                    handleCompareSites(manager);
                    break;
                case 5:
                    handleSearchFilterSortLogs(scanner, manager);
                    break;
                case 6:
                    // Persist both tables; report warning if either write fails.
                    boolean sOk = manager.saveSitesToCsv(SITES_CSV);
                    boolean lOk = manager.saveLogsToCsv(LOGS_CSV);
                    System.out.println((sOk && lOk)
                            ? "Saved sites.csv and logs.csv successfully."
                            : "Warning: One or more CSV files failed to save.");
                    break;
                case 7:
                    // Reload overwrites current manager state from disk.
                    int sLoaded = manager.loadSitesFromCsv(SITES_CSV);
                    int lLoaded = manager.loadLogsFromCsv(LOGS_CSV);
                    System.out.printf("Reloaded %d sites and %d logs from CSV.%n", sLoaded, lLoaded);
                    break;
                case 8:
                    handleLunarCalendar(scanner);
                    break;
                case 0:
                    running = false;
                    System.out.println("Exiting SkyScope. Clear skies!");
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
        scanner.close();
    }

    private static void printMenu(ObservationManager manager) {
        ObservationManager.SiteSummary best = manager.getTopRecommendedSite();
        System.out.println("\n============================================================");
        System.out.println("   SKYSCOPE - Night-Sky Observation & Quality Workbench");
        System.out.println("============================================================");
        // Guard against null when no sites or scores exist yet.
        if (best != null) {
            System.out.printf("Top Site: %s (Bortle %d | Avg %.1f/100)%n",
                    best.getSite().getName(), best.getSite().getBortleClass(), best.getAverageScore());
        }
        System.out.printf("Registered Sites: %d | Logged Observations: %d%n",
                manager.getSites().size(), manager.getLogs().size());
        System.out.println("------------------------------------------------------------");
        System.out.println("1. Register New Observing Site");
        System.out.println("2. View / Update Observing Sites");
        System.out.println("3. Log Observation Session (Polymorphic Score)");
        System.out.println("4. Compare & Rank Observing Sites");
        System.out.println("5. Search / Filter / Sort Observation Logs");
        System.out.println("6. Save Data to CSV");
        System.out.println("7. Load Data from CSV");
        System.out.println("8. Lunar Phase Calendar");
        System.out.println("0. Exit");
        System.out.println("------------------------------------------------------------");
    }

    /**
     * Opens the Lunar Calendar as a feature inside the main SkyScope application.
     * The user can return to the main menu without terminating SkyScope.
     */
    private static void handleLunarCalendar(Scanner scanner) {
        boolean running = true;

        // Submenu loop; exits only on option 0.
        while (running) {
            System.out.println("\n======================================");
            System.out.println("       SKYSCOPE LUNAR CALENDAR");
            System.out.println("======================================");
            System.out.println("1. Show this month's lunar calendar");
            System.out.println("2. Show a selected month's calendar");
            System.out.println("3. Show lunar information for a date");
            System.out.println("0. Return to SkyScope Main Menu");
            System.out.println("--------------------------------------");

            int choice = readInt(scanner, "Choose an option (0-3): ", 0, 3);

            try {
                switch (choice) {
                    case 1:
                        YearMonth currentMonth = YearMonth.now();
                        LunarCalendar.printMonth(
                                currentMonth.getYear(),
                                currentMonth.getMonthValue());
                        break;

                    case 2:
                        int year = readInt(scanner, "Enter year (1-9999): ", 1, 9999);
                        int month = readInt(scanner, "Enter month (1-12): ", 1, 12);

                        LunarCalendar.printMonth(year, month);
                        break;

                    case 3:
                        String inputDate = readNonBlank(
                                scanner, "Enter date (YYYY-MM-DD): ");

                        LocalDate date = LocalDate.parse(inputDate);
                        LunarCalendar.printDay(date);
                        break;

                    case 0:
                        running = false;
                        System.out.println("Returning to SkyScope Main Menu...");
                        break;

                    default:
                        System.out.println("Invalid option.");
                }
            } catch (DateTimeException ex) {
                // Catches invalid calendar dates (e.g., Feb 30) and ISO parse failures.
                System.out.println("Invalid date or month. Please check your input.");
            }

            if (running) {
                System.out.println("\nPress Enter to continue...");
                scanner.nextLine();
            }
        }
    }

    private static void handleRegisterSite(Scanner scanner, ObservationManager manager) {
        System.out.println("--- Register New Observing Site ---");
        String name = readNonBlank(scanner, "Site name (e.g., Menagesha Suba Forest): ");
        // Normalize name to a kebab-case slug for default ID.
        String defaultId = name.toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
        String id = readOptional(scanner, "Site ID [Enter for '" + defaultId + "']: ", defaultId);
        int bortle = readInt(scanner, "Bortle class (1-9): ", 1, 9);
        double lat = readDouble(scanner, "Latitude (-90 to 90, e.g., 9.01): ", -90.0, 90.0);
        double lon = readDouble(scanner, "Longitude (-180 to 180, e.g., 38.55): ", -180.0, 180.0);
        // Dark skies (Bortle <= 3) default to deep-sky; brighter sites default to satellite passes.
        String bestFor = readOptional(scanner, "Best for [Enter for default]: ",
                bortle <= 3 ? "Deep-Sky & Light Survey" : "Satellite Pass");

        try {
            ObservingSite site = new ObservingSite(id, name, bortle, lat, lon, bestFor);
            manager.registerSite(site);
            System.out.println("Registered: " + site);
        } catch (IllegalArgumentException e) {
            System.out.println("Could not register site: " + e.getMessage());
        }
    }

    private static void handleViewOrUpdateSites(Scanner scanner, ObservationManager manager) {
        System.out.println("--- Registered Observing Sites ---");
        List<ObservingSite> sites = manager.getSites();
        for (int i = 0; i < sites.size(); i++) {
            System.out.printf("%d) %s%n", i + 1, sites.get(i));
        }

        String ans = readOptional(scanner, "Update a site? (y/N): ", "n");
        if (!ans.equalsIgnoreCase("y")) return;

        // Convert 1-based user selection to 0-based list index.
        int idx = readInt(scanner, "Select site number (1-" + sites.size() + "): ", 1, sites.size()) - 1;
        ObservingSite s = sites.get(idx);

        String newName = readOptional(scanner, "New name [" + s.getName() + "]: ", s.getName());
        int newBortle = readInt(scanner, "New Bortle class (1-9) [current " + s.getBortleClass() + "]: ", 1, 9);
        double newLat = readDouble(scanner, "New Latitude [current " + s.getLatitude() + "]: ", -90.0, 90.0);
        double newLon = readDouble(scanner, "New Longitude [current " + s.getLongitude() + "]: ", -180.0, 180.0);
        String newBestFor = readOptional(scanner, "Best for [" + s.getBestFor() + "]: ", s.getBestFor());

        manager.updateSite(s.getId(), newName, newBortle, newLat, newLon, newBestFor);
        System.out.println("Updated: " + s);
    }

    /**
     * Collects the details for a new observing session and records its score.
     *
     * <p>Updated after Java review: the session ID is selected from the IDs
     * already in the log, avoiding accidental reuse after records are removed
     * or imported with gaps.</p>
     *
     * <p>Updated after astronomical review: lunar illumination is calculated
     * automatically for the current date instead of being entered manually.
     * This keeps the Moon value consistent with the lunar calendar.</p>
     *
     * @param scanner reads the user's session details
     * @param manager stores the new session and its observing site
     */
    private static void handleLogObservation(Scanner scanner, ObservationManager manager) {
        List<ObservingSite> sites = manager.getSites();
        if (sites.isEmpty()) {
            System.out.println("Please register an observing site first.");
            return;
        }

        System.out.println("--- Log New Observation Session ---");
        for (int i = 0; i < sites.size(); i++) {
            System.out.printf("%d) %s (Bortle %d)%n", i + 1, sites.get(i).getName(), sites.get(i).getBortleClass());
        }
        int siteIdx = readInt(scanner, "Choose site (1-" + sites.size() + "): ", 1, sites.size()) - 1;
        ObservingSite site = sites.get(siteIdx);

        System.out.println("Observation Type: 1) Deep-Sky  2) Satellite Pass  3) Light Pollution Survey");
        int typeChoice = readInt(scanner, "Choose type (1-3): ", 1, 3);

        String target = readNonBlank(scanner, "Target object or survey name: ");
        double cloud = readDouble(scanner, "Cloud cover % (0-100): ", 0.0, 100.0);
        int trans = readInt(scanner, "Atmospheric transparency (1-10): ", 1, 10);

        // Astronomical review improvement: calculate today's Moon illumination in
        // the same way as the lunar calendar instead of asking users to estimate it.
        LocalDate today = LocalDate.now();
        double moon = MoonPhaseCalculator.getIlluminationPercent(today);
        MoonPhase phase = MoonPhaseCalculator.getPhase(today);
        System.out.printf("Automatic lunar data for %s: %s, %.1f%% illuminated (age %.2f days).%n",
                today, phase.getDisplayName(), moon, MoonPhaseCalculator.getMoonAgeDays(today));

        SkyConditions cond = new SkyConditions(cloud, moon, trans);
        // Java review improvement: choose an unused ID even if earlier records
        // were deleted or imported with gaps in their numbering.
        String sessionId = manager.generateNextSessionId();
        ObservationSession session;

        // Instantiate concrete subclass for polymorphic scoring.
        if (typeChoice == 1) {
            double mag = readDouble(scanner, "Target apparent magnitude (e.g., 3.4): ", -10.0, 25.0);
            session = new DeepSkySession(sessionId, today, site, target, cond, mag);
        } else if (typeChoice == 2) {
            int elev = readInt(scanner, "Max pass elevation in degrees (0-90): ", 0, 90);
            session = new SatellitePassSession(sessionId, today, site, target, cond, elev);
        } else {
            double sqm = readDouble(scanner, "SQM reading (10.0-23.0 mag/arcsec^2): ", 10.0, 23.0);
            session = new LightPollutionSurvey(sessionId, today, site, target, cond, sqm);
        }

        double score = manager.addSession(session);
        System.out.printf("%nSaved! Estimated Quality Score: %.0f / 100 (%s)%n", score, session.getQualityTier());
        System.out.println("Breakdown: " + session.getScoreBreakdown());
    }

    private static void handleCompareSites(ObservationManager manager) {
        System.out.println("--- Observing Site Ranking ---");
        List<ObservationManager.SiteSummary> ranked = manager.compareSites();
        for (int i = 0; i < ranked.size(); i++) {
            System.out.printf("#%d  %s%n", i + 1, ranked.get(i));
        }
    }

    private static void handleSearchFilterSortLogs(Scanner scanner, ObservationManager manager) {
        System.out.println("1) View All (Newest)  2) Search Keyword  3) Filter by Type  4) Sort by Score (High-Low)");
        int mode = readInt(scanner, "Choose view (1-4): ", 1, 4);
        List<ObservationSession> list;

        // Dispatch query mode to corresponding manager operation.
        if (mode == 2) {
            String keyword = readNonBlank(scanner, "Enter keyword (site, target, type): ");
            list = manager.searchLogs(keyword);
        } else if (mode == 3) {
            System.out.println("Types: deep-sky, satellite, light-pollution");
            String type = readNonBlank(scanner, "Enter type: ");
            list = manager.filterByType(type);
        } else if (mode == 4) {
            list = manager.sortLogsByScoreDescending();
        } else {
            list = manager.sortLogsByDateDescending();
        }

        if (list.isEmpty()) {
            System.out.println("No matching observation logs found.");
        } else {
            for (ObservationSession s : list) {
                System.out.println(" - " + s);
            }
        }
    }

    private static void seedDefaultEthiopianData(ObservationManager manager) {
        // Register baseline sites before adding sessions that reference them.
        ObservingSite bale = new ObservingSite("bale-mountains", "Bale Mountains Plateau", 2, 6.83, 39.73, "Deep-Sky & Light Survey");
        ObservingSite entoto = new ObservingSite("entoto-eorc", "Entoto Observatory (EORC)", 4, 9.10, 38.76, "Deep-Sky & Satellite Pass");
        ObservingSite sululta = new ObservingSite("sululta-plains", "Sululta Plains", 5, 9.18, 38.75, "Satellite Pass & Planetary");
        ObservingSite sit = new ObservingSite("sit-rooftop", "SIT Campus Rooftop", 7, 8.88, 38.81, "Satellite Pass & Light Survey");

        manager.registerSite(bale);
        manager.registerSite(entoto);
        manager.registerSite(sululta);
        manager.registerSite(sit);

        // Seed sample sessions across all three ObservationSession subclasses.
        manager.addSession(new DeepSkySession("OBS-1", LocalDate.of(2026, 12, 6), bale, "M31 Andromeda Galaxy", new SkyConditions(6, 10, 9), 3.4));
        manager.addSession(new SatellitePassSession("OBS-2", LocalDate.of(2026, 12, 4), entoto, "ISS Zenith Pass (-3.8m)", new SkyConditions(14, 22, 8), 82));
        manager.addSession(new LightPollutionSurvey("OBS-3", LocalDate.of(2026, 12, 1), bale, "Zenith SQM-L Survey", new SkyConditions(8, 5, 9), 21.7));
        manager.addSession(new SatellitePassSession("OBS-4", LocalDate.of(2026, 11, 28), sululta, "ETRSS-1 Sun-Sync Pass", new SkyConditions(18, 38, 7), 64));
        manager.addSession(new LightPollutionSurvey("OBS-5", LocalDate.of(2026, 11, 24), sit, "Addis Urban Skyglow Baseline", new SkyConditions(12, 60, 6), 18.4));
        manager.addSession(new DeepSkySession("OBS-6", LocalDate.of(2026, 11, 20), entoto, "M42 Orion Nebula", new SkyConditions(16, 12, 8), 4.0));
    }

    private static String readNonBlank(Scanner scanner, String prompt) {
        // Loop until trimmed input is non-empty.
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) return line;
            System.out.println("Input cannot be blank.");
        }
    }

    private static String readOptional(Scanner scanner, String prompt, String fallback) {
        System.out.print(prompt);
        String line = scanner.nextLine().trim();
        return line.isEmpty() ? fallback : line;
    }

    private static int readInt(Scanner scanner, String prompt, int min, int max) {
        // Retry until input parses as an integer inside [min, max].
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                int val = Integer.parseInt(line);
                if (val >= min && val <= max) return val;
            } catch (NumberFormatException ignored) {}
            System.out.printf("Please enter an integer between %d and %d.%n", min, max);
        }
    }

    private static double readDouble(Scanner scanner, String prompt, double min, double max) {
        // Retry until input parses as a double inside [min, max].
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                double val = Double.parseDouble(line);
                if (Double.isFinite(val) && val >= min && val <= max) return val;
            } catch (NumberFormatException ignored) {}
            System.out.printf("Please enter a number between %.1f and %.1f.%n", min, max);
        }
    }
}
