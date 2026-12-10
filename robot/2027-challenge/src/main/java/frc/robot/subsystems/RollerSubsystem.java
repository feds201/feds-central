// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

import static edu.wpi.first.units.Units.Volt;
import static edu.wpi.first.units.Units.Volts;
import org.littletonrobotics.junction.Logger;
import edu.wpi.first.units.measure.Angle;
import edu.wpi.first.units.measure.AngularVelocity;
import edu.wpi.first.units.measure.Current;
import edu.wpi.first.units.measure.Voltage;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.InstantCommand;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import edu.wpi.first.wpilibj2.command.sysid.SysIdRoutine;
import frc.robot.RobotMap;

public class RollerSubsystem extends SubsystemBase {

  public enum roller_state {
    INTAKE_NORMAL(Volts.of(6)), INTAKE_REVERSE(Volts.of(-6)), STOP(Volts.of(0)), PULL_UNTIL_STALL(
        Volts.of(6)), HOLD_CONE(
            Volts.of(RobotMap.RollerConstants.krollerholdConeVoltage)), JAM_DETECT_IN(Volts.of(6));

    private final Voltage targetVoltage;

    roller_state(Voltage targetVoltage) {
      this.targetVoltage = targetVoltage;
    }

    public Voltage getVoltage() {
      return targetVoltage;
    }
  }

  private RollerIO io = new RollerIOTalonFX();
  private final RollerIOInputsAutoLogged inputs = new RollerIOInputsAutoLogged();
  private roller_state currentState = roller_state.STOP;
  private boolean jammed = false;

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
        if (getCurrent().gte(RobotMap.RollerConstants.krollerStallCurrent)) {
          setState(roller_state.HOLD_CONE);
        }
    }

  }

  public Angle getPosition() {
    return inputs.rollerMotorPosition;
  }

  public AngularVelocity getRollerVelocity() {
    return inputs.rollerMotorVelocity;
  }

  public Voltage getAppliedVoltage() {
    return inputs.rollerMotorAppliedVoltage;
  }

  public Current getCurrent() {
    return inputs.rollerMotorCurrent;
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

  public void setState(roller_state state) {
    setVoltage(state.getVoltage());
    currentState = state;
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
