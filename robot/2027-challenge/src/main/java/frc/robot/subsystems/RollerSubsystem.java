// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

import static edu.wpi.first.units.Units.Amps;
import static edu.wpi.first.units.Units.Rotations;
import static edu.wpi.first.units.Units.Volt;
import static edu.wpi.first.units.Units.Volts;
import org.littletonrobotics.junction.Logger;
import edu.wpi.first.units.measure.Angle;
import edu.wpi.first.units.measure.AngularVelocity;
import edu.wpi.first.units.measure.Current;
import edu.wpi.first.units.measure.Voltage;
import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.InstantCommand;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.RobotMap;
import frc.robot.RobotMap.RollerConstants;

public class RollerSubsystem extends SubsystemBase {

  public enum roller_state {
    INTAKE_NORMAL(RobotMap.RollerConstants.kInVolts), INTAKE_REVERSE(
        RobotMap.RollerConstants.kOutVolts), STOP(Volts.of(0)), PULL_UNTIL_STALL(
            RobotMap.RollerConstants.kInVolts), HOLD_CONE(
                RobotMap.RollerConstants.krollerholdConeVoltage), JAM_DETECT_IN(
                    RobotMap.RollerConstants.kInVolts), EJECT(
                        RobotMap.RollerConstants.kOutVolts), VISION_DISTANCE_WAIT(
                            Volts.of(0)), EDGE_OFF(RobotMap.RollerConstants.kOutVolts.times(.1));

    private final Voltage targetVoltage;


    roller_state(Voltage targetVoltage) {
      this.targetVoltage = targetVoltage;
    }

    public Voltage getVoltage() {
      return targetVoltage;
    }
  }


  private double currentCount = 0;
  private RollerIO io;
  private final RollerIOInputsAutoLogged inputs = new RollerIOInputsAutoLogged();
  private roller_state currentState = roller_state.STOP;
  private Timer stateTimer = new Timer();
  private boolean jamFlag = false;

  /** Creates a new RollerSubsystem. */
  public RollerSubsystem(RollerIO io) {
    this.io = io;

  }

  @Override
  public void periodic() {
    io.updateInputs(inputs);
    Logger.processInputs("Roller", inputs);

    switch (currentState) {
      case INTAKE_NORMAL:

        break;

      case INTAKE_REVERSE:
        break;

      case STOP:
        break;

      case HOLD_CONE:
        break;

      case PULL_UNTIL_STALL:
        // ignore initial current spike
        if (!stateTimer.hasElapsed(.5))
          break;

        if (getCurrentAmps() >= RobotMap.RollerConstants.krollerStallCurrent.in(Amps)) {
          currentCount++;
          if (currentCount > 15) {
            setState(roller_state.EDGE_OFF);
          }
        }
        break;
      case EJECT:
        if (stateTimer.hasElapsed(RobotMap.RollerConstants.kOuttakeTime)) {
          setState(roller_state.STOP);
          setJamFlag(false);
        }
        break;
      case JAM_DETECT_IN:
        // ignore initial current spike
        if (!stateTimer.hasElapsed(.5))
          break;

        if (isIntakeJammed()) {
          setJamFlag(true);
          setState(roller_state.EJECT);
        } else if (getCurrentAmps() >= RobotMap.RollerConstants.krollerStallCurrent.in(Amps)) {
          currentCount++;
          if (currentCount > RobotMap.RollerConstants.kcurrentCountForStall)
            setState(roller_state.EDGE_OFF);
        }
        break;
      case VISION_DISTANCE_WAIT:
        if (RobotMap.VisionConstants.isAprilTagInRange()) {
          setState(roller_state.PULL_UNTIL_STALL);
        }

        break;

      case EDGE_OFF:
        currentCount++;
        if (currentCount > RobotMap.RollerConstants.kcurrentCountForBackOut) {
          setState(roller_state.STOP);
        }
        break;
      default:
        break;
    }

    Logger.recordOutput("Robot/Roller/State", currentState.toString());
    Logger.recordOutput("Robot/Roller/TimerSeconds", stateTimer.get());
    Logger.recordOutput("Robot/Roller/AprilTagDistance",
        RobotMap.VisionConstants.getAprilTagDistance());
    Logger.recordOutput("Robot/Roller/JamFlag", jamFlag);
  }

  public double getPositionRotations() {
    return inputs.rollerMotorPositionRotations;
  }

  public double getRollerVelocityRotationsPerSecond() {
    return inputs.rollerMotorVelocityRotationsPerSecond;
  }

  public double getAppliedVoltageVolts() {
    return inputs.rollerMotorAppliedVoltageVolts;
  }

  public double getCurrentAmps() {
    return inputs.rollerMotorCurrentAmps;
  }

  public Voltage getTargetVoltage() {
    return currentState.getVoltage();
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
  }

  public boolean isIntakeJammed() {
    if (inputs.rollerMotorCurrentAmps >= RobotMap.RollerConstants.krollerStallCurrent.in(Amps)) {
      if (inputs.rollerMotorPositionRotations < RobotMap.RollerConstants.kConeLengthRotations
          .in(Rotations))
        return true;
    }
    return false;
  }

  public void setJamFlag(boolean flagStatus) {
    this.jamFlag = flagStatus;
  }

  public Command setStateCommand(roller_state state) {
    return runOnce(() -> setState(state));
  }

  public Command commandRun() {
    return new InstantCommand(() -> setState(roller_state.INTAKE_NORMAL));
  }

  public Command commandStop() {
    return new InstantCommand(() -> setState(roller_state.STOP));
  }
}
