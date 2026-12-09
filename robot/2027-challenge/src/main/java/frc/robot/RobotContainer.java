// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.
package frc.robot;

import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import frc.robot.subsystems.EndEffector;

public class RobotContainer extends ControllerBindings {
  private static RobotContainer instance;

  private final CommandXboxController controller = new CommandXboxController(0);
  private final CommandXboxController operaterController = new CommandXboxController(1);

  // TODO: impl me - create your subsystems here

  private static EndEffector endEffector = new EndEffector();



  public static RobotContainer getInstance() {
    return instance;
  }

  public CommandXboxController getDriverController() {
    return controller;
  }

  public void setupDriveBindings(CommandXboxController driver) {
    // Implementation for drive bindings
    driver.x()
        .whileTrue(endEffector.setEndEffectorStateCommand(EndEffector.EndEffectorState.INTAKECONE));

    driver.y().whileTrue(
        endEffector.setEndEffectorStateCommand(EndEffector.EndEffectorState.OUTTAKECONE));

    driver.a()
        .whileTrue(endEffector.setEndEffectorStateCommand(EndEffector.EndEffectorState.INTAKECUBE));

    driver.b().whileTrue(
        endEffector.setEndEffectorStateCommand(EndEffector.EndEffectorState.OUTTAKECUBE));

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
