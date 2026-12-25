import java.time.LocalDate;

/**
 * Simple test class for the lunar calendar.
 * This does not require JUnit and does not modify SkyScopeTest.java.
 */
public class LunarCalendarTest {

    public static void main(String[] args) {
        testPhaseIsNotNull();
        testIlluminationRange();
        testMoonAgeRange();

        System.out.println("All Lunar Calendar tests passed.");
    }

    private static void testPhaseIsNotNull() {
        MoonPhase phase = MoonPhaseCalculator.getPhase(
                LocalDate.of(2026, 12, 25));
        if (phase == null) {
            throw new AssertionError("Moon phase must not be null.");
        }
    }

    private static void testIlluminationRange() {
        double illumination =
                MoonPhaseCalculator.getIlluminationPercent(
                        LocalDate.of(2026, 12, 25));

        if (illumination < 0.0 || illumination > 100.0) {
            throw new AssertionError(
                    "Illumination must be between 0 and 100.");
        }
    }

    private static void testMoonAgeRange() {
        double age = MoonPhaseCalculator.getMoonAgeDays(
                LocalDate.of(2026, 12, 25));

        if (age < 0.0
                || age >= MoonPhaseCalculator.getSynodicMonthDays()) {
            throw new AssertionError("Moon age is outside the valid range.");
        }
    }
}
