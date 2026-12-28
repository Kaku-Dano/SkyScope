import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Locale;

/**
 * Prints a monthly lunar calendar to the console.
 */
public final class LunarCalendar {

    private LunarCalendar() {
        // Utility class; do not instantiate.
    }

    /**
     * Prints every date in the selected month with its estimated lunar phase
     * and illumination percentage.
     */
    public static void printMonth(int year, int month) {
        // Build YearMonth to resolve month length and display name.
        YearMonth yearMonth = YearMonth.of(year, month);

        System.out.println();
        System.out.println("========== SKY SCOPE LUNAR CALENDAR ==========");
        System.out.println(yearMonth.getMonth().getDisplayName(
                TextStyle.FULL, Locale.ENGLISH) + " " + year);
        System.out.println("----------------------------------------------");
        System.out.printf("%-12s %-22s %12s%n",
                "Date", "Moon Phase", "Illumination");
        System.out.println("----------------------------------------------");

        // Iterate 1-based day numbers across the month.
        for (int day = 1; day <= yearMonth.lengthOfMonth(); day++) {
            LocalDate date = yearMonth.atDay(day);
            MoonPhase phase = MoonPhaseCalculator.getPhase(date);
            double illumination =
                    MoonPhaseCalculator.getIlluminationPercent(date);

            // Flag only the first matching threshold window.
            String note = "";
            if (MoonPhaseCalculator.isNearNewMoon(date, 2.0)) {
                note = "  * Good deep-sky window";
            } else if (MoonPhaseCalculator.isNearFullMoon(date, 1.0)) {
                note = "  * Near Full Moon";
            }

            System.out.printf("%-12s %-22s %10.1f%%%s%n",
                    date, phase.getDisplayName(), illumination, note);
        }

        System.out.println("----------------------------------------------");
        System.out.println("* Deep-sky window is an estimate based on dates");
        System.out.println("  within two days of the calculated New Moon.");
        System.out.println("==============================================");
    }

    /**
     * Prints the lunar information for one date.
     */
    public static void printDay(LocalDate date) {
        // Query phase, illumination, and age separately from the calculator.
        MoonPhase phase = MoonPhaseCalculator.getPhase(date);
        double illumination =
                MoonPhaseCalculator.getIlluminationPercent(date);

        System.out.println();
        System.out.println("Lunar information for " + date);
        System.out.println("Phase: " + phase.getDisplayName());
        System.out.printf("Illumination: %.1f%%%n", illumination);
        System.out.printf("Moon age: %.2f days%n",
                MoonPhaseCalculator.getMoonAgeDays(date));
    }
}
