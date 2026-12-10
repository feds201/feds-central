// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

import static edu.wpi.first.units.Units.Volts;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.hardware.core.CoreTalonFX;
import edu.wpi.first.units.measure.Voltage;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.controls.VoltageOut;
import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj.motorcontrol.MotorController;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.InstantCommand;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.ChallengeSim;
import frc.robot.JamIndicator;


public class EndEffector extends SubsystemBase {

  EndEffectorState endEffectorState = EndEffectorState.IDLE;
  private TalonFX motor;
  private final double jamCurrentValue = 39.0;
  private boolean cone_In = false;

  Timer timer = new Timer();



  public enum EndEffectorState {

    INTAKING_CONE(Volts.of(6)), OUTTAKING_CONE(Volts.of(-6)), INTAKING_CUBE(
        Volts.of(-8)), OUTTAKING_CUBE(Volts.of(8)), IDLE(Volts.of(0)), AUTO_INTAKE(Volts.of(6));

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


    var talonFXConfigurator = motor.getConfigurator();
    var configs = new TalonFXConfiguration();

    // enable stator current limit
    configs.CurrentLimits.StatorCurrentLimit = 40;
    configs.CurrentLimits.StatorCurrentLimitEnable = true;
    // set up other configs here

    talonFXConfigurator.apply(configs);
  }

  @Override
  public void periodic() {
    SmartDashboard.putString(getSubsystem(), "Not Holding");
    JamIndicator.setJammed(false);
    if (motor.getMotorVoltage().getValueAsDouble() <= 0.9) {
      cone_In = true;
    } else {
      SmartDashboard.putString(getSubsystem(), "Not Holding");
    }

    switch (endEffectorState) {
      case INTAKING_CONE:
        setMotorVoltage(endEffectorState.getStateVolts());
        timer.start();

        if (motor.getStatorCurrent().getValueAsDouble() >= jamCurrentValue) {
          JamIndicator.setJammed(true);

          setEndEffectorState(EndEffectorState.OUTTAKING_CONE);
          timer.stop();
          timer.reset();
        }
        break;

      case OUTTAKING_CONE:
        setMotorVoltage(endEffectorState.getStateVolts());
        break;

      case INTAKING_CUBE:
        setMotorVoltage(endEffectorState.getStateVolts());


        if (motor.getStatorCurrent().getValueAsDouble() >= jamCurrentValue) {
          JamIndicator.setJammed(true);
          setEndEffectorState(EndEffectorState.OUTTAKING_CUBE);

          timer.stop();
          timer.reset();
        }
        break;

      case OUTTAKING_CUBE:
        setMotorVoltage(endEffectorState.getStateVolts());
        break;

      case IDLE:
        stopMotor();
        break;

      case AUTO_INTAKE:
        setMotorVoltage(endEffectorState.getStateVolts());
        if (cone_In == true) {
          SmartDashboard.putString(getSubsystem(), "Holding");
        } else {
          SmartDashboard.putString(getSubsystem(), "Not Holding");
        }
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
