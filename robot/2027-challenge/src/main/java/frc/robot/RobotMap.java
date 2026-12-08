package frc.robot;

import static edu.wpi.first.units.Units.Amps;
import edu.wpi.first.units.measure.Current;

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
    public static final int kRollerMotorId = 20;
    public static final Current rollerStallCurrent = Amps.of(10);
  }

  // TODO: impl me - CAN IDs and constants go here
}
