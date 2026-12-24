package frc.robot.subsystems;

import org.littletonrobotics.junction.AutoLog;
import edu.wpi.first.units.measure.Angle;
import edu.wpi.first.units.measure.Voltage;

public interface RollerIO {

  @AutoLog
  public static class RollerIOInputs {
    public double rollerMotorTempCelsius = 0;
    public double rollerMotorAppliedVoltageVolts = 0;
    public double rollerMotorCurrentAmps = 0;
    public double rollerMotorPositionRotations = 0;
    public double rollerMotorVelocityRotationsPerSecond = 0;
  }

  public default void updateInputs(RollerIOInputs inputs) {}

  public default void setVoltage(Voltage volts) {}

  public default void setPosition(Angle position) {}

}
