// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

import static edu.wpi.first.units.Units.Volts;
import com.ctre.phoenix6.hardware.TalonFX;
import edu.wpi.first.units.measure.Voltage;
import com.ctre.phoenix6.controls.VoltageOut;
import edu.wpi.first.wpilibj.motorcontrol.MotorController;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.InstantCommand;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.ChallengeSim;


public class EndEffector extends SubsystemBase {
  EndEffectorState endEffectorState = EndEffectorState.IDLE;
  private TalonFX motor;



  public enum EndEffectorState {

    INTAKING_CONE(Volts.of(6)), OUTTAKING_CONE(Volts.of(-6)), INTAKING_CUBE(
        Volts.of(-8)), OUTTAKING_CUBE(Volts.of(8)), IDLE(Volts.of(0));

    public Voltage volts;

    EndEffectorState(Voltage volts) {
      this.volts = volts;
    }

    public Voltage getStateVolts() {
      return volts;
    }
  }


  /** Creates a new EndEffector. */

  public EndEffector() {
    motor = new TalonFX(61); // change deviceID
    ChallengeSim.attach(motor);
  }

  @Override
  public void periodic() {

    switch (endEffectorState) {
      case INTAKING_CONE:
        setMotorVoltage(endEffectorState.getStateVolts());
        break;

      case OUTTAKING_CONE:
        setMotorVoltage(endEffectorState.getStateVolts());
        break;

      case INTAKING_CUBE:
        setMotorVoltage(endEffectorState.getStateVolts());
        break;

      case OUTTAKING_CUBE:
        setMotorVoltage(endEffectorState.getStateVolts());
        break;

      case IDLE:
        stopMotor();
        break;
    }
  }

  public void setMotorVoltage(Voltage volt) {
    motor.setControl(new VoltageOut(volt));
  }

  public void stopMotor() {
    motor.setVoltage(0.0);
  }



  public Command setStateCommand(EndEffectorState endEffectorState) {
    return new InstantCommand(() -> setEndEffectorState(endEffectorState));
  }

  public void setEndEffectorState(EndEffectorState endEffectorState) {
    this.endEffectorState = endEffectorState;
  }



}
