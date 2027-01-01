package frc.robot;

import org.wpilib.command2.Commands;
import org.wpilib.command2.button.CommandXboxController;

import frc.robot.subsystems.swerve.DemoDrive;
/**
 * Helper that wires controller buttons to subsystem commands. Dependencies (controllers and
 * subsystems) are obtained from RobotContainer getters so both classes share the same subsystem
 * instances.
 */
public class ControllerBindings {

  public void setupTestBindings(CommandXboxController test) {
    var container = RobotContainer.getInstance();
    if (container == null) {
      return; // nothing to bind before RobotContainer constructed
    }

    //initialize subsystems

    //initialize default commands

    //initialize controller buttons
  }

  public void setupDriveBindings(CommandXboxController driver, DemoDrive drive) {
    var container = RobotContainer.getInstance();
    if (container == null) {
      return;
    }

    //initialize subsystems

    //initialize default commands
    drive.setDefaultCommand(
        Commands.run(
                () -> {
                  drive.run(-driver.getLeftX(), -driver.getLeftY());
                },
                drive)
            .withName("JoystickDrive"));
    //initialize controller buttons
  }

  public void setupOperatorBindings(CommandXboxController operator) {
    // Grab shared subsystem instances from the active RobotContainer
    var container = RobotContainer.getInstance();
    if (container == null) {
      return; // nothing to bind before RobotContainer constructed
    }

    //initialize subsystems

    //initialize default commands

    //initialize controller buttons
  }

}
