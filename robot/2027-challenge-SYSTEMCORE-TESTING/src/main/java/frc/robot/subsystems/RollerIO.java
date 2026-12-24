package frc.robot.subsystems;

import org.littletonrobotics.junction.AutoLog;
import org.wpilib.units.measure.Angle;
import org.wpilib.units.measure.Voltage;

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
