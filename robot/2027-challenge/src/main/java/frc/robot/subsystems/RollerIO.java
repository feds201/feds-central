package frc.robot.subsystems;

import static edu.wpi.first.units.Units.Amps;
import static edu.wpi.first.units.Units.Celsius;
import static edu.wpi.first.units.Units.Rotations;
import static edu.wpi.first.units.Units.RotationsPerSecond;
import static edu.wpi.first.units.Units.Volts;
import org.littletonrobotics.junction.AutoLog;
import com.ctre.phoenix6.hardware.TalonFX;
import edu.wpi.first.units.measure.Angle;
import edu.wpi.first.units.measure.AngularVelocity;
import edu.wpi.first.units.measure.Current;
import edu.wpi.first.units.measure.Temperature;
import edu.wpi.first.units.measure.Voltage;

public interface RollerIO {

  @AutoLog
  public static class RollerIOInputs {
    public double rollerMotorTempCelcius = 0;
    public double rollerMotorAppliedVoltageVolts = 0;
    public double rollerMotorCurrentAmps = 0;
    public double rollerMotorPositionRotations = 0;
    public double rollerMotorVelocityRotationsPerSecond = 0;
    public boolean isIntakeJammed = false;
    public boolean jamFlag = false;
  }

  public default void updateInputs(RollerIOInputs inputs) {}

  public default void setVoltage(Voltage volts) {}

  public default void stop() {}

  public default boolean isIntakeJammed() {
    return false;
  }

  public default void setPosition(Angle position) {}

  public default void setJamFlag(boolean jamFlag) {}
}
