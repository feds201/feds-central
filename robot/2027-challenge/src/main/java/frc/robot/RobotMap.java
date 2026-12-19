package frc.robot;

import java.util.function.Supplier;
import org.littletonrobotics.junction.networktables.LoggedNetworkNumber;
import com.ctre.phoenix6.StatusCode;
import edu.wpi.first.networktables.NetworkTable;
import edu.wpi.first.networktables.NetworkTableInstance;

/**
 * The RobotMap is a mapping from the ports sensors and actuators are wired into to a variable name.
 * This provides flexibility changing wiring.
 */
public final class RobotMap {

  public enum robotState {
    SIM, REAL, REPLAY;
  }

  public static robotState getRobotMode() {
    // return robotState.REPLAY;
    return Robot.isReal() ? robotState.REAL : robotState.SIM;
  }

  public static class VisionConstants {
    // Tunable at /Tuning/Vision/<name> in NetworkTables; each starts at the value here.
    private static final String kTuningFolder = "/Tuning/Vision/";
    // start intaking closer than this
    public static final LoggedNetworkNumber kTagDistanceThreshold =
        new LoggedNetworkNumber(kTuningFolder + "StartDistanceMeters", 0.65);
    // stop this far past the start
    public static final LoggedNetworkNumber kTagStopHysteresisMeters =
        new LoggedNetworkNumber(kTuningFolder + "StopHysteresisMeters", 0.10);
    // stop if the tag is not seen for this long
    public static final LoggedNetworkNumber kTagLostSeconds =
        new LoggedNetworkNumber(kTuningFolder + "TagLostSeconds", 2.0);

    public static double getAprilTagDistance() {
      NetworkTable limelight =
          NetworkTableInstance.getDefault().getTable(ChallengeConstants.LIMELIGHT_NAME);

      // NOTE: [p0] only tag 23 counts (before any tag would start it)
      // Only the cone's tag counts
      boolean hasTarget = limelight.getEntry("tv").getDouble(0) == 1;
      int tagId = (int) limelight.getEntry("tid").getDouble(-1);
      if (!hasTarget || tagId != ChallengeConstants.CONE_TAG_ID) {
        return -1.0;
      }

      double[] targetPose =
          limelight.getEntry("targetpose_cameraspace").getDoubleArray(new double[3]);

      // Make sure a valid target pose exists
      if (targetPose.length < 3) {
        return -1.0;
      }

      double x = targetPose[0];
      double y = targetPose[1];
      double z = targetPose[2];

      return Math.sqrt(x * x + y * y + z * z);
    }

    public static boolean isAprilTagInRange() {
      double distance = getAprilTagDistance();
      return distance > 0 && distance <= kTagDistanceThreshold.get();
    }

  }

  public static class PhoenixUtil {
    public static void tryUntilOk(int maxAttempts, Supplier<StatusCode> command) {
      for (int i = 0; i < maxAttempts; i++) {
        var error = command.get();
        if (error.isOK())
          break;
      }
    }
  }
}
