// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.
package frc.robot;

import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import frc.robot.subsystems.EndEffector;

public class RobotContainer extends ControllerBindings {
  private static RobotContainer instance;
  private static EndEffector endEffector = new EndEffector();

  private final CommandXboxController controller = new CommandXboxController(0);
  private final CommandXboxController operaterController = new CommandXboxController(1);

  // TODO: impl me - create your subsystems here



  public static RobotContainer getInstance() {
    return instance;
  }

  public CommandXboxController getDriverController() {
    return controller;
  }

  public void setupDriveBindings(CommandXboxController driver) {
    // Implementation for drive bindings
    driver.rightTrigger()
        .whileTrue(endEffector.setEndEffectorState(EndEffector.EndEffectorState.INTAKECONE));

  }

  public CommandXboxController getOperatorController() {
    return operaterController;
  }

  public RobotContainer() {
    instance = this;

    setupDriveBindings(controller);
    setupOperatorBindings(operaterController);
  }
}
