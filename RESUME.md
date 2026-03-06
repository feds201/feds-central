# Sim Layer Thinning — Resume for New Chat

## Goal

The simulator was doing too much work that should be handled by real robot code. The goal is to make subsystems exercise their real control loops (PID, motor commands) in simulation, and remove sim-side workarounds from `RebuiltSimManager`.

Areas considered OK as-is: Limelight AprilTag pipeline, Limelight ball detection pipeline, localization/pose estimation.

## Branch

`sim-components`

## Changes Made (all compile, all on this branch)

### Subsystem files (sim-only code added, except ShooterHood periodic):

1. **Spindexer.java** — Added `DCMotorSim` + `simulationPeriodic()`. No existing methods changed.
2. **Feeder.java** — Added `DCMotorSim` + `simulationPeriodic()`. No existing methods changed.
3. **ShooterWheels.java** — Added `DCMotorSim` + `simulationPeriodic()`. Set placeholder PID gains (kS=0.1, kP=0.5, kV=0.12, cruise=100, accel=200). Set placeholder velocity targets (SHOOTING=80, PASSING=40, LAYUP=30, HALFCOURT=60 RPS).
4. **ShooterHood.java** — Added `DCMotorSim` + `simulationPeriodic()`. Set placeholder PID gains (kS=0.1, kP=10, kD=0.5). Filled in AIMING_UP/DOWN cases in `periodic()` to command real motor (was empty before). Removed dead `setSimPosition()` method.
5. **RobotMap.java** — Changed `maxHoodAngle` from `Rotations.of(0)` to `Rotations.of(80.0/360.0)` and `minHoodAngle` to `Rotations.of(10.0/360.0)`.

### RebuiltSimManager.java:

6. **Module positions** — Replaced hardcoded `MODULE_OFFSET_M` with `TunerConstants.FrontLeft.LocationX/Y`, etc. Deleted `MODULE_OFFSET_M`.
7. **Hood control removed** — Deleted sim-side hood slew logic (`simHoodAngleRad`, `HOOD_ADJUST_RATE`, `HOOD_MIN_RAD`, `HOOD_MAX_RAD`, `HOOD_DEFAULT_RAD`). Now reads hood angle from `shooterHood.getPosition()`. Kept `HOOD_OFFSET_RAD` for visual offset.
8. **Launch speed from flywheel** — Replaced fixed `LAUNCH_SPEED_MPS = 6.0` with lambda that computes `flywheelRPS * FLYWHEEL_CIRCUMFERENCE_M`. Added `FLYWHEEL_DIAMETER_M = 0.1016` (4in) and `FLYWHEEL_CIRCUMFERENCE_M`.
9. **Animation from motor sim** — Spindexer/feeder angles now read from `subsystem.getPosition()` instead of hardcoded speed accumulators. Deleted `SPINDEXER_WHEEL_SPEED`, `FEEDER_ROLLER_SPEED`, `SHOOTER_ROLLER_SPEED` constants and `spindexerAngleAccum`/`feederAngleAccum` fields. Shooter wheel animation accumulates from real flywheel velocity. Intake roller accumulator kept (no easy access to roller motor position from IntakeSubsystem).

### NOT changed (confirmed OK as-is):

- IntakeSubsystem.java — already had proper DCMotorSim for both deploy motor and roller motor
- Localization pipeline — clean boundary, no issues
- Limelight sim pipelines — well-designed

## Issues Found During Testing

### Working:
- Sim runs, components show up in AdvantageScope
- Driving works
- Intake mechanism works (deploy/retract)

### Broken:

1. **Fuel LL detection doesn't trigger rollers** — `IntakeSubsystem.periodic()` reads `LimelightHelpers.getTV("limelight-one")` and when fuel is detected, calls `rollers.setState(RollerState.ON)`. The log says "fuel detected" is true but rollers aren't running. Investigate: the old code had a separate `RollersSubsystem` with `setState()`. Now it's merged into `IntakeSubsystem` with `setRollerState()`. Check if `periodic()` is calling the right method. Look at `IntakeSubsystem.periodic()` line 136: `rollers.setState(RollerState.ON)` — but `rollers` was `RollersSubsystem` which no longer exists. This may be referencing a stale field. Actually look at the current code — it uses `setRollerState()` directly and the field is gone. Re-read the current `IntakeSubsystem.periodic()` to check what it actually does now. THIS MAY BE A PRE-EXISTING BUG unrelated to our changes.

