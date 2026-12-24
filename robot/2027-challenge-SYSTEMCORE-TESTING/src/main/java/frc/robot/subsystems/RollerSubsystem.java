// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

import static org.wpilib.units.Units.Rotations;
import static org.wpilib.units.Units.Volts;
import java.util.function.DoubleSupplier;
import org.littletonrobotics.junction.Logger;
import org.wpilib.units.measure.Angle;
import org.wpilib.units.measure.Voltage;
import org.wpilib.system.Timer;
import org.wpilib.tunable.Tunable;
import org.wpilib.tunable.TunableConfig;
import org.wpilib.tunable.TunableDouble;
import org.wpilib.command2.Command;
import org.wpilib.command2.SubsystemBase;
import frc.robot.JamIndicator;
import frc.robot.RobotMap;
import frc.robot.util.ReadingsInWindow;

public class RollerSubsystem extends SubsystemBase {

  // NOTE: [p1] consts here (before in RobotMap which can get overwhelming with all constants) + a redeploy for every tweak)
  // NOTE: [p1] consts are now tunable in elastic
  // NOTE: [p2] names are kCamelCase w/ units (before like krollerStallCurrent so hard to read)
  // Tunable at /Tuning/Roller/<name> in NetworkTables; each starts at the value here.
  private static final String kTuningFolder = "/Tuning/Roller/";
  private static final TunableDouble kRollerStallCurrentAmps = TunableDouble.create(39);
  
  private static final TunableDouble kConeLengthRotations = TunableDouble.create(2.75);
  private static final TunableDouble kOuttakeSeconds = TunableDouble.create(0.75);
  private static final TunableDouble kInVolts = TunableDouble.create(1.0);
  private static final TunableDouble kOutVolts = TunableDouble.create(-1.0);
  // loops to back out after a stall
  private static final TunableDouble kBackOffLoops = TunableDouble.create(1);
  // NOTE: [p1] ignore first 0.2s (before 0.5s so a jam right away could get missed maybe?)
  // ignore the current spike at start
  private static final TunableDouble kIgnoreStartSeconds = TunableDouble.create(0.2);
  // NOTE: [p2] gave back-off speed a name (before .1 was just by itself in code, didn't know what it was)
  // Multiplier on pull in voltage for edging off to not let the cone back out after a stall for MEDIUM distance test
  private static final TunableDouble kEdgeOffVoltsFactor = TunableDouble.create(0.1);

  public enum roller_state {
    // NOTE: [p2] one state per line (before all wrapped together so hard to read)
    INTAKE_NORMAL(kInVolts),
    INTAKE_REVERSE(kOutVolts),
    STOP(() -> 0.0),
    PULL_UNTIL_STALL(kInVolts),
    JAM_DETECT_IN(kInVolts),
    EJECT(kOutVolts),
    EDGE_OFF(() -> kOutVolts.get() * kEdgeOffVoltsFactor.get());

    // read each time the state is applied, so a tuned value takes effect on the next state change
    private final DoubleSupplier targetVolts;

    roller_state(DoubleSupplier targetVolts) {
      this.targetVolts = targetVolts;
    }

    public Voltage getVoltage() {
      return Volts.of(targetVolts.getAsDouble());
    }
  }

  private double currentCount = 0;
  private final ReadingsInWindow stallReadings = new ReadingsInWindow();
  private RollerIO io;
  private final RollerIOInputsAutoLogged inputs = new RollerIOInputsAutoLogged();
  private roller_state currentState = roller_state.STOP;
  private Timer stateTimer = new Timer();
  private Timer tagLastSeenTimer = new Timer();
  private boolean jamFlag = false;

  public RollerSubsystem(RollerIO io) {
    this.io = io;
  }

  @Override
  public void periodic() {
    io.updateInputs(inputs);
    Logger.processInputs("Roller", inputs);

    switch (currentState) {
      // NOTE: [p2] empty cases merged (before each had its own empty break, which is more clutter)
      case INTAKE_NORMAL:
      case INTAKE_REVERSE:
      case STOP:
        // no periodic behavior needed: setState already applied the voltage
        break;

      case PULL_UNTIL_STALL:
        pullUntilStall();
        break;
      case EJECT:
        if (stateTimer.hasElapsed(kOuttakeSeconds.get())) {
          setState(roller_state.STOP);
        }
        break;
      case JAM_DETECT_IN:
        // ignore initial current spike
        if (!stateTimer.hasElapsed(kIgnoreStartSeconds.get()))
          break;

        if (isStalled()) {
          // NOTE: [p1] reusing same stall detection (DRY) (before 1 spike over 39A was considered a jam, could falsely trigger)
          if (isConeShortOfEnd()) {
            setJamFlag(true);
            setState(roller_state.EJECT);
          } else {
            setState(roller_state.EDGE_OFF);
          }
        }
        break;
      case EDGE_OFF:
        currentCount++;
        if (currentCount > kBackOffLoops.get()) {
          setState(roller_state.STOP);
        }
        break;
      default:
        break;
    }

    Logger.recordOutput("Robot/Roller/State", currentState.toString());
    Logger.recordOutput("Robot/Roller/TimerSeconds", stateTimer.get());
    Logger.recordOutput("Robot/Roller/JamFlag", jamFlag);
  }

  private void pullUntilStall() {
    // ignore initial current spike
    if (!stateTimer.hasElapsed(kIgnoreStartSeconds.get()))
      return;

    if (isStalled()) {
      setState(roller_state.EDGE_OFF);
    }
  }

  public double getPositionRotations() {
    return inputs.rollerMotorPositionRotations;
  }

  public double getCurrentAmps() {
    return inputs.rollerMotorCurrentAmps;
  }

  public roller_state getCurrentState() {
    return currentState;
  }

  public void setVoltage(Voltage voltage) {
    io.setVoltage(voltage);
  }

  public void setPosition(Angle position) {
    io.setPosition(position);
  }

  public void setState(roller_state state) {
    setPosition(Rotations.of(0));
    setVoltage(state.getVoltage());
    stateTimer.reset();
    stateTimer.start();
    currentState = state;
    currentCount = 0;
    stallReadings.reset();
  }

  // NOTE: [p1] stall = 16 of last 20 (before counted to 16 w/o reset so spread out spikes = stall)
  /** Records this current reading and returns true when the rollers have stalled. */
  public boolean isStalled() {
    stallReadings.add(getCurrentAmps() >= kRollerStallCurrentAmps.get());
    return stallReadings.isTriggered();
  }

  /** True when the rollers have turned less than a whole cone's length since the state began. */
  private boolean isConeShortOfEnd() {
    return getPositionRotations() < kConeLengthRotations.get();
  }

  public void setJamFlag(boolean flagStatus) {
    this.jamFlag = flagStatus;
    // NOTE: [p0] JamIndicator shows the jam on elastic (before never called so JAMMED never shown)
    JamIndicator.setJammed(flagStatus);
  }

  // NOTE: [p2] removed unused code + imports
  public Command setStateCommand(roller_state state) {
    return runOnce(() -> setState(state));
  }
}
