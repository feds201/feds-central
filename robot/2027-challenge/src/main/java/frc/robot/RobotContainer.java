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
        rollerSubsystem = new RollerSubsystem(new RollerIOTalonFX());
        break;
      case REPLAY:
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
