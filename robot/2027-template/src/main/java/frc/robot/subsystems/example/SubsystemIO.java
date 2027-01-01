package frc.robot.subsystems.example;

import org.littletonrobotics.junction.AutoLog;
import org.littletonrobotics.junction.GenerateBlank;

@GenerateBlank 
public interface SubsystemIO {

  @AutoLog
  public static class SubsystemIOInputs {
    //include subsystem inputs as doubles, booleans, or strings. Units should be in base units (volts, amps, meters, rotations, celsius, etc.), 
    // with units clearly specified in variable name (e.g., subsystemPositionRotations, subsystemCurrentAmps, etc.)
  }

  public default void updateInputs(SubsystemIOInputs inputs) {}

  public default void runSysIdRoutine(double volts) {}
}
