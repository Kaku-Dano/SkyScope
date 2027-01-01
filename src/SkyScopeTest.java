import java.io.File;
import java.time.LocalDate;
import java.util.List;

/**
 * Zero dependency integration and unit test runner for SkyScope OOP classes.
 * Run with: javac *.java && java SkyScopeTest
 */
public class SkyScopeTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("Running SkyScopeTest suite...");
        testValidation();
        testPolymorphicScoring();
        testManagerSearchAndRanking();
        testCsvRoundTrip();
        // Java review checks: input validation, unique IDs, CSV handling, and labels.
        testExtendedValidationAndIds();
        testLunarScoringIntegration();

        // Lunar Calendar tests
        testPhaseIsNotNull();
        testIlluminationRange();
        testMoonAgeRange();

        System.out.printf("%nTest Summary: %d passed, %d failed.%n", passed, failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void testValidation() {
        boolean threw = false;
        try {
            new ObservingSite("bad", "Invalid Bortle", 10, 9.0, 38.7);
        } catch (IllegalArgumentException e) {
            threw = true;
        }
        assertTrue("Bortle out-of-range throws IllegalArgumentException", threw);

        threw = false;
        try {
            new SkyConditions(120, 10, 5);
        } catch (IllegalArgumentException e) {
            threw = true;
        }
        assertTrue("Cloud cover > 100 throws IllegalArgumentException", threw);
    }

    private static void testPolymorphicScoring() {
        ObservingSite urban = new ObservingSite("sit", "SIT Rooftop", 7, 8.88, 38.81);
        SkyConditions cond = new SkyConditions(10, 50, 8);

        ObservationSession deepSky = new DeepSkySession("T1", LocalDate.of(2026, 12, 10), urban, "M31", cond, 3.4);
        ObservationSession sat = new SatellitePassSession("T2", LocalDate.of(2026, 12, 10), urban, "ISS", cond, 75);
        ObservationSession survey = new LightPollutionSurvey("T3", LocalDate.of(2026, 12, 10), urban, "SQM", cond, 18.5);

        // Under Bortle 7 + 50% moon, SatellitePassSession should outscore DeepSkySession
        assertTrue("Satellite pass scores higher than Deep-Sky under urban moonlight",
                sat.calculateScore() > deepSky.calculateScore());
        assertTrue("All scores clamped within 0-100",
                deepSky.calculateScore() >= 0 && deepSky.calculateScore() <= 100
                        && survey.calculateScore() >= 0 && survey.calculateScore() <= 100);
    }

    private static void testManagerSearchAndRanking() {
        ObservationManager mgr = new ObservationManager();
        ObservingSite dark = new ObservingSite("bale", "Bale Mountains", 2, 6.83, 39.73);
        ObservingSite city = new ObservingSite("sit", "SIT Rooftop", 7, 8.88, 38.81);
        mgr.registerSite(dark);
        mgr.registerSite(city);

        mgr.addSession(new DeepSkySession("S1", LocalDate.of(2026, 12, 1), dark, "M31 Andromeda", new SkyConditions(5, 5, 9)));
        mgr.addSession(new DeepSkySession("S2", LocalDate.of(2026, 12, 2), city, "M42 Orion", new SkyConditions(20, 50, 6)));

        assertTrue("Top recommended site is Bale Mountains",
                mgr.getTopRecommendedSite().getSite().getId().equals("bale"));
        assertTrue("Search finds M31 Andromeda", mgr.searchLogs("andromeda").size() == 1);
        assertTrue("Filter by deep-sky finds 2 logs", mgr.filterByType("deep-sky").size() == 2);
    }

    private static void testCsvRoundTrip() {
        String tmpSites = "test_sites.csv";
        String tmpLogs = "test_logs.csv";
        try {
            ObservationManager mgr = new ObservationManager();
            ObservingSite site = new ObservingSite("menagesha", "Menagesha, Suba Forest", 3, 9.01, 38.55, "Deep-Sky");
            mgr.registerSite(site);
            mgr.addSession(new DeepSkySession("C1", LocalDate.of(2026, 12, 12), site, "M31, Andromeda Core", new SkyConditions(10, 15, 8), 3.4));

            assertTrue("Save sites CSV succeeds", mgr.saveSitesToCsv(tmpSites));
            assertTrue("Save logs CSV succeeds", mgr.saveLogsToCsv(tmpLogs));
            // Java review check: an unknown type should be skipped, not misclassified.
            java.nio.file.Files.writeString(java.nio.file.Path.of(tmpLogs),
                    "BAD-1,2026-12-12,menagesha,unknown-type,Invalid,10,15,8,0,50\n",
                    java.nio.file.StandardOpenOption.APPEND);

            ObservationManager reloaded = new ObservationManager();
            int sLoaded = reloaded.loadSitesFromCsv(tmpSites);
            int lLoaded = reloaded.loadLogsFromCsv(tmpLogs);

            assertTrue("Reloaded 1 site with comma in name",
                    sLoaded == 1 && reloaded.getSiteById("menagesha").getName().equals("Menagesha, Suba Forest"));
            List<ObservationSession> logs = reloaded.getLogs();
            assertTrue("Reloaded valid DeepSkySession and skipped unsupported CSV type",
                    lLoaded == 1 && logs.size() == 1 && logs.get(0) instanceof DeepSkySession
                            && logs.get(0).getTargetObject().equals("M31, Andromeda Core"));
        } catch (java.io.IOException e) {
            assertTrue("CSV malformed-row test setup succeeds", false);
        } finally {
            new File(tmpSites).delete();
            new File(tmpLogs).delete();
        }
    }


    /**
     * Exercises the Java review improvements: invalid magnitude rejection,
     * first-unused session ID generation, and the site suitability label.
     */
    private static void testExtendedValidationAndIds() {
        boolean threw = false;
        try {
            new DeepSkySession("BAD-MAG", LocalDate.now(),
                    new ObservingSite("test", "Test Site", 3, 9.0, 38.0),
                    "M31", new SkyConditions(5, 10, 8), Double.NaN);
        } catch (IllegalArgumentException e) {
            threw = true;
        }
        assertTrue("Non-finite target magnitude is rejected", threw);

        ObservationManager manager = new ObservationManager();
        ObservingSite site = new ObservingSite("ids", "ID Test Site", 3, 9.0, 38.0);
        manager.registerSite(site);
        manager.addSession(new DeepSkySession("OBS-1", LocalDate.now(), site,
                "M31", new SkyConditions(5, 5, 8)));
        manager.addSession(new DeepSkySession("OBS-3", LocalDate.now(), site,
                "M42", new SkyConditions(5, 5, 8)));
        assertTrue("Session ID generator selects first unused ID",
                "OBS-2".equals(manager.generateNextSessionId()));
        assertTrue("Site summary returns suitability label",
                !manager.compareSites().isEmpty()
                        && manager.compareSites().get(0).getSuitabilityLabel() != null);
    }

    /**
     * Verifies the automatic lunar-illumination connection added after astronomical
     * review. The calculator's estimate is passed into session conditions and
     * remains available to the scoring model without manual entry.
     */
    private static void testLunarScoringIntegration() {
        LocalDate date = LocalDate.of(2027, 1, 1);
        double automaticMoon = MoonPhaseCalculator.getIlluminationPercent(date);
        SkyConditions conditions = new SkyConditions(10, automaticMoon, 8);
        ObservingSite site = new ObservingSite("lunar", "Lunar Test Site", 3, 9.0, 38.0);
        ObservationSession session = new DeepSkySession("LUNAR-1", date, site,
                "M42", conditions);
        assertTrue("Automatically calculated lunar illumination is accepted by scoring",
                session.calculateScore() >= 0.0 && session.calculateScore() <= 100.0);
        assertTrue("Lunar illumination stored in conditions matches calculator",
                Math.abs(session.getConditions().getMoonIlluminationPercent() - automaticMoon) < 0.0001);
    }

    // Lunar Calendar tests integrated into the SkyScope test suite

    private static void testPhaseIsNotNull() {
        MoonPhase phase = MoonPhaseCalculator.getPhase(
                LocalDate.of(2026, 12, 25));

        assertTrue("Lunar phase is not null", phase != null);
    }

    private static void testIlluminationRange() {
        double illumination =
                MoonPhaseCalculator.getIlluminationPercent(
                        LocalDate.of(2026, 12, 25));

        assertTrue("Lunar illumination is between 0 and 100",
                illumination >= 0.0 && illumination <= 100.0);
    }

    /**
     * Checks that calculated Moon age stays inside one complete synodic cycle.
     */
    private static void testMoonAgeRange() {
        double age = MoonPhaseCalculator.getMoonAgeDays(
                LocalDate.of(2026, 12, 25));

        assertTrue("Moon age is within the synodic month range",
                age >= 0.0
                        && age < MoonPhaseCalculator.getSynodicMonthDays());
    }

    private static void assertTrue(String label, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("  [PASS] " + label);
        } else {
            failed++;
            System.out.println("  [FAIL] " + label);
        }
    }
}
