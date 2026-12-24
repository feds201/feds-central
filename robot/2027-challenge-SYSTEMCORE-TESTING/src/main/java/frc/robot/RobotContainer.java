// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.
package frc.robot;

import org.wpilib.command2.button.CommandXboxController;

import frc.robot.subsystems.RollerIO;
import frc.robot.subsystems.RollerIOTalonFX;
import frc.robot.subsystems.RollerSubsystem;
import frc.robot.subsystems.vision.VisionIO;
import frc.robot.subsystems.vision.VisionIOLimelight;
import frc.robot.subsystems.vision.VisionSubsystem;

public class RobotContainer extends ControllerBindings {
  private static RobotContainer instance;

  private final CommandXboxController controller = new CommandXboxController(0);
  private final CommandXboxController operaterController = new CommandXboxController(1);

  private final RollerSubsystem rollerSubsystem;
  private final VisionSubsystem visionSubsystem;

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
        visionSubsystem = new VisionSubsystem(new VisionIOLimelight());
        break;
         default:
          // if its not a real robot or a sim robot, then its a replay, so use the simulation IO
        rollerSubsystem = new RollerSubsystem(new RollerIO(){});
        visionSubsystem = new VisionSubsystem(new VisionIO(){});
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
