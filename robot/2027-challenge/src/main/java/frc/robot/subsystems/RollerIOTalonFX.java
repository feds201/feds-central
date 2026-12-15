package frc.robot.subsystems;

import static edu.wpi.first.units.Units.Amps;
import static edu.wpi.first.units.Units.Celsius;
import static edu.wpi.first.units.Units.Rotation;
import static edu.wpi.first.units.Units.RotationsPerSecond;
import static edu.wpi.first.units.Units.Volt;
import static edu.wpi.first.units.Units.Volts;
import com.ctre.phoenix6.BaseStatusSignal;
import com.ctre.phoenix6.StatusSignal;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.controls.NeutralOut;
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
import frc.robot.RobotMap;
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
  private final NeutralOut nOut = new NeutralOut();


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

    PhoenixUtil.tryUntilOk(5, () -> rollerMotor.getConfigurator().apply(config, .25));

    ChallengeSim.attach(rollerMotor);

    BaseStatusSignal.setUpdateFrequencyForAll(50, rollerMotorPosition, rollerMotorVelocity,
        rollerMotorAppliedVoltage, rollerMotorCurrent);
    rollerMotorTemp.setUpdateFrequency(4);

    ParentDevice.optimizeBusUtilizationForAll(rollerMotor);
  }

  @Override
  public void updateInputs(RollerIOInputs inputs) {
    BaseStatusSignal.refreshAll(rollerMotorPosition, rollerMotorVelocity, rollerMotorAppliedVoltage,
        rollerMotorCurrent, rollerMotorTemp);

    inputs.rollerMotorPositionRotations = rollerMotorPosition.getValue().in(Rotation);

    inputs.rollerMotorVelocityRotationsPerSecond =
        rollerMotorVelocity.getValue().in(RotationsPerSecond);

    inputs.rollerMotorAppliedVoltageVolts = rollerMotorAppliedVoltage.getValue().in(Volts);
    inputs.rollerMotorCurrentAmps = rollerMotorCurrent.getValue().in(Amps);
    inputs.rollerMotorTempCelsius = rollerMotorTemp.getValue().in(Celsius);

  }

  @Override
  public void setVoltage(Voltage volts) {
    rollerMotor.setControl(vOut.withOutput(volts));
  }

  @Override
  public void stop() {
    rollerMotor.setControl(nOut);
  }

  @Override
  public void setPosition(Angle position) {
    rollerMotor.setPosition(position);
  }
}
