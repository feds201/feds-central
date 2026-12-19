package frc.robot;

import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import frc.robot.commands.ConeCommands;
import frc.robot.subsystems.RollerSubsystem;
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

    driver.x().whileTrue(rollerSubsystem.runIn());
    driver.y().whileTrue(rollerSubsystem.runOut());

    driver.a().onTrue(rollerSubsystem.seatCone());
    driver.b().onTrue(rollerSubsystem.eject());

    // NOTE: [p1] RT release clears JAMMED (before eject end cleared it so it turned off w/ RT held)
    driver.rightTrigger().whileTrue(rollerSubsystem.seatConeOrRejectJam())
        .onFalse(rollerSubsystem.ejectAndClearJam());

    driver.rightBumper().whileTrue(
        ConeCommands.seatConeWhenTagClose(rollerSubsystem, visionSubsystem))
        .onFalse(rollerSubsystem.eject());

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
