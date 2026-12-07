# 2027-challenge -- FEDS Team 201 Training Challenge

Starter robot project for the student training challenge. It has the same structure as the 2026 robot code (`robot/2026-rebuilt`) but with everything stripped out: no subsystems, no bindings, no autos. Look for `TODO: impl me` comments to find what you need to fill in. Built with WPILib 2026 and GradleRIO, using CTRE Phoenix 6 for motors and AdvantageKit for logging.

## Gradle Commands

Run from the `robot/2027-challenge/` directory.

| Command | What it does |
|---|---|
| `./gradlew build` | Compile and run all tests |
| `./gradlew test` | Run tests only |
| `./gradlew deploy` | Deploy robot code to the roboRIO |
| `./gradlew simulateJava` | Run robot code in simulation (opens the Sim GUI + Driver Station) |
| `./gradlew clean` | Delete the build directory |
| `./gradlew Glass` | Launch the Glass dashboard tool |
| `./gradlew ShuffleBoard` | Launch the ShuffleBoard dashboard tool |
| `./gradlew SysId` | Launch the SysId characterization tool |
| `./gradlew javadoc` | Generate Javadoc API documentation |
| `./gradlew dependencies` | Display all project dependencies |

Test report is generated at `build/reports/tests/test/index.html`.
