# SkyScope — Code Documentation

**CS2010 Object-Oriented Programming | Group 05**  
**Space Science and Engineering, Shaggar Institute of Technology**

## 1. Purpose of the application

SkyScope is a night-sky observation and site-quality workbench. It allows a user to register observing locations, record different types of observation sessions, calculate a quality score, compare observing locations, search and sort saved records, and view lunar phase information.

Project links:
- Website: https://kaku-dano.github.io/SkyScope/
- Source repository: https://github.com/kaku-dano/SkyScope

## 2. Class documentation

| Class | Responsibility |
|---|---|
| `ObservingSite` | Represents an observing location. Stores its ID, name, Bortle class, coordinates and recommended observing use. Setters validate values. |
| `SkyConditions` | Stores cloud-cover percentage, Moon illumination percentage and atmospheric transparency. Validates the permitted ranges. |
| `ObservationSession` | Abstract parent class containing common session information and abstract methods for score calculation, session type, score explanation and CSV metric. |
| `DeepSkySession` | Represents deep-sky observations. Calculates a score that strongly penalizes cloud, moonlight and light pollution. |
| `SatellitePassSession` | Represents satellite-pass observations. Its scoring weights prioritize cloud-free conditions and are more tolerant of moonlight and Bortle class. |
| `LightPollutionSurvey` | Represents a skyglow/SQM survey. Its scoring places a strong emphasis on the site's Bortle class. |
| `ObservationManager` | Registers and updates sites, manages observation sessions, searches/filters/sorts logs, ranks sites and reads/writes CSV files. |
| `Main` | Provides the console menu and collects user input to call the manager and session classes. |
| `SkyScopeTest` | Runs the project's dependency-free unit and integration checks. |
| `MoonPhase` | Enumerates the eight main lunar phases. |
| `MoonPhaseCalculator` | Calculates estimated lunar phase, age and illumination for a supplied date. |
| `LunarCalendar` | Displays monthly lunar phase/illumination/age information and daily lunar details. |

## 3. How the classes work together

1. `Main` starts the program and creates an `ObservationManager`.
2. The manager loads saved observing sites and logs from CSV, or initializes sample data when no site file exists.
3. When a user records an observation, `Main` collects the site, session type, target, cloud cover and transparency.
4. `MoonPhaseCalculator` calculates lunar phase and illumination automatically for the current observation date. `Main` places the calculated illumination into a `SkyConditions` object.
5. `Main` creates the appropriate subclass: `DeepSkySession`, `SatellitePassSession`, or `LightPollutionSurvey`.
6. The manager stores the session through an `ObservationSession` reference. Calling `calculateScore()` uses polymorphism to execute the subclass-specific formula.
7. The manager can rank sites from recorded scores, search/filter/sort logs and persist data in CSV files.
8. The lunar calendar can be opened separately from the main menu.

## 4. Main methods and responsibilities

- `ObservationSession.calculateScore()` — abstract contract implemented by each observation type.
- `ObservationSession.getQualityTier()` — converts a numeric score into Excellent, Fair or Poor.
- `DeepSkySession.calculateScore()` — calculates the deep-sky quality score.
- `SatellitePassSession.calculateScore()` — calculates the satellite-pass quality score.
- `LightPollutionSurvey.calculateScore()` — calculates the light-pollution survey score.
- `ObservationManager.registerSite()` — adds a site while rejecting duplicate IDs.
- `ObservationManager.addSession()` — stores a session and returns its calculated score.
- `ObservationManager.compareSites()` — ranks sites using their average recorded score or a Bortle-based estimate when no logs exist.
- `ObservationManager.loadSitesFromCsv()` / `loadLogsFromCsv()` — reads saved data and isolates malformed rows.
- `ObservationManager.saveSitesToCsv()` / `saveLogsToCsv()` — writes sites and sessions to CSV.
- `ObservationManager.generateNextSessionId()` — returns the first unused `OBS-n` identifier.
- `MoonPhaseCalculator.getPhase()` — estimates the lunar phase.
- `MoonPhaseCalculator.getIlluminationPercent()` — estimates the illuminated percentage.
- `MoonPhaseCalculator.getMoonAgeDays()` — estimates the Moon's age in days.
- `LunarCalendar.printMonth()` — prints phase, illumination and lunar age for each day in a month.

## 5. Presentation review improvements incorporated

The six improvements below are documented as changes incorporated into the final code. The Java-focused items are described as presentation-feedback improvements, while the astronomy-focused items are described as post-review improvements. No feedback is attributed to a named reviewer.

1. **Exception handling and validation:** CSV records are processed individually so a malformed row does not stop valid rows from loading. Non-finite numeric console input is rejected, and deep-sky target magnitude is validated.
2. **Object-oriented design and data integrity:** the abstract `ObservationSession` hierarchy and overridden scoring methods remain the common design. Unknown CSV session types are rejected rather than silently mapped to a different subclass; subclass-specific magnitude validation is enforced.
3. **Automated testing:** the test suite includes checks for invalid magnitude, unused IDs, suitability labels, automatic lunar scoring and malformed/unsupported CSV records.
4. **Lunar information:** the monthly calendar now includes Moon age alongside phase and illumination.
5. **Observing-site evaluation:** site comparison now presents an easy-to-read suitability label based on average observation score. The underlying session scores account for Bortle class, clouds, Moon illumination and transparency.
6. **Automatic lunar scoring:** the Java and web scoring interfaces calculate Moon illumination for the current date and use it automatically. The manual lunar-illumination input has been removed from the scorer.

## 6. Compile, run and test

Requirements: Java 17 or later.

```bash
cd src
javac *.java
java Main
```

Run tests:

```bash
cd src
javac *.java
java SkyScopeTest
```

The revised Java source compiled successfully and the test runner reported **19 passed, 0 failed**.

## 7. Data files and limitations

- `sites.csv` stores site details.
- `logs.csv` stores observation sessions and their conditions/metrics.
- The lunar model uses a mean synodic month and a reference new-moon epoch, evaluated at 12:00 UTC. It is an educational approximation, not a precision ephemeris.
- The website stores site and observation data in browser `localStorage`; browser data is separate from the Java application's CSV files.
