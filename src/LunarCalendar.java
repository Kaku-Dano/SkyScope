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
     * Prints a month of lunar information to help plan nights for observing.
     *
     * <p>Expanded after astronomical review: each date now includes estimated
     * Moon age alongside phase and illuminated percentage. A short note also
     * flags dates near new or full Moon to help with observing plans.</p>
     *
     * @param year calendar year to display
     * @param month month number from 1 (January) to 12 (December)
     * @throws java.time.DateTimeException if the year or month is not valid
     */
    public static void printMonth(int year, int month) {
        // Build YearMonth to resolve month length and display name.
        YearMonth yearMonth = YearMonth.of(year, month);

        System.out.println();
        System.out.println("========== SKY SCOPE LUNAR CALENDAR ==========");
        System.out.println(yearMonth.getMonth().getDisplayName(
                TextStyle.FULL, Locale.ENGLISH) + " " + year);
        System.out.println("----------------------------------------------");
        // Astronomical review improvement: include Moon age as another useful
        // planning detail alongside phase and illuminated fraction.
        System.out.printf("%-12s %-22s %12s %10s%n",
                "Date", "Moon Phase", "Illumination", "Age(days)");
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

            double age = MoonPhaseCalculator.getMoonAgeDays(date);
            System.out.printf("%-12s %-22s %10.1f%% %9.2f%s%n",
                    date, phase.getDisplayName(), illumination, age, note);
        }

        System.out.println("----------------------------------------------");
        System.out.println("* Deep-sky window is an estimate based on dates");
        System.out.println("  within two days of the calculated New Moon.");
        System.out.println("==============================================");
    }

    /**
     * Prints the estimated phase, illumination, and age for one calendar date.
     *
     * <p>Added after astronomical review so the daily view presents the same
     * expanded lunar information as the monthly calendar.</p>
     *
     * <p>The calculator evaluates the date at 12:00 UTC for a consistent daily value.</p>
     *
     * @param date date to describe; must not be {@code null}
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
