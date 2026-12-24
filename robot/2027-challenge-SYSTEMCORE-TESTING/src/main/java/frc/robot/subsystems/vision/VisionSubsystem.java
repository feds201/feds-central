package frc.robot.subsystems.vision;

import org.littletonrobotics.junction.Logger;
import org.wpilib.tunable.TunableDouble;

import frc.robot.ChallengeConstants;

/** Watches for the AprilTag on the cone and answers whether the rollers should start or stop. */
public class VisionSubsystem extends org.wpilib.command2.SubsystemBase {

  private static final int kConeTagId = ChallengeConstants.CONE_TAG_ID;
  private static final double kNoTagDistanceMeters = -1.0; // distance reported with no tag seen
  // Tunable at /Tuning/Vision/<name> in NetworkTables; each starts at the value here.
  private static final String kTuningFolder = "/Tuning/Vision/";
  // start intaking closer than this
  private static final TunableDouble kStartDistanceMeters = TunableDouble.create(0.65);
  // stop this far past the start
  private static final TunableDouble kStopHysteresisMeters = TunableDouble.create(0.10);
  // stop if the tag is not seen for this long
  private static final TunableDouble kTagLostSeconds = TunableDouble.create(2.0);

  private final VisionIO io;
  private final VisionIOInputsAutoLogged inputs = new VisionIOInputsAutoLogged();
  private final org.wpilib.system.Timer timeSinceTagSeen = new org.wpilib.system.Timer();

  public VisionSubsystem(VisionIO io) {
    this.io = io;
  }

  @Override
  public void periodic() {
    io.updateInputs(inputs);
    Logger.processInputs("Vision", inputs);

    if (isTagSeen()) {
      timeSinceTagSeen.restart();
    }

    Logger.recordOutput("Robot/Vision/TagSeen", isTagSeen());
    Logger.recordOutput("Robot/Vision/SecondsSinceTagSeen", timeSinceTagSeen.get());
    Logger.recordOutput("Robot/Vision/TagInStartRange", isTagInStartRange());
    Logger.recordOutput("Robot/Vision/ShouldStopIntake", shouldStopIntake());
  }

  // NOTE: [p0] only tag 23 counts (before any tag would start it)
  /** True when the Limelight sees the cone's tag and knows where it is. */
  public boolean isTagSeen() {
    return inputs.hasTarget && inputs.tagId == kConeTagId
        && inputs.targetDistanceMeters >= 0;
  }

  /** True when the cone's tag is close enough to start intaking. */
  public boolean isTagInStartRange() {
    return isTagSeen() && inputs.targetDistanceMeters <= kStartDistanceMeters.get();
  }

  // NOTE: [p0] stop if tag too far or gone 2s (before RB never stopped once it started)
  /** True when the cone has moved too far away, or its tag has not been seen for a while. */
  public boolean shouldStopIntake() {
    double stopDistanceMeters = kStartDistanceMeters.get() + kStopHysteresisMeters.get();
    boolean tooFar = isTagSeen() && inputs.targetDistanceMeters > stopDistanceMeters;
    return tooFar || timeSinceTagSeen.hasElapsed(kTagLostSeconds.get());
  }
}
