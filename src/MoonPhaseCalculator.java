import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

/**
 * Estimates the Moon's phase and illuminated fraction using its age in the synodic month.
 * This is suitable for an educational calendar, not navigation or precision astronomical work.
 */
public final class MoonPhaseCalculator {
    // Mean synodic lunar cycle length in days.
    private static final double SYNODIC_MONTH_DAYS = 29.530588853;

    /*
     * Reference new moon: 2000-01-06 18:14 UTC.
     * Julian date approximately 2451550.1.
     */
    private static final double REFERENCE_NEW_MOON_JD = 2451550.1;

    // Ordered 8-bucket cycle matching phaseIndex modulo 8.
    private static final MoonPhase[] PHASES = {
        MoonPhase.NEW_MOON,
        MoonPhase.WAXING_CRESCENT,
        MoonPhase.FIRST_QUARTER,
        MoonPhase.WAXING_GIBBOUS,
        MoonPhase.FULL_MOON,
        MoonPhase.WANING_GIBBOUS,
        MoonPhase.LAST_QUARTER,
        MoonPhase.WANING_CRESCENT
    };

    private MoonPhaseCalculator() {
        // Utility class; do not instantiate.
    }

    /**
     * Returns the estimated lunar phase at 12:00 UTC on the supplied date.
     */
    public static MoonPhase getPhase(LocalDate date) {
        double age = getMoonAgeDays(date);
        // Shift by half a bucket (+0.5) so buckets center on each nominal phase.
        int phaseIndex = (int) Math.floor((age / SYNODIC_MONTH_DAYS) * 8.0 + 0.5);
        return PHASES[phaseIndex % 8];
    }

    /**
     * Returns an estimated illuminated percentage (0 to 100) for the date,
     * evaluated at 12:00 UTC.
     */
    public static double getIlluminationPercent(LocalDate date) {
        double age = getMoonAgeDays(date);
        // Cosine illumination model: 0 at new moon, 1 at full moon.
        double fraction = (1.0 - Math.cos(2.0 * Math.PI * age
                / SYNODIC_MONTH_DAYS)) / 2.0;
        return fraction * 100.0;
    }

    /**
     * Returns the estimated age of the Moon in days since the previous
     * astronomical new moon, in the range [0, synodic month).
     */
    public static double getMoonAgeDays(LocalDate date) {
        ZonedDateTime utcNoon = date.atTime(12, 0).atZone(ZoneOffset.UTC);
        double julianDate = toJulianDate(utcNoon);
        double elapsed = julianDate - REFERENCE_NEW_MOON_JD;
        double age = elapsed % SYNODIC_MONTH_DAYS;

        // Normalize negative remainder for dates before the reference epoch.
        if (age < 0.0) {
            age += SYNODIC_MONTH_DAYS;
        }
        return age;
    }

    /**
     * Approximate Julian Date conversion for a UTC date/time.
     */
    private static double toJulianDate(ZonedDateTime dateTime) {
        int year = dateTime.getYear();
        int month = dateTime.getMonthValue();
        int day = dateTime.getDayOfMonth();

        double hour = dateTime.getHour()
                + dateTime.getMinute() / 60.0
                + dateTime.getSecond() / 3600.0
                + dateTime.getNano() / 3_600_000_000_000.0;

        // Treat Jan/Feb as months 13/14 of the prior year for the Gregorian formula.
        if (month <= 2) {
            year--;
            month += 12;
        }

        // Gregorian calendar century correction terms.
        int a = year / 100;
        int b = 2 - a + a / 4;

        return Math.floor(365.25 * (year + 4716))
                + Math.floor(30.6001 * (month + 1))
                + day + b - 1524.5 + hour / 24.0;
    }

    /**
     * Returns true when the date is within the chosen number of days from
     * either a new moon or a full moon. A small window around new moon is
     * especially useful for deep-sky observing.
     */
    public static boolean isNearNewMoon(LocalDate date, double windowDays) {
        double age = getMoonAgeDays(date);
        // Wrap distance across the 0 / synodic-month boundary.
        double distanceFromNewMoon = Math.min(
                age, SYNODIC_MONTH_DAYS - age);
        return distanceFromNewMoon <= windowDays;
    }

    /**
     * Returns true when the date is close to full moon.
     */
    public static boolean isNearFullMoon(LocalDate date, double windowDays) {
        double age = getMoonAgeDays(date);
        double distanceFromFullMoon = Math.abs(
                age - SYNODIC_MONTH_DAYS / 2.0);
        return distanceFromFullMoon <= windowDays;
    }

    public static double getSynodicMonthDays() {
        return SYNODIC_MONTH_DAYS;
    }
}
