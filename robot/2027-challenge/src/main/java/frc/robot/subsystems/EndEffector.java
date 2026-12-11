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
import edu.wpi.first.wpilibj.smartdashboard.Mechanism2d;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj.util.Color8Bit;


public class EndEffector extends SubsystemBase {
  private final int motorId = 61;
  private final TalonFX motor;
  private EndEffectorState endEffectorState;
  private final Timer timer = new Timer();
  private final double motorRotations = 0; // will need to change later
  private int currentLoopCount = 0;


  /** Creates a new EndEffector. */
  public EndEffector() {
    endEffectorState = EndEffectorState.DEFAULT;
    motor = new TalonFX(motorId);
    ChallengeSim.attach(motor);

  }

  private static final Color8Bit HOLDING_COLOR = new Color8Bit(230, 30, 30); // red
  private static final Color8Bit NOT_HOLDING_COLOR = new Color8Bit(30, 30, 30); // dark gray

  private static final Mechanism2d light2 = new Mechanism2d(1, 1);

  static {
    SmartDashboard.putData("HoldingLight", light2);
  }

  public static void setNotHolding(boolean holding) {
    SmartDashboard.putBoolean("Holding", holding);
    light2.setBackgroundColor(holding ? HOLDING_COLOR : NOT_HOLDING_COLOR);
  }

  public enum EndEffectorState {
    CONEIN(Volts.of(2)), PULLCONEIN(Volts.of(2)), EJECT(Volts.of(-5)), DEFAULT(
        Volts.of(0)), CROOKEDCONE(Volts.of(2));

    private final Voltage targetPosition;

    EndEffectorState(Voltage targetPosition) {
      this.targetPosition = targetPosition;
    }

  }


  public Command setStateCommand(EndEffectorState endEffectorState) {
    return new InstantCommand(() -> setEndEffectorState(endEffectorState));

  }

  public void setEndEffectorState(EndEffectorState endEffectorState) {
    currentLoopCount = 0;
    this.endEffectorState = endEffectorState;
  }

  public void setMotorVoltage(double volts) {
    motor.setVoltage(volts);
  }

  @Override
  public void periodic() {

    switch (endEffectorState) {
      case CONEIN:

        JamIndicator.setJammed(false);
        setMotorVoltage(-2);
        break;
      case PULLCONEIN:

        JamIndicator.setJammed(false);

        if (currentLoopCount >= 15) {
          setMotorVoltage(0);
          SmartDashboard.putString("isHolding", "holding");
          break;
        }


        setMotorVoltage(-2);

        if (motor.getStatorCurrent().getValueAsDouble() >= 39) {
          currentLoopCount++;
        }

        break;
      case EJECT:

        JamIndicator.setJammed(false);
        setMotorVoltage(2);
        SmartDashboard.putString("isHolding", "ejected");
        break;
      case CROOKEDCONE:
        setMotorVoltage(-2);
        if ((motor.getPosition().getValueAsDouble() >= 2)) {
          JamIndicator.setJammed(true);
          setMotorVoltage(2);
        }

        else {
          JamIndicator.setJammed(false);
          setMotorVoltage(0);
        }
        break;
      case DEFAULT:
        JamIndicator.setJammed(false);
        setMotorVoltage(0);
        break;



    }
    // This method will be called once per scheduler run
  }
}
