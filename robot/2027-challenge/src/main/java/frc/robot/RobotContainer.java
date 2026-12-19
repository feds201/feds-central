// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.
package frc.robot;

import edu.wpi.first.wpilibj2.command.button.CommandXboxController;
import frc.robot.subsystems.RollerIOTalonFX;
import frc.robot.subsystems.RollerSubsystem;
import frc.robot.subsystems.vision.VisionIO;
import frc.robot.subsystems.vision.VisionIOLimelight;
import frc.robot.subsystems.vision.VisionSubsystem;

public class RobotContainer extends ControllerBindings {
  private static RobotContainer instance;

  private final CommandXboxController controller = new CommandXboxController(0);
  private final CommandXboxController operaterController = new CommandXboxController(1);

  RollerSubsystem rollerSubsystem;
  VisionSubsystem visionSubsystem;

  public RollerSubsystem getRollerSubsystem() {
    return rollerSubsystem;
  }

  public VisionSubsystem getVisionSubsystem() {
    return visionSubsystem;
  }

  public RobotContainer() {
    instance = this;
    switch (RobotMap.getRobotMode()) {
      case REAL:
        rollerSubsystem = new RollerSubsystem(new RollerIOTalonFX());
        visionSubsystem = new VisionSubsystem(new VisionIOLimelight());
        break;
      case SIM:
        rollerSubsystem = new RollerSubsystem(new RollerIOTalonFX());
        // the simulator's pretend Limelight publishes the same values as the real one
        visionSubsystem = new VisionSubsystem(new VisionIOLimelight());
        break;
      case REPLAY:
        rollerSubsystem = new RollerSubsystem(new RollerIOTalonFX());
        // in replay the vision inputs come from the log
        visionSubsystem = new VisionSubsystem(new VisionIO() {});
        break;
      default:
        break;
    }
    setupDriveBindings(controller);
    setupOperatorBindings(operaterController);
  }

  public static RobotContainer getInstance() {
    return instance;
  }

  public CommandXboxController getDriverController() {
    return controller;
  }

  public CommandXboxController getOperatorController() {
    return operaterController;
  }


}
