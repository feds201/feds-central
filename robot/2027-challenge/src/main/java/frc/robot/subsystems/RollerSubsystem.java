// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

import static edu.wpi.first.units.Units.Rotations;
import static edu.wpi.first.units.Units.Volts;
import java.util.concurrent.atomic.AtomicInteger;
import org.littletonrobotics.junction.Logger;
import org.littletonrobotics.junction.networktables.LoggedNetworkNumber;
import edu.wpi.first.wpilibj.Timer;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.Commands;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.JamIndicator;
import frc.robot.util.ReadingsInWindow;

/**
 * The end effector's rollers. Every behaviour is a command made by one of the public methods below.
 * Each one requires this subsystem and leaves the motor stopped when it ends or is cancelled.
 */
public class RollerSubsystem extends SubsystemBase {

  // NOTE: [p1] consts here (before in RobotMap which can get overwhelming with all constants) + a redeploy for every tweak)
  // NOTE: [p1] consts are now tunable in elastic
  // NOTE: [p2] names are kCamelCase w/ units (before like krollerStallCurrent so hard to read)
  // Tunable at /Tuning/Roller/<name> in NetworkTables; each starts at the value here.
  private static final String kTuningFolder = "/Tuning/Roller/";
  private static final LoggedNetworkNumber kRollerStallCurrentAmps =
      new LoggedNetworkNumber(kTuningFolder + "RollerStallCurrentAmps", 39);
  private static final LoggedNetworkNumber kConeLengthRotations =
      new LoggedNetworkNumber(kTuningFolder + "ConeLengthRotations", 2.75);
  private static final LoggedNetworkNumber kOuttakeSeconds =
      new LoggedNetworkNumber(kTuningFolder + "OuttakeSeconds", 0.75);
  private static final LoggedNetworkNumber kInVolts =
      new LoggedNetworkNumber(kTuningFolder + "InVolts", 6.0);
  private static final LoggedNetworkNumber kOutVolts =
      new LoggedNetworkNumber(kTuningFolder + "OutVolts", -6.0);
  // loops to back out after a stall
  private static final LoggedNetworkNumber kBackOffLoops =
      new LoggedNetworkNumber(kTuningFolder + "BackOffLoops", 1);
  // NOTE: [p1] ignore first 0.2s (before 0.5s so a jam right away could get missed maybe?)
  // ignore the current spike at start
  private static final LoggedNetworkNumber kIgnoreStartSeconds =
      new LoggedNetworkNumber(kTuningFolder + "IgnoreStartSeconds", 0.2);
  // NOTE: [p2] gave back-off speed a name (before .1 was just by itself in code, didn't know what it was)
  // Multiplier on pull in voltage for edging off to not let the cone back out after a stall for MEDIUM distance test
  private static final LoggedNetworkNumber kEdgeOffVoltsFactor =
      new LoggedNetworkNumber(kTuningFolder + "EdgeOffVoltsFactor", 0.1);

  private final RollerIO io;
  private final RollerIOInputsAutoLogged inputs = new RollerIOInputsAutoLogged();
  private final ReadingsInWindow stallReadings = new ReadingsInWindow();
  private final Timer stallDetectionTimer = new Timer();

  public RollerSubsystem(RollerIO io) {
    this.io = io;
  }

  @Override
  public void periodic() {
    io.updateInputs(inputs);
    Logger.processInputs("Roller", inputs);

    Command running = getCurrentCommand();
    Logger.recordOutput("Robot/Roller/Command", running == null ? "None" : running.getName());
    Logger.recordOutput("Robot/Roller/Stalled", isStalled());
    Logger.recordOutput("Robot/Roller/ShortOfConeLength", isShortOfConeLength());
  }

  // ---- Readings ----

  public double getPositionRotations() {
    return inputs.rollerMotorPositionRotations;
  }

  public double getCurrentAmps() {
    return inputs.rollerMotorCurrentAmps;
  }

  // NOTE: [p1] stall = 16 of last 20 (before counted to 16 w/o reset so spread out spikes = stall)
  /**
   * True when enough recent current readings of the running pull (after the ignore time) were at
   * stall current. Every roller command starts with a fresh window, so this never describes an
   * older command.
   */
  public boolean isStalled() {
    return stallReadings.isTriggered();
  }

  /** True when the rollers have turned less than a cone's length since the last pull started. */
  public boolean isShortOfConeLength() {
    return getPositionRotations() < kConeLengthRotations.get();
  }

  // ---- Commands ----
  // NOTE: [p2] removed unused code + imports

