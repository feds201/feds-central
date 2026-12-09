// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.
package frc.robot;

import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import frc.robot.subsystems.EndEffector;
import frc.robot.subsystems.EndEffector.EndEffectorState;

public class RobotContainer extends ControllerBindings {
  private static RobotContainer instance;

  private final CommandXboxController controller = new CommandXboxController(0);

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
    driver.x().onFalse(endEffector.setEndEffectorStateCommand(EndEffector.EndEffectorState.IDLE));

    driver.y().whileTrue(
        endEffector.setEndEffectorStateCommand(EndEffector.EndEffectorState.OUTTAKECONE));
    driver.y().onFalse(endEffector.setEndEffectorStateCommand(EndEffector.EndEffectorState.IDLE));

    driver.a()
        .onTrue(Commands.sequence(
            endEffector.setEndEffectorStateCommandOnce(EndEffector.EndEffectorState.INTAKECONE),
            Commands.waitSeconds(1),
            (endEffector.setEndEffectorStateCommandOnce(EndEffector.EndEffectorState.IDLE))));

    driver.b()
        .onTrue(Commands.sequence(
            endEffector.setEndEffectorStateCommandOnce(EndEffector.EndEffectorState.OUTTAKECONE),
            Commands.waitSeconds(1),
            (endEffector.setEndEffectorStateCommandOnce(EndEffector.EndEffectorState.IDLE))));

    if (EndEffector.getCurrent().getValueAsDouble() > 10.0) // HOWWWW, want to check current
                                                            // confused how
    {
      driver.rightTrigger()
          .onTrue(Commands.sequence(
              endEffector.setEndEffectorStateCommandOnce(EndEffector.EndEffectorState.OUTTAKECONE),
              Commands.waitSeconds(1),
              (endEffector.setEndEffectorStateCommandOnce(EndEffector.EndEffectorState.IDLE))));
    }

  }


  public RobotContainer() {
    instance = this;
    setupDriveBindings(controller);
  }
}
