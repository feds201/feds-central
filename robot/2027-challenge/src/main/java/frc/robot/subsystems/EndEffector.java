// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.


package frc.robot.subsystems;

import static edu.wpi.first.units.Units.Volts; // riuhgiur3hgi3ureguirehgiuu
import edu.wpi.first.units.measure.Current;
import edu.wpi.first.units.measure.Voltage;
import edu.wpi.first.units.Units;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.ChallengeSim;
import frc.robot.JamIndicator;
import com.ctre.phoenix6.StatusSignal;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.controls.VoltageOut;
import com.ctre.phoenix6.hardware.TalonFX;
import frc.robot.ChallengeSim;


public class EndEffector extends SubsystemBase {

  private EndEffectorState endEffectorState = EndEffectorState.IDLE;
  private static TalonFX motor;
  double current = motor.getStatorCurrent().getValueAsDouble();


  /** Creates a new EndEffector. */
  public EndEffector() {
    motor = new TalonFX(61);
    ChallengeSim.attach(motor);

  }

  public enum EndEffectorState {
    INTAKECONE(Volts.of(6.0)), INTAKECUBE(Volts.of(3.0)), OUTTAKECONE(Volts.of(-6.0)), OUTTAKECUBE(
        Volts.of(-3.0)), IDLE(Volts.of(0.0));

    private final Voltage volts;

    EndEffectorState(Voltage volts) {
      this.volts = volts;
    }

    public Voltage getStateVolts() {
      return volts;
    }
  }



  public void setEndEffectorState(EndEffectorState state) {
    this.endEffectorState = state;
    motor.setControl(new VoltageOut(state.getStateVolts()));
  }

  public Command setEndEffectorStateCommand(EndEffectorState state) {
    return Commands.run(() -> setEndEffectorState(state));
  }

  public Command setEndEffectorStateCommandOnce(EndEffectorState state) {
    return Commands.runOnce(() -> setEndEffectorState(state));
  }


  @Override
  public void periodic() {
    // while (endEffectorState != EndEffectorState.IDLE) {
    // switch (endEffectorState) {
    // case INTAKECONE:
    // // code block
    // setEndEffectorState(EndEffectorState.INTAKECONE);
    // break;
    // case INTAKECUBE:
    // // code block
    // setEndEffectorState(EndEffectorState.INTAKECUBE);
    // break;
    // case OUTTAKECONE:
    // setEndEffectorState(EndEffectorState.OUTTAKECONE);
    // // code block
    // break;
    // case OUTTAKECUBE:
    // setEndEffectorState(EndEffectorState.OUTTAKECUBE);
    // // code block
    // break;
    // }

    // // This method will be called once per scheduler run
    // }
    if (endEffectorState == EndEffectorState.INTAKECONE) {
      if (motor.getStatorCurrent().getValueAsDouble() > 10.0) {
        JamIndicator.setJammed(true);
        setEndEffectorState(EndEffectorState.OUTTAKECONE);
      } else {
        JamIndicator.setJammed(false);
      }
    }
  }

  public static StatusSignal<Current> getCurrent() {
    return motor.getSupplyCurrent();
  }

}