  // NOTE: cmds are built from 3 parts: start (once at the beginning), run (every loop), end (once
  // when it stops or gets cancelled). startEnd = start + end, so X sets volts on press and stops on
  // release. runOnce = just start, then the cmd is done right away
  // NOTE: each cmd holds its whole behavior in one spot (before buttons did setState and the
  // switch in periodic did the logic, so one behavior was split across places)
  // NOTE: withName so logs (CommandsAll/, Robot/Roller/Command) show "RunIn" (before every cmd
  // showed up as InstantCommand or SequentialCommandGroup so u couldnt tell them apart)
  /** Runs the rollers in while scheduled (hold X). */
  public Command runIn() {
    return startEnd(() -> begin(kInVolts.get()), this::stopMotor).withName("RunIn");
  }

  /** Runs the rollers out while scheduled (hold Y). */
  public Command runOut() {
    return startEnd(() -> begin(kOutVolts.get()), this::stopMotor).withName("RunOut");
  }

  /** Pulls in until the rollers stall, then stops. Ends as soon as they stall. */
  public Command pullUntilStalled() {
    return startRun(() -> {
      restartStallDetection();
      begin(kInVolts.get());
    }, this::recordStallReading)
        .until(this::isStalled)
        .finallyDo(this::stopMotor)
        .withName("PullUntilStalled");
  }

  /** Turns the rollers out gently for a few loops, to ease off a cone pressed against the end. */
  public Command backOff() {
    AtomicInteger loops = new AtomicInteger(); // this command's own loop count
    return startRun(() -> {
      loops.set(0);
      begin(kOutVolts.get() * kEdgeOffVoltsFactor.get());
    }, loops::incrementAndGet)
        .until(() -> loops.get() > kBackOffLoops.get())
        .finallyDo(this::stopMotor)
        .withName("BackOff");
  }

  /** Pulls the cone in until it is seated at the end of the rollers, then backs off (tap A). */
  public Command seatCone() {
    return pullUntilStalled().andThen(backOff()).withName("SeatCone");
  }

  /** Runs the rollers out for the eject time (tap B). */
  public Command eject() {
    Timer timer = new Timer(); // this command's own timer
    return startEnd(() -> {
      timer.restart();
      begin(kOutVolts.get());
    }, this::stopMotor)
        .until(() -> timer.hasElapsed(kOuttakeSeconds.get()))
        .withName("Eject");
  }

  /**
   * Hold RT. Pulls the cone in until the rollers stall. If they stalled before turning a cone's
   * length, the cone is jammed: show it on the dashboard and eject. Otherwise it is seated: back
   * off.
   */
  public Command seatConeOrRejectJam() {
    return pullUntilStalled()
        .andThen(Commands.either(
            showJammed(true).andThen(eject()),
            backOff(),
            // NOTE: [p1] reusing same stall detection (DRY) (before 1 spike over 39A was considered a jam, could falsely trigger)
            this::isShortOfConeLength))
        .withName("SeatConeOrRejectJam");
  }

  /** Release RT. Clears the jam light and ejects. */
  public Command ejectAndClearJam() {
    return showJammed(false).andThen(eject()).withName("EjectAndClearJam");
  }

  // ---- Simple actions, used only by the commands above ----

  /** Starts a command: forgets the last command's stall readings, then applies the voltage. */
  private void begin(double volts) {
    stallReadings.reset();
    applyVolts(volts);
  }

  private void applyVolts(double volts) {
    io.setVoltage(Volts.of(volts));
  }

  private void stopMotor() {
    applyVolts(0);
  }

  /** Restarts the ignore time and zeroes the roller position, for a new pull. */
  private void restartStallDetection() {
    io.setPosition(Rotations.of(0));
    stallDetectionTimer.restart();
  }

  /** Records one stall reading for the running pull. */
  private void recordStallReading() {
    // the current spikes as the motor starts, so readings only count after the ignore time
    if (stallDetectionTimer.hasElapsed(kIgnoreStartSeconds.get())) {
      stallReadings.add(getCurrentAmps() >= kRollerStallCurrentAmps.get());
    }
  }

  /** Command that turns the dashboard's JAMMED light on or off. Needs no subsystem. */
  private static Command showJammed(boolean jammed) {
    return Commands.runOnce(() -> {
      // NOTE: [p0] JamIndicator shows the jam on elastic (before never called so JAMMED never shown)
      JamIndicator.setJammed(jammed);
      Logger.recordOutput("Robot/Jammed", jammed);
    }).withName(jammed ? "ShowJammed" : "ClearJammed");
  }
}
