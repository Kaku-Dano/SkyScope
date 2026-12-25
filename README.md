# SkyScope — Night-Sky Observation & Quality Monitoring Application (Java OOP)

**Course:** CS2010 (Object-Oriented Programming)  
**Department:** Space Science and Engineering, Shaggar Institute of Technology (SIT)  
**Group:** 05

## Project Structure

```
src/
├── ObservingSite.java        # Encapsulated site model with validation & coordinates
├── SkyConditions.java        # Atmospheric & lunar condition model (0-100%, 1-10)
├── ObservationSession.java   # Abstract base class defining polymorphic calculateScore()
├── DeepSkySession.java       # Concrete subclass for galaxies & nebulae
├── SatellitePassSession.java # Concrete subclass for satellite passes (ISS, ETRSS-1)
├── LightPollutionSurvey.java # Concrete subclass for SQM-L skyglow surveys
├── ObservationManager.java   # ArrayList + HashMap storage, search/filter/sort, CSV I/O
├── Main.java                 # Console CLI with default Ethiopian observing sites
├── SkyScopeTest.java         # Standalone unit & integration test suite
├── MoonPhase.java              # Enum defining the eight recognized lunar phases
├── MoonPhaseCalculator.java    # Calculates lunar phase, Moon age & illumination percentage
├── LunarCalendar.java          # Generates monthly lunar calendars with daily phase information
├── LunarCalendarApp.java       # Standalone console interface for the Lunar Calendar module
└── LunarCalendarTest.java      # Tests lunar phase calculations and illumination values
```

## Compile & Run (Java 17+)

```bash
cd src
javac *.java
java Main
```

## Run Automated Tests

```bash
cd src
java SkyScopeTest
```
