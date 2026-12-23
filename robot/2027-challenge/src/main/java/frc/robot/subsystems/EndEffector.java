// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.


package frc.robot.subsystems;

import static edu.wpi.first.units.Units.Volts; // riuhgiur3hgi3ureguirehgiuu
import edu.wpi.first.units.measure.Voltage;
import edu.wpi.first.wpilibj.smartdashboard.Mechanism2d;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.ChallengeSim;
import frc.robot.JamIndicator;
import com.ctre.phoenix6.controls.VoltageOut;
import com.ctre.phoenix6.hardware.TalonFX;
import edu.wpi.first.wpilibj.Timer;
import org.littletonrobotics.junction.Logger;


public class EndEffector extends SubsystemBase {

  private EndEffectorState endEffectorState = EndEffectorState.IDLE;
  private final TalonFX motor;
  private final double motorVoltageWithCone = 1.0; // Voltage threshold to detect if a cone is
                                                   // present
  // double current = motor.getStatorCurrent().getValueAsDouble();
  private double startingPosition = 0.0;
  public static boolean jamDetected = false;
  private static final Mechanism2d light = new Mechanism2d(1, 1);
  private final Timer jamTimer = new Timer();



  /** Creates a new EndEffector. */
  public EndEffector() {
    motor = new TalonFX(61);
    ChallengeSim.attach(motor);

  }

  public enum EndEffectorState {
    INTAKECONE(Volts.of(-3.0)), OUTTAKECONE(Volts.of(6.0)), IDLE(Volts.of(0.0)), INTAKECONEAUTO(
        Volts.of(-3)), CROOKEDCONE(Volts.of(-3)), VISIONINTAKE(Volts.of(3.0));

    private final Voltage volts;

    EndEffectorState(Voltage volts) {
      this.volts = volts;
    }

    public Voltage getStateVolts() {
      return volts;
    }
  }

  public void startCrookedConeIntake() {
    JamIndicator.setJammed(false);
    jamTimer.restart();;
    startingPosition = motor.getPosition().getValueAsDouble();
    jamDetected = false;
    motor.setPosition(0);
    setEndEffectorState(EndEffectorState.CROOKEDCONE);
  }



  public void setEndEffectorState(EndEffectorState state) {
    motor.setPosition(0);
    this.endEffectorState = state;
    motor.setControl(new VoltageOut(state.getStateVolts()));

    System.out.println("End Effector State: " + state);
    System.out.println("Requested Voltage: " + state.getStateVolts());
  }

  public Command setEndEffectorStateCommand(EndEffectorState state) {
    return Commands.run(() -> setEndEffectorState(state), this);
  }

  public Command setEndEffectorStateCommandOnce(EndEffectorState state) {
    return Commands.runOnce(() -> setEndEffectorState(state), this);
  }

  public Command startCrookedConeIntakeCommand() {
    return Commands.runOnce(() -> startCrookedConeIntake(), this);
  }



  @Override
  public void periodic() {

    switch (endEffectorState) {
      case INTAKECONEAUTO:

        // if (motor.getMotorVoltage().getValueAsDouble() <= motorVoltageWithCone) {
        // double motorVoltageNew = 3.0 - motor.getMotorVoltage().getValueAsDouble();
        // motor.setVoltage(motorVoltageNew);

        if (motor.getStatorCurrent().getValueAsDouble() >= 39.0) {

          setEndEffectorState(EndEffectorState.IDLE);
        }

        SmartDashboard.putNumber("Motor Voltage", motor.getMotorVoltage().getValueAsDouble());
        // }

        break;

      case CROOKEDCONE:
        double currentPosition = motor.getPosition().getValueAsDouble();
        double rotationsSinceStart = Math.abs(currentPosition - startingPosition);

        // my attempts to log...
        Logger.recordOutput("EndEffector/StatorCurrent",
            motor.getStatorCurrent().getValueAsDouble());
        Logger.recordOutput("EndEffector/RotationsSinceStart", rotationsSinceStart);
        SmartDashboard.putNumber("Stator Current", motor.getStatorCurrent().getValueAsDouble());
        SmartDashboard.putNumber("Rotations Since Start", rotationsSinceStart);

        // rotationsSinceStart <= 8.0 ||

        if (jamTimer.hasElapsed(0.5)) {
          if (motor.getStatorCurrent().getValueAsDouble() >= 39.0 && rotationsSinceStart <= 4.0) {
            JamIndicator.setJammed(true);
            jamDetected = true;
            setEndEffectorState(EndEffectorState.OUTTAKECONE);

            SmartDashboard.putNumber("Motor Position", motor.getPosition().getValueAsDouble());
            SmartDashboard.putNumber("Starting Position", startingPosition);
            SmartDashboard.putNumber("Rotations Since Start", rotationsSinceStart);
            System.out.println("Rotations" + motor.getPosition().getValueAsDouble());

          } else if (motor.getStatorCurrent().getValueAsDouble() > 39.0) {
            jamDetected = false;
            JamIndicator.setJammed(false);
            setEndEffectorState(EndEffectorState.IDLE);
          } else {
            setEndEffectorState(EndEffectorState.INTAKECONEAUTO);
          }
        }

        break;

      case VISIONINTAKE:


        break;

      case IDLE:

        break;

      case OUTTAKECONE:

        break;

      case INTAKECONE:

        break;

    }
  }

}
