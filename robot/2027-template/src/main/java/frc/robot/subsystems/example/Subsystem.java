package frc.robot.subsystems.example;

import org.littletonrobotics.junction.Logger;
import org.wpilib.command2.Command;
import org.wpilib.command2.SubsystemBase;
import org.wpilib.command2.sysid.SysIdRoutine;

public class Subsystem extends SubsystemBase {

  // NOTE: A subsystem may or may not require a subsystem state. Use this as an example. 
  // Dont call your parameter "parameter" in your implementation.
  public enum subsystem_state {
    EXAMPLE(0);

    private final double parameter;

    subsystem_state(double parameter) {
      this.parameter = parameter;
    }

    public double getParameter() {
      return parameter;
    }
  }

  private subsystem_state currentState = subsystem_state.EXAMPLE;
  private final SysIdRoutine m_subsystemSysId;
  private final SubsystemIO subsystemIO;
  private final SubsystemIOInputsAutoLogged inputs = new SubsystemIOInputsAutoLogged();

  public Subsystem(SubsystemIO subsystemIO) {
    this.subsystemIO = subsystemIO;

    //TODO: implement specific subsystem SysIdRoutine if needed.
    m_subsystemSysId = null;
  }

  @Override
  public void periodic() {

    subsystemIO.updateInputs(inputs);

    Logger.processInputs("Subsystem", inputs);

    //NOTE: If your subsystem doesn't require states, this code should be removed.
    switch (currentState) {
      case EXAMPLE:
        break;
      default:
        break;
    }
  }

  public void setState(subsystem_state state) {
    currentState = state;
  }

  public Command setStateCommand(subsystem_state state) {
    return runOnce(() -> setState(state));
  }
}
