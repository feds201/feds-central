package frc.robot;

import java.util.function.Supplier;
import com.ctre.phoenix6.StatusCode;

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
