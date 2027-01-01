# SkyScope — Night-Sky Observation & Quality Monitoring Workbench

**Course:** CS2010 — Object-Oriented Programming  
**Department:** Space Science and Engineering, Shaggar Institute of Technology (SIT)  
**Group:** 05

## Project overview

SkyScope is a Java object-oriented application and companion web interface for managing observing sites, recording astronomical observation sessions, estimating observation quality, comparing sites, and viewing lunar information. The Java application persists sites and observations in CSV files. The web interface provides an interactive site comparison and live observation scorer.

## Project links

- **GitHub Pages website:** https://kaku-dano.github.io/SkyScope/
- **GitHub repository:** https://github.com/kaku-dano/SkyScope

## Project structure

```text
index.html                    Web interface
script.js                     Web scoring, site management and browser storage
src/
  ObservingSite.java           Observing-site model and validation
  SkyConditions.java           Cloud, lunar illumination and transparency values
  ObservationSession.java      Abstract base class for observation sessions
  DeepSkySession.java          Deep-sky session and scoring implementation
  SatellitePassSession.java    Satellite-pass session and scoring implementation
  LightPollutionSurvey.java    Light-pollution survey and scoring implementation
  ObservationManager.java      Site/session management, ranking, search and CSV I/O
  Main.java                    Java console application entry point
  SkyScopeTest.java            Automated test runner
  MoonPhase.java               Lunar phase enumeration
  MoonPhaseCalculator.java     Lunar phase, age and illumination calculations
  LunarCalendar.java           Monthly and daily lunar information display
```

## Main Java concepts used

- **Encapsulation:** model fields are private and accessed through validated methods.
- **Inheritance:** `DeepSkySession`, `SatellitePassSession`, and `LightPollutionSurvey` extend `ObservationSession`.
- **Abstraction:** `ObservationSession` defines the common session contract.
- **Polymorphism:** the manager stores different session subclasses as `ObservationSession` references and calls their overridden scoring methods.
- **Collections:** `ArrayList` stores sites and logs; `HashMap` supports site lookup by ID.
- **File handling:** buffered readers/writers persist records to CSV files.
- **Date/time API:** `LocalDate` and the lunar calculator provide date-based lunar estimates.

## Presentation review improvements incorporated

The following six improvements have been incorporated into the submitted source. The Java-focused changes are recorded as presentation-feedback improvements. The astronomy-focused changes are recorded as improvements made after reviewing the observing and lunar features; they are not presented as comments from the Java teacher.

1. **More reliable exception handling and input validation.** CSV import now validates each row separately, reports malformed records, and continues loading other valid rows. Numeric console input rejects non-finite values. Deep-sky target magnitude is validated before storage.
2. **Stronger object-oriented data handling.** The abstract session hierarchy and polymorphic scoring are retained; subclass-specific target magnitude validation is enforced, and unsupported session types are no longer silently converted to deep-sky sessions.
3. **Expanded automated testing.** Tests now cover invalid target magnitude, unused session ID generation, site suitability labels, and automatic lunar illumination in scoring. CSV tests also verify that unsupported record types are skipped while valid records still load.
4. **More informative lunar calendar.** The monthly calendar displays lunar age in addition to phase and illumination. The daily lunar information view continues to show all three values.
5. **Clearer observing-site evaluation.** Site comparison labels the average observation score as Highly Suitable, Moderately Suitable, or Limited Conditions. Recorded session scores already incorporate Bortle class, cloud cover, lunar illumination, and atmospheric transparency.
6. **Automatic lunar illumination in observation scoring.** The Java console flow and web scorer calculate lunar illumination from the current observation date, display the phase/age information, and use the calculated percentage in scoring. Users no longer need to enter lunar illumination manually. The estimate is educational and should not be treated as a precision ephemeris.

## Compile and run (Java 17+)

Open a terminal in the project folder and run:

```bash
cd src
javac *.java
java Main
```

The application reads/writes `sites.csv` and `logs.csv` in the current working directory. If no site file exists, the application initializes its sample Ethiopian observing sites and sample observations.

## Run automated tests

From the `src` directory:

```bash
javac *.java
java SkyScopeTest
```

The final revised source was compiled and the test runner completed with **19 passed, 0 failed**.

## Important note about lunar calculations

The lunar phase and illumination values use a simplified synodic-month model evaluated at 12:00 UTC. They are appropriate for an educational observing planner, not precision astronomical planning or navigation.
