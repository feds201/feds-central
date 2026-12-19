package frc.robot.commands;

import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import frc.robot.subsystems.RollerSubsystem;
import frc.robot.subsystems.vision.VisionSubsystem;

/**
 * Commands that use more than one subsystem: the roller with vision. Commands for the roller alone
 * are on RollerSubsystem.
 */
public final class ConeCommands {

  private ConeCommands() {}

  /**
   * Hold RB. Rollers off until the cone's tag is close, then pull until the rollers stall and back
   * off. If vision says to stop first (cone moved away, or tag lost), the rollers stop and it waits
   * for the tag again. Once the cone is seated it does not pull again.
   */
  public static Command seatConeWhenTagClose(RollerSubsystem roller, VisionSubsystem vision) {
    Command pullWhileTagClose = Commands.waitUntil(vision::isTagInStartRange)
        .andThen(roller.pullUntilStalled().until(vision::shouldStopIntake));
    return pullWhileTagClose.repeatedly()
        .until(roller::isStalled)
        .andThen(roller.backOff())
        .withName("SeatConeWhenTagClose");
  }
}
