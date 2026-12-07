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

## Showing a stuck cone

The mentors' dashboard has a light that turns red when your code decides the cone is stuck. Tell it with this call, which every group uses:

```java
JamIndicator.setJammed(true);   // the cone is stuck
JamIndicator.setJammed(false);  // it is not stuck any more
```

- It lives in `src/main/java/frc/robot/JamIndicator.java`.
- Don't rename it or change what it publishes, or the dashboard won't see your robot.

## Running on the fixture

There is one laptop at the fixture, the shop laptop. It is the only thing that can enable the robot, so that is where you deploy from.

1. On your own laptop, commit and push your branch.
2. On the shop laptop, open the `feds-central/robot/2027-challenge` folder in 2026 WPILib VS Code. Open that folder itself, not the top of the repo, or the deploy command won't find the project.
3. In its terminal, get your branch:
   ```
   git fetch
   git checkout bot-challenge-X
   git pull
   ```
4. Deploy: press Ctrl+Shift+P and run `WPILib: Deploy Robot Code`. Wait for it to say the build was successful.
5. Open FRC Driver Station. Wait for Communications and Robot Code to turn green.
6. Make sure everyone is clear of the rollers, then click Enable. Enter disables. Space is the emergency stop.

Don't edit code on the shop laptop. Fix it on yours, push, and pull again. If you leave changes on it, the next group can't switch to their branch.

The robot code writes its log files to a USB stick plugged into the roboRIO. Leave the stick in.
