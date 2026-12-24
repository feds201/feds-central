package frc.robot.commands;

import org.wpilib.command2.Command;
import org.wpilib.command2.Commands;

import frc.robot.subsystems.RollerSubsystem;
import frc.robot.subsystems.RollerSubsystem.roller_state;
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
        .andThen(roller.setStateCommand(roller_state.PULL_UNTIL_STALL)
        .andThen(Commands.waitUntil(vision::shouldStopIntake)));
    return pullWhileTagClose.repeatedly()
        .until(roller::isStalled)
        .andThen(roller.setStateCommand(roller_state.EDGE_OFF))
        .withName("SeatConeWhenTagClose");
  }
}
