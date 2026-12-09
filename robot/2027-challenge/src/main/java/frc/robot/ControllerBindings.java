package frc.robot;

import edu.wpi.first.wpilibj.XboxController;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import frc.robot.subsystems.EndEffector;
import frc.robot.subsystems.EndEffector.EndEffectorState;

/**
 * Helper that wires controller buttons to subsystem commands. Dependencies (controllers and
 * subsystems) are obtained from RobotContainer getters so both classes share the same subsystem
 * instances.
 */
public class ControllerBindings {

  EndEffector endEffector = new EndEffector();
  XboxController controller = new XboxController(0); // change

  public void setupDriveBindings(CommandXboxController driver) {
    var container = RobotContainer.getInstance();
    if (container == null) {
      return; // nothing to bind before RobotContainer constructed
    }

    // TODO: impl me - bind your buttons to commands here.
    // This is the controller plugged into the shop laptop (port 0). Use this one for the challenge.

    if (controller.getXButton() == true) {
      endEffector.setEndEffectorState(EndEffectorState.INTAKING_CONE);
    }


    if (controller.getYButton() == true) {
      endEffector.setEndEffectorState(EndEffectorState.OUTTAKING_CONE);
    }



  }

  public void setupOperatorBindings(CommandXboxController operator) {
    var container = RobotContainer.getInstance();
    if (container == null) {
      return; // nothing to bind before RobotContainer constructed
    }

    // Not used in this challenge: there is no second controller at the fixture.
  }
}
