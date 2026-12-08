// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

import static edu.wpi.first.units.Units.Volts;
import com.ctre.phoenix6.hardware.TalonFX;
import edu.wpi.first.units.measure.Voltage;
import edu.wpi.first.wpilibj2.command.SubsystemBase;


public class EndEffector extends SubsystemBase {
  private final int motorId = 12;
  private EndEffectorState currentState;
  private final TalonFX motor;

  /** Creates a new EndEffector. */
  public EndEffector() {
    currentState = EndEffectorState.DEFAULT;
    motor = new TalonFX(motorId);

  }

  public enum EndEffectorState {
    CONEIN(Volts.of(2)), CONEOUT(Volts.of(-2)), CUBEIN(Volts.of(3)), CUBEOUT(Volts.of(-3)), EJECT(
        Volts.of(-5)), DEFAULT(Volts.of(0));

    private final Voltage targetPosition;

    EndEffectorState(Voltage targetPosition) {
      this.targetPosition = targetPosition;
    }

  }

  public void setEndEffectorState(EndEffectorState state) {
    currentState = state;
  }

  @Override
  public void periodic() {

    switch (currentState) {
      case CONEIN:

      case CONEOUT:

      case CUBEIN:

      case CUBEOUT:

      case EJECT:

      case DEFAULT:



    }

    // This method will be called once per scheduler run
  }
}
