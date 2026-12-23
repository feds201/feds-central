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

    EndEffector endEffector = container.getEndEffector();

    driver.x().whileTrue(endEffector.setStateCommand(EndEffectorState.CONEIN));
    driver.x().onFalse(endEffector.setStateCommand(EndEffectorState.DEFAULT));
    driver.y().whileTrue(endEffector.setStateCommand(EndEffectorState.EJECT));
    driver.y().onFalse(endEffector.setStateCommand(EndEffectorState.DEFAULT));
    driver.a().onTrue(endEffector.setStateCommand(EndEffectorState.PULLCONEIN));
    driver.a().onFalse(endEffector.setStateCommand(EndEffectorState.DEFAULT));
    driver.b().onTrue(endEffector.setStateCommand(EndEffectorState.EJECT));
    driver.b().onFalse(endEffector.setStateCommand(EndEffectorState.DEFAULT));
    driver.rightTrigger().whileTrue(endEffector.setStateCommand(EndEffectorState.CROOKEDCONE));
    driver.rightTrigger().whileFalse(endEffector.setStateCommand(EndEffectorState.EJECT));
    driver.rightBumper().onTrue(endEffector.setStateCommand(EndEffectorState.DEFAULT));

    // TODO: impl me - bind your buttons to commands here.
    // This is the controller plugged into the shop laptop (port 0). Use this one for the challenge.
  }

  public void setupOperatorBindings(CommandXboxController operator) {
    var container = RobotContainer.getInstance();
    if (container == null) {
      return; // nothing to bind before RobotContainer constructed
    }


    // Not used in this challenge: there is no second controller at the fixture.
  }



}
