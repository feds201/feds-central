// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

import static edu.wpi.first.units.Units.Volts;
import com.ctre.phoenix6.hardware.TalonFX;
import edu.wpi.first.units.measure.Voltage;
import com.ctre.phoenix6.controls.VoltageOut;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.InstantCommand;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.ChallengeSim;


public class EndEffector extends SubsystemBase {
  private final int motorId = 12;
  private final TalonFX motor;
  private EndEffectorState endEffectorState;

  /** Creates a new EndEffector. */
  public EndEffector() {
    endEffectorState = EndEffectorState.DEFAULT;
    motor = new TalonFX(motorId);
    ChallengeSim.attach(motor);

  }

  public enum EndEffectorState {
    CONEIN(Volts.of(2)), CONEOUT(Volts.of(-2)), PULLCONEIN(Volts.of(2)), CUBEIN(
        Volts.of(3)), CUBEOUT(Volts.of(-3)), EJECT(Volts.of(-5)), DEFAULT(Volts.of(0));

    private final Voltage targetPosition;

    EndEffectorState(Voltage targetPosition) {
      this.targetPosition = targetPosition;
    }

  }

  // public void setEndEffectorState(EndEffectorState state) {
  // currentState = state;
  // }

  public Command setStateCommand(EndEffectorState endEffectorState) {
    return new InstantCommand(() -> setEndEffectorState(endEffectorState));

  }

  public void setEndEffectorState(EndEffectorState endEffectorState) {
    this.endEffectorState = endEffectorState;
  }

  public void setMotorVoltage(double volts) {
    motor.setVoltage(volts);
  }

  @Override
  public void periodic() {

    switch (endEffectorState) {
      case CONEIN:
        setMotorVoltage(10);
      case CONEOUT:
        setMotorVoltage(-10);
      case PULLCONEIN:
        setMotorVoltage(10);
      case CUBEIN:
        setMotorVoltage(10);
      case CUBEOUT:
        setMotorVoltage(-10);
      case EJECT:
        setMotorVoltage(-10);
      case DEFAULT:
        setMotorVoltage(0);



    }

    // This method will be called once per scheduler run
  }
}
