package frc.robot;

import org.wpilib.command2.button.CommandXboxController;

import frc.robot.commands.ConeCommands;
import frc.robot.subsystems.RollerSubsystem;
import frc.robot.subsystems.RollerSubsystem.roller_state;
import frc.robot.subsystems.vision.VisionSubsystem;

/**
 * Helper that wires controller buttons to subsystem commands. Dependencies (controllers and
 * subsystems) are obtained from RobotContainer getters so both classes share the same subsystem
 * instances.
 */
public class ControllerBindings {

  private RollerSubsystem rollerSubsystem;
  private VisionSubsystem visionSubsystem;

  public void setupDriveBindings(CommandXboxController driver) {
    var container = RobotContainer.getInstance();
    if (container == null) {
      return; // nothing to bind before RobotContainer constructed
    }

    rollerSubsystem = container.getRollerSubsystem();
    visionSubsystem = container.getVisionSubsystem();

    driver.x().onTrue(rollerSubsystem.setStateCommand(roller_state.INTAKE_NORMAL))
        .onFalse(rollerSubsystem.setStateCommand(roller_state.STOP));
    driver.y().onTrue(rollerSubsystem.setStateCommand(roller_state.INTAKE_REVERSE))
        .onFalse(rollerSubsystem.setStateCommand(roller_state.STOP));


    driver.a().onTrue(rollerSubsystem.setStateCommand(roller_state.PULL_UNTIL_STALL));
    driver.b().onTrue(rollerSubsystem.setStateCommand(roller_state.EJECT));

    // NOTE: [p1] RT release clears JAMMED (before eject end cleared it so it turned off w/ RT held)
    driver.rightTrigger().onTrue(rollerSubsystem.setStateCommand(roller_state.JAM_DETECT_IN))
        .onFalse(rollerSubsystem.setStateCommand(roller_state.EJECT)
            .andThen(() -> rollerSubsystem.setJamFlag(false)));

    driver.rightBumper().onTrue(ConeCommands.seatConeWhenTagClose(rollerSubsystem, visionSubsystem))
        .onFalse(rollerSubsystem.setStateCommand(roller_state.EJECT));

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
