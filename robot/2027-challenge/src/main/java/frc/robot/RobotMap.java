package frc.robot;

import static edu.wpi.first.units.Units.Amps;
import static edu.wpi.first.units.Units.Rotations;
import static edu.wpi.first.units.Units.Volts;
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
    public static final Current krollerStallCurrent = Amps.of(40);
    public static final Voltage krollerholdConeVoltage = Volts.of(4.0);
    public static final Angle kConeLengthRotations = Rotations.of(30);
    public static final double kOuttakeTime = 0.75; // seconds
    public static final Voltage kInVolts = Volts.of(6.0);
    public static final Voltage kOutVolts = Volts.of(-6.0);
  }

  // TODO: impl me - CAN IDs and constants go here
}
