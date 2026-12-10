// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.
package frc.robot;

import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import frc.robot.subsystems.RollerIOTalonFX;
import frc.robot.subsystems.RollerSubsystem;

public class RobotContainer extends ControllerBindings {
  private static RobotContainer instance;

  private final CommandXboxController controller = new CommandXboxController(0);
  private final CommandXboxController operaterController = new CommandXboxController(1);

  // TODO: impl me - create your subsystems here
  RollerSubsystem rollerSubsystem;

  public RollerSubsystem getRollerSubsystem() {
    return rollerSubsystem;
  }

  public RobotContainer() {
    instance = this;
    switch (RobotMap.getRobotMode()) {
      case REAL:
        rollerSubsystem = new RollerSubsystem(new RollerIOTalonFX());
        break;
      case SIM:

        // i didnt implement lowkey, so just using talonfx for sim too
        rollerSubsystem = new RollerSubsystem(new RollerIOTalonFX());
        break;
      case REPLAY:
        // i didnt implement lowkey, same as sim
        rollerSubsystem = new RollerSubsystem(new RollerIOTalonFX());
        break;
      default:
        break;
    }
    setupDriveBindings(controller);
    setupOperatorBindings(operaterController);
  }

  public static RobotContainer getInstance() {
    return instance;
  }

  public CommandXboxController getDriverController() {
    return controller;
  }

  public CommandXboxController getOperatorController() {
    return operaterController;
  }


}
