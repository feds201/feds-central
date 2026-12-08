// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

import static edu.wpi.first.units.Units.Volts;
import com.ctre.phoenix6.hardware.TalonFX;
import edu.wpi.first.wpilibj2.command.SubsystemBase;

public class EndAffector extends SubsystemBase {
  private final int motorId;
  private final TalonFX rollerMotor;
  private final String currentState;

  /** Creates a new EndAffector. */
  public EndAffector() {
    rollerMotor = new TalonFX(motorId);


    public enum rollerStates() {
      CONEOUT,
      CONEIN,
      CUBEIN,
      CUBEOUT;



    }

  }

  public void setRollerState(String state) {
    currentState = state;
  }

  @Override
  public void periodic() {

    switch (currentState) {
      case "CONEOUT":

      case "CONEIN":

      case "CUBEOUT":

      case "CUBEIN":



    }

    // This method will be called once per scheduler run
  }
}
