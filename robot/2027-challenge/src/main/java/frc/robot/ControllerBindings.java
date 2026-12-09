package frc.robot;

import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import frc.robot.subsystems.EndEffector;
import frc.robot.subsystems.EndEffector.EndEffectorState;

/**
 * Helper that wires controller buttons to subsystem commands. Dependencies (controllers and
 * subsystems) are obtained from RobotContainer getters so both classes share the same subsystem
 * instances.
 */
public class ControllerBindings {

  public void setupDriveBindings(CommandXboxController driver) {
    var container = RobotContainer.getInstance();
    if (container == null) {
      return; // nothing to bind before RobotContainer constructed
    }

    // TODO: impl me - bind your buttons to commands here.
    // This is the controller plugged into the shop laptop (port 0). Use this one for the challenge.
  }

  public void setupOperatorBindings(CommandXboxController operator) {
    var container = RobotContainer.getInstance();
    if (container == null) {
      return; // nothing to bind before RobotContainer constructed
    }

    CommandXboxController driver;
    //driver.x().onTrue(setStateCommand(EndEffectorState.CONEIN));

    // Not used in this challenge: there is no second controller at the fixture.
  }



}
