package frc.robot;

import static edu.wpi.first.units.Units.Amps;
import static edu.wpi.first.units.Units.Rotations;
import static edu.wpi.first.units.Units.Volts;
import java.util.function.Supplier;
import com.ctre.phoenix6.StatusCode;
import edu.wpi.first.networktables.NetworkTable;
import edu.wpi.first.networktables.NetworkTableInstance;
import edu.wpi.first.units.measure.Angle;
import edu.wpi.first.units.measure.Current;
import edu.wpi.first.units.measure.Voltage;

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

  public static class RollerConstants {
    public static final int kRollerMotorId = 61;
    public static final Current krollerStallCurrent = Amps.of(39);
    public static final Angle kConeLengthRotations = Rotations.of(2.75);
    public static final double kOuttakeTime = 0.75; // seconds
    public static final Voltage kInVolts = Volts.of(6.0);
    public static final Voltage kOutVolts = Volts.of(-6.0);
    public static final Voltage krollerholdConeVoltage = kInVolts.times(.6);
    public static final double kcurrentCountForStall = 15; // number of cycles to detect stall
    public static final double kcurrentCountForBackOut = 1; // number of cycles to back out after
                                                            // stall
  }

  public static class VisionConstants {
    public static final double TagDistanceThreshold = 0.65; // meters

    public static double getAprilTagDistance() {
      NetworkTable limelight =
          NetworkTableInstance.getDefault().getTable(ChallengeConstants.LIMELIGHT_NAME);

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
      return distance > 0 && distance <= TagDistanceThreshold;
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
