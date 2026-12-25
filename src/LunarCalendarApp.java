import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Scanner;

/**
 * Standalone console entry point for the SkyScope Lunar Calendar feature.
 *
 * Run this class to use the lunar calendar without changing the existing
 * SkyScope Main.java application.
 */
public class LunarCalendarApp {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("======================================");
        System.out.println("       SKY SCOPE LUNAR CALENDAR       ");
        System.out.println("======================================");
        System.out.println("1. Show this month's lunar calendar");
        System.out.println("2. Show a selected month's calendar");
        System.out.println("3. Show lunar information for a date");
        System.out.println("0. Exit");
        System.out.print("Choose an option: ");

        if (!scanner.hasNextInt()) {
            System.out.println("Invalid input. Please enter a number.");
            scanner.close();
            return;
        }

        int choice = scanner.nextInt();

        try {
            switch (choice) {
                case 1:
                    YearMonth currentMonth = YearMonth.now();
                    LunarCalendar.printMonth(
                            currentMonth.getYear(),
                            currentMonth.getMonthValue());
                    break;

                case 2:
                    System.out.print("Enter year (e.g. 2027): ");
                    int year = scanner.nextInt();

                    System.out.print("Enter month (1-12): ");
                    int month = scanner.nextInt();

                    if (month < 1 || month > 12) {
                        System.out.println("Month must be between 1 and 12.");
                    } else {
                        LunarCalendar.printMonth(year, month);
                    }
                    break;

                case 3:
                    System.out.print("Enter date (YYYY-MM-DD): ");
                    String inputDate = scanner.next();
                    LocalDate date = LocalDate.parse(inputDate);
                    LunarCalendar.printDay(date);
                    break;

                case 0:
                    System.out.println("Thank you for using SkyScope.");
                    break;

                default:
                    System.out.println("Unknown option. Please run again.");
            }
        } catch (java.time.DateTimeException ex) {
            System.out.println("Invalid date or month. Please check your input.");
        } catch (java.util.InputMismatchException ex) {
            System.out.println("Invalid input. Please enter the requested values.");
        } finally {
            scanner.close();
        }
    }
}
