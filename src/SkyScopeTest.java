```java
import java.io.File;
import java.time.LocalDate;
import java.util.List;

/**
 * Zero-dependency integration and unit test runner for SkyScope OOP classes.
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

            ObservationManager reloaded = new ObservationManager();
            int sLoaded = reloaded.loadSitesFromCsv(tmpSites);
            int lLoaded = reloaded.loadLogsFromCsv(tmpLogs);

            assertTrue("Reloaded 1 site with comma in name",
                    sLoaded == 1 && reloaded.getSiteById("menagesha").getName().equals("Menagesha, Suba Forest"));
            List<ObservationSession> logs = reloaded.getLogs();
            assertTrue("Reloaded 1 DeepSkySession with comma in target",
                    lLoaded == 1 && logs.get(0) instanceof DeepSkySession
                            && logs.get(0).getTargetObject().equals("M31, Andromeda Core"));
        } finally {
            new File(tmpSites).delete();
            new File(tmpLogs).delete();
        }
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
```
