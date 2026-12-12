package frc.robot;

import edu.wpi.first.wpilibj.XboxController;
import edu.wpi.first.wpilibj.shuffleboard.Shuffleboard;
import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import frc.robot.subsystems.EndEffector;
import frc.robot.subsystems.EndEffector.EndEffectorState;
// import lombok.experimental.var;
import edu.wpi.first.wpilibj2.command.InstantCommand;
import edu.wpi.first.wpilibj2.command.WaitCommand;
import edu.wpi.first.wpilibj2.command.Command;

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

    EndEffector endEffector = new EndEffector();
    CommandXboxController controller = new CommandXboxController(0);


    // TODO: impl me - bind your buttons to commands here.
    // This is the controller plugged into the shop laptop (port 0). Use this one for the challenge.

    controller.x().whileTrue(endEffector.setStateCommand(EndEffectorState.INTAKING_CONE));
    controller.x().onFalse(endEffector.setStateCommand(EndEffectorState.IDLE));

    controller.y().whileTrue(endEffector.setStateCommand(EndEffectorState.OUTTAKING_CONE));
    controller.y().onFalse(endEffector.setStateCommand(EndEffectorState.IDLE));

    controller.a().onTrue(endEffector.setStateCommand(EndEffectorState.AUTO_INTAKE));
    controller.rightBumper().onTrue(endEffector.setStateCommand(EndEffectorState.IDLE));
    controller.b().onTrue(endEffector.setStateCommand(EndEffectorState.OUTTAKING_CONE));
    // controller.a().onFalse(endEffector.setStateCommand(EndEffectorState.IDLE));

    // controller.b().onTrue(endEffector.setStateCommand(EndEffectorState.OUTTAKING_CONE));

    controller.rightTrigger()
        .whileTrue(endEffector.setStateCommand(EndEffectorState.HARD_LEVEL_INTAKE));

    controller.rightTrigger().onFalse(endEffector.setStateCommand(EndEffectorState.OUTTAKING_CONE));



  }

  public void setupOperatorBindings(CommandXboxController operator) {
    var container = RobotContainer.getInstance();
    if (container == null) {
      return; // nothing to bind before RobotContainer constructed
    }

    // Not used in this challenge: there is no second controller at the fixture.
  }
}
