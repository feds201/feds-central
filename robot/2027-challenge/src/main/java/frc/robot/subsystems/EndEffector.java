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
import frc.robot.JamIndicator;
import edu.wpi.first.wpilibj.Timer;


public class EndEffector extends SubsystemBase {
  private final int motorId = 61;
  private final TalonFX motor;
  private EndEffectorState endEffectorState;
  private final Timer timer = new Timer();

  /** Creates a new EndEffector. */
  public EndEffector() {
    endEffectorState = EndEffectorState.DEFAULT;
    motor = new TalonFX(motorId);
    ChallengeSim.attach(motor);

  }

  public enum EndEffectorState {
    CONEIN(Volts.of(2)), CONEOUT(Volts.of(-2)), PULLCONEIN(Volts.of(2)), CUBEIN(
        Volts.of(3)), CUBEOUT(
            Volts.of(-3)), EJECT(Volts.of(-5)), DEFAULT(Volts.of(0)), CROOKEDCONE(Volts.of(2));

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
        setMotorVoltage(2);
        break;
      case CONEOUT:
        setMotorVoltage(-2);
        break;
      case PULLCONEIN:
        setMotorVoltage(2);
        if (timer.hasElapsed(1)) {
          break;
        }

        break;
      case CUBEIN:
        setMotorVoltage(2);
        break;
      case CUBEOUT:
        setMotorVoltage(-2);
        break;
      case EJECT:
        setMotorVoltage(-2);
        break;
      // case CROOKEDCONE:
      // if (JamIndicator) {
      // setStateCommand(EndEffectorState.EJECT);
      // }
      // break;
      case DEFAULT:
        setMotorVoltage(0);
        break;



    }

    // This method will be called once per scheduler run
  }
}
