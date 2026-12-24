package frc.robot.subsystems;

import static org.wpilib.units.Units.Amps;
import static org.wpilib.units.Units.Celsius;
import static org.wpilib.units.Units.Rotation;
import static org.wpilib.units.Units.RotationsPerSecond;
import static org.wpilib.units.Units.Volts;

import org.wpilib.hardware.bus.CANPort;

import com.ctre.phoenix6.BaseStatusSignal;
import com.ctre.phoenix6.CANBus;
import com.ctre.phoenix6.StatusSignal;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.controls.VoltageOut;
import com.ctre.phoenix6.hardware.ParentDevice;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.InvertedValue;
import com.ctre.phoenix6.signals.NeutralModeValue;
import org.wpilib.units.measure.Angle;
import org.wpilib.units.measure.AngularVelocity;
import org.wpilib.units.measure.Current;
import org.wpilib.units.measure.Temperature;
import org.wpilib.units.measure.Voltage;
import frc.robot.ChallengeSim;
import frc.robot.RobotMap.*;

public class RollerIOTalonFX implements RollerIO {
  // NOTE: [p3] CAN id lives w/ the motor (before it was in RobotMap, far from its use)
  private static final int kRollerMotorId = 61;

  private final TalonFX rollerMotor;
  private final CANBus systemcoreBus = new CANBus(CANPort.CAN_S0);
  private final StatusSignal<Angle> rollerMotorPosition;
  private final StatusSignal<AngularVelocity> rollerMotorVelocity;
  private final StatusSignal<Voltage> rollerMotorAppliedVoltage;
  private final StatusSignal<Current> rollerMotorCurrent;
  private final StatusSignal<Temperature> rollerMotorTemp;

  private final TalonFXConfiguration config;
  private final VoltageOut vOut = new VoltageOut(0);


  public RollerIOTalonFX() {
    rollerMotor = new TalonFX(kRollerMotorId, systemcoreBus);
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
  public void setPosition(Angle position) {
    rollerMotor.setPosition(position);
  }
}
