// Push it
// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.
package frc.robot;

import org.wpilib.telemetry.Telemetry;
import org.wpilib.tunable.Selectable;

import frc.robot.subsystems.example.Subsystem;
import frc.robot.subsystems.example.SubsystemIO;
import frc.robot.subsystems.example.SubsystemIOReal;
import frc.robot.subsystems.example.SubsystemIOSim;

import org.wpilib.command2.Command;
import org.wpilib.command2.button.CommandXboxController;

public class RobotContainer extends ControllerBindings {
  private static RobotContainer instance;

  private static java.io.File usb = Constants.USBLoggingConstants.usb;


  private final CommandXboxController controller = new CommandXboxController(0);
  private final CommandXboxController operaterController = new CommandXboxController(1);

  private final Telemetry telemetry;

  private final Selectable<Command> autoChooserSelectable = new Selectable<>();

  private final Subsystem exampleSubsystem;

  public static RobotContainer getInstance() {
    return instance;
  }

  public CommandXboxController getDriverController() {
    return controller;
  }

  public CommandXboxController getOperatorController() {
    return operaterController;
  }


  public RobotContainer() {
    instance = this;

   if(Constants.currentMode == Constants.Mode.REAL){
    // Initialize subsystems with real IO
    exampleSubsystem = new Subsystem(new SubsystemIOReal());
   } else if(Constants.currentMode == Constants.Mode.SIM) {
    // Initialize subsystems with sim IO
    exampleSubsystem = new Subsystem(new SubsystemIOSim());
   } else if(Constants.currentMode == Constants.Mode.REPLAY) {
    // Initialize subsystems with default IO (e.g., new SubsystemIO() {})
    exampleSubsystem = new Subsystem(new SubsystemIO() {});
   } else {
    throw new IllegalStateException("Unexpected value: " + Constants.currentMode);
   }

    setupDriveBindings(controller);
    setupOperatorBindings(operaterController);

    registerPathPlannerNamedCommands();

    
    //TODO: Get valid 2027 CTRE tuner constants file and fix telemetry.java
    telemetry = null;
    //telemetry = new Telemetry(TunerConstants.kSpeedAt12Volts.in(MetersPerSecond));
    // drivetrain.registerTelemetry(telemetry::telemeterize);

    //TODO: Set up auto chooser with pathplanner autos

  }

  public void updateLocalization() {
    // if (llMain.isConnected() && SmartDashboard.getBoolean("UseMainLL", true)) {
    //   llMain.updateLocalizationLimelight(drivetrain);
    //   // set backup to viewfinder pipeline when not in use
    //   if (llBackup.getData().pipelineData.getCurrentPipelineIndex() != 1)
    //     llBackup.getSettings().withPipelineIndex(1);
    //   Telemetry.log("Active Limelight", "MAIN");
    // } else {
    //   llBackup.updateLocalizationLimelight(drivetrain);
    //   // ensure atag pipeline is selected when llbackup is used for localization
    //   if (llBackup.getData().pipelineData.getCurrentPipelineIndex() != 0)
    //     llBackup.getSettings().withPipelineIndex(0);
    //   Telemetry.log("Active Limelight", "BACKUP");
    // }
  }

  public void initSimulation() {
    //TODO: Refactor Simulation. Is this method necessary?
  }

  public void updateSimulation() {
    //TODO: Refactor Simulation. Is this method necessary?
  }

  public Command getAutonomousCommand() {
    return autoChooserSelectable.getSelected();
  }

  public void registerPathPlannerNamedCommands() {
    //Register named commands here
  }


}