2. **Feeder wheels going backwards** — The `DCMotorSim` feeds `feederMotor.get() * 12.0` as input. Check if the motor inversion (`Clockwise_Positive`) means `.get()` returns negative values when RUN. May need to negate the animation angle or the motor sim input. Also check if the animation component pose uses `-feederAngle` vs `feederAngle` — the different feeder wheel components use alternating signs.

3. **Shooter wheels barely spin** — All PID gains are placeholder values and the velocity map (`kShootingVelocityMap`) only has entry `(0.0, 0.0)`. So `getTargetVelocityShooting()` returns 0 RPS regardless of distance. The `periodic()` SHOOTING case commands `motionMagicControl.withVelocity(getTargetVelocityShooting())` which is effectively 0. The enum default of `SHOOTING(RotationsPerSecond.of(80))` is only used by `setState()` (one-shot), not by `periodic()` which re-commands from the map each tick. **Fix options**: (a) populate the velocity map with real-ish values, or (b) have the SHOOTING case in `periodic()` use the enum velocity when the map returns 0, or (c) just populate the map. The real fix is to populate `kShootingVelocityMap` with entries.

4. **Shooter hood: ' moves it back but then it returns; ; doesn't work** — The hood state machine: `'` likely maps to AIMING_DOWN and `;` to AIMING_UP (or vice versa — check `RobotContainer.java` keybindings). When you release `'`, the state probably goes back to its previous state (IN), which commands `minHoodAngle`. And since both IN and AIMING_DOWN target `minHoodAngle`, the hood moves to min and stays. Meanwhile AIMING_UP targets `maxHoodAngle` — check if the position control actually works (PID gains may be too low, or the TalonFX sim state may need supply voltage set). Also: `setState()` calls `setAngle(state.getAngle())` — for AIMING_UP/DOWN the enum angle is `Rotations.of(0)`, not maxHoodAngle. The `periodic()` case then overrides with the correct target. But `setState()` first commands 0 before `periodic()` gets to run. This could cause a glitch. **The enum values for AIMING_UP/DOWN should probably be set to maxHoodAngle/minHoodAngle instead of 0.**

## Key Files to Read

- `robot/2026-rebuilt/src/main/java/frc/robot/sim/RebuiltSimManager.java` — main sim orchestrator
- `robot/2026-rebuilt/src/main/java/frc/robot/subsystems/shooter/ShooterWheels.java`
- `robot/2026-rebuilt/src/main/java/frc/robot/subsystems/shooter/ShooterHood.java`
- `robot/2026-rebuilt/src/main/java/frc/robot/subsystems/feeder/Feeder.java`
- `robot/2026-rebuilt/src/main/java/frc/robot/subsystems/spindexer/Spindexer.java`
- `robot/2026-rebuilt/src/main/java/frc/robot/subsystems/intake/IntakeSubsystem.java`
- `robot/2026-rebuilt/src/main/java/frc/robot/RobotMap.java` — constants, velocity/position maps
- `robot/2026-rebuilt/src/main/java/frc/robot/RobotContainer.java` — keybindings, command setup
- `robot/2026-rebuilt/src/main/java/frc/robot/sim/ShooterSim.java` — ball launching logic

## Debug Prints

All files have `System.out.println("[SIM-DEBUG] ...")` statements that need to be removed before committing. These were added intentionally for diagnosis.

## Things NOT Done (out of scope for now)

- Robot-side piece tracking (no physical sensors exist)
- Gyro rate injection (currently injects truth yaw directly)
- Shared robot physical constants (mass/MOI/bumper stay sim-only — they're not used by real robot code)
- Beam break sensors for feeder/spindexer staging (no physical sensors)
