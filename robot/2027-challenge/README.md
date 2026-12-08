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

## The dashboard

`src/main/deploy/elastic-layout.json` is a layout for the Elastic dashboard. In Elastic, open it with File > Open Layout. It works with the simulator and with the real robot, and it has two things on it:

- The JAMMED light, which follows `JamIndicator.setJammed(...)`.
- A graph of your motor current. It stays empty until your code logs the current under this exact name, every loop:

```java
Logger.recordOutput("EndEffector/StatorCurrentAmps", motor.getStatorCurrent().getValueAsDouble());
```

## Trying your code without the robot

The simulator runs your code on your laptop with a pretend motor, a pretend cone and a pretend Limelight. Use it to check your logic before your turn at the fixture.

Set it up once. Where you create your motor, hand it to the simulator:

```java
motor = new TalonFX(...);
ChallengeSim.attach(motor);
```

To run it:

1. In VS Code press Ctrl+Shift+P and run `WPILib: Simulate Robot Code`. Tick `Sim GUI` if it asks. From a terminal it is `./gradlew simulateJava`.
2. In the window that opens, find `Robot State` and click `Teleoperated`. That is the same as Enable.
3. Keep the simulator window in front. It only hears your keyboard while it is the active window.

The keyboard is the controller:

| Key | What it is |
|---|---|
| `x` `y` `a` `b` | The X, Y, A and B buttons |
| `t` | Right trigger (RT) |
| `r` | Right bumper (RB) |
| `l` | Left trigger (LT) |
| `c` | Put in a game piece. Press again to swap: cone, cube, nothing |
| up / down arrow | Slide the cone toward the rollers / away from them |
| `j` | Put a crooked cone on the rollers. It gets stuck partway in |

What you will see:

- The rollers, with spokes that turn when your motor runs.
- An orange cone. `c` puts it 3 inches from the rollers; the rollers can't grab it until you slide it in with the up arrow. It turns red when it is the crooked one.
- A red line where the cone stops. When the cone gets there it stops the rollers, and the motor current jumps, like on the real thing.
- A `JammedLight` square that turns red when your code calls `JamIndicator.setJammed(true)`.

What the pretend hardware does:

- Positive volts pull the cone in. The cube goes the opposite way, like on the real end effector: negative volts pull it in.
- If you set your motor to Inverted, the simulator follows it.
- Your motor's position, velocity and stator current read like the real ones. Read them the normal way, from your `TalonFX`.
- The pretend Limelight is named `limelight`. It sees AprilTag 23 while the cone is outside the rollers, and reports how far away it is.
- The gear ratio, roller size, tag number and Limelight name are in `ChallengeConstants.java`. Use them in your code if you like.

The numbers in the simulator are not the real robot's numbers. The pretend motor, rollers and cone are set up from a few measurements of the mentors' end effector, and yours will be different. Use the simulator to check that your code does the right things in the right order. Find your real numbers at the fixture.

## Running on the fixture

There is a laptop at the fixture that is already set up, the shop laptop. These are the steps for using it. You can also deploy and drive from your own laptop; the challenge doc says how to set that up.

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
