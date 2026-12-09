// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.


package frc.robot.subsystems;

import static edu.wpi.first.units.Units.Volts; // riuhgiur3hgi3ureguirehgiuu
import edu.wpi.first.units.measure.Voltage;
import edu.wpi.first.units.Units;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.ChallengeSim;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.hardware.TalonFX;

public class EndEffector extends SubsystemBase {

  EndEffectorState endEffectorState;

  /** Creates a new EndEffector. */
  public EndEffector() {
    TalonFX motor = new TalonFX(1);
    ChallengeSim.attach(motor);

  }

  public enum EndEffectorState {
    INTAKECONE(Volts.of(6.0)), INTAKECUBE(Volts.of(3.0)), OUTTAKECONE(Volts.of(7.0)), OUTTAKECUBE(
        Volts.of(4.0)), IDLE(Volts.of(0.0));

    public Voltage volts;

    EndEffectorState(Voltage volts) {
      this.volts = volts;
    }

    public Voltage getStateVolts() {
      return volts;
    }
  }



  public void setEndEffectorState(EndEffectorState state) {
    this.endEffectorState = state;
  }

  public Command setEndEffectorStateCommand(EndEffectorState state) {
    return Commands.run(() -> setEndEffectorState(state));
  }


  @Override
  public void periodic() {

    endEffectorState = EndEffectorState.IDLE;
    while (endEffectorState != EndEffectorState.IDLE) {
      switch (endEffectorState) {
        case INTAKECONE:
          // code block
          setEndEffectorState(EndEffectorState.INTAKECONE);
          break;
        case INTAKECUBE:
          // code block
          setEndEffectorState(EndEffectorState.INTAKECUBE);
          break;
        case OUTTAKECONE:
          setEndEffectorState(EndEffectorState.OUTTAKECONE);
          // code block
          break;
        case OUTTAKECUBE:
          setEndEffectorState(EndEffectorState.OUTTAKECUBE);
          // code block
          break;
      }

      // This method will be called once per scheduler run
    }
  }


  public boolean hasGamePiece(boolean hasGamePiece) {
    return hasGamePiece;
  }
}
