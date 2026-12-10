package frc.robot.subsystems;

import com.ctre.phoenix6.BaseStatusSignal;
import com.ctre.phoenix6.StatusSignal;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.controls.VoltageOut;
import com.ctre.phoenix6.hardware.ParentDevice;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.InvertedValue;
import com.ctre.phoenix6.signals.NeutralModeValue;
import edu.wpi.first.units.measure.Angle;
import edu.wpi.first.units.measure.AngularVelocity;
import edu.wpi.first.units.measure.Current;
import edu.wpi.first.units.measure.Temperature;
import edu.wpi.first.units.measure.Voltage;
import frc.robot.ChallengeSim;
import frc.robot.RobotMap.*;

public class RollerIOTalonFX implements RollerIO {

  private final TalonFX rollerMotor;
  private final StatusSignal<Angle> rollerMotorPosition;
  private final StatusSignal<AngularVelocity> rollerMotorVelocity;
  private final StatusSignal<Voltage> rollerMotorAppliedVoltage;
  private final StatusSignal<Current> rollerMotorCurrent;
  private final StatusSignal<Temperature> rollerMotorTemp;

  private final TalonFXConfiguration config;
  private final VoltageOut vOut = new VoltageOut(0);

  public RollerIOTalonFX() {
    rollerMotor = new TalonFX(RollerConstants.kRollerMotorId);
    rollerMotorPosition = rollerMotor.getPosition();
    rollerMotorVelocity = rollerMotor.getVelocity();
    rollerMotorAppliedVoltage = rollerMotor.getMotorVoltage();
    rollerMotorCurrent = rollerMotor.getStatorCurrent();
    rollerMotorTemp = rollerMotor.getDeviceTemp();

    config = new TalonFXConfiguration();
    config.MotorOutput.NeutralMode = NeutralModeValue.Brake;
    config.MotorOutput.Inverted = InvertedValue.Clockwise_Positive;
    config.CurrentLimits.StatorCurrentLimitEnable = true;
    config.CurrentLimits.StatorCurrentLimit = 40;

    rollerMotor.getConfigurator().apply(config);
    ChallengeSim.attach(rollerMotor);

    BaseStatusSignal.setUpdateFrequencyForAll(50, rollerMotorPosition, rollerMotorVelocity,
        rollerMotorAppliedVoltage, rollerMotorCurrent, rollerMotorTemp);
    ParentDevice.optimizeBusUtilizationForAll(rollerMotor);
  }

  @Override
  public void updateInputs(RollerIOInputs inputs) {
    BaseStatusSignal.refreshAll(rollerMotorPosition, rollerMotorVelocity, rollerMotorAppliedVoltage,
        rollerMotorCurrent, rollerMotorTemp);

    inputs.rollerMotorPosition = rollerMotorPosition.getValue();

    inputs.rollerMotorVelocity = rollerMotorVelocity.getValue();

    inputs.rollerMotorAppliedVoltage = rollerMotorAppliedVoltage.getValue();

    inputs.rollerMotorCurrent = rollerMotorCurrent.getValue();
    inputs.rollerMotorTemp = rollerMotorTemp.getValue();
  }

  @Override
  public void setVoltage(Voltage volts) {
    rollerMotor.setControl(vOut.withOutput(volts));
  }

  @Override
  public void stop() {
    rollerMotor.setControl(vOut.withOutput(0));
  }

}
