// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;

import org.littletonrobotics.junction.LogFileUtil;
import org.littletonrobotics.junction.LoggedRobot;
import org.littletonrobotics.junction.Logger;
import org.littletonrobotics.junction.networktables.NT4Publisher;
import org.littletonrobotics.junction.wpilog.WPILOGReader;
import org.littletonrobotics.junction.wpilog.WPILOGWriter;

import com.ctre.phoenix6.SignalLogger;

import edu.wpi.first.hal.AllianceStationID;
import edu.wpi.first.net.WebServer;
import edu.wpi.first.networktables.NetworkTableInstance;
import edu.wpi.first.wpilibj.DataLogManager;
import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.Filesystem;
import java.io.File;
import edu.wpi.first.wpilibj.simulation.DriverStationSim;
import edu.wpi.first.wpilibj.simulation.RoboRioSim;
import edu.wpi.first.wpilibj2.command.Command;
import edu.wpi.first.wpilibj2.command.CommandScheduler;

public class Robot extends LoggedRobot {
  private final RobotContainer m_robotContainer;

  public Robot() {
    WebServer.start(5800, Filesystem.getDeployDirectory().getPath());

    // DO NOT COMMENT THIS OUT!
    // If build fails the 1st time because no BuildConstant:
    // 1. clean your workspace cache
    // 2. run the build command again
    // WHY: BuildConstants is automatically generated during your build but sometimes that makes the
    // build upset
    Logger.recordMetadata("GitSHA", BuildConstants.GIT_SHA);
    Logger.recordMetadata("GitBranch", BuildConstants.GIT_BRANCH);
    Logger.recordMetadata("GitDirty", BuildConstants.DIRTY == 1 ? "UNCOMMITTED CHANGES" : "clean");
    Logger.recordMetadata("BuildDate", BuildConstants.BUILD_DATE);
    Logger.recordMetadata("ProjectName", "2027-Challenge");

    // SET UP LOGGING!
    // How logging works:
    // - ALL logs get published to NetworkTables, ie:
    // - via AdvantageKit Logger.recordOutput OR
    // - via @Logged annotation OR
    // - via SmartDashboard OR
    // - via Shuffleboard OR
    // - by the DriverStation (automatic) OR
    // - by WPILib and other parties (eg Limelight)
    // - All those NetworkTable logs then get saved to a .wpilog file IF:
    // - On the real robot
    // - In sim if EXPLICITLY requested logging: `./gradlew simulateJava -PsimLogging=true`)
    // - Separately, CTRE Phoenix's SignalLogger captures every CAN signal from Phoenix devices
    // (TalonFX, CANcoder, Pigeon2, etc) to a .hoot file (opened with Tuner X):
    // - On the real robot: always on
    // - In sim: only when -PsimLogging=true
    switch (RobotMap.getRobotMode()) {
      case REAL:
        new File("/U/logs/main/").mkdirs(); // Create folders for logs
        new File("/U/logs/ctre/").mkdirs();
        Logger.addDataReceiver(new NT4Publisher()); // Publishes all Logger logs to NetworkTables
        Logger.addDataReceiver(new WPILOGWriter("/U/logs/main/"));
        DataLogManager.start("/U/logs/main/"); // Starts saving logs to USB stick
        SignalLogger.setPath("/U/logs/ctre/"); // Puts .hoot files alongside our main/wpilog logs on
                                               // the USB stick
        SignalLogger.enableAutoLogging(true); // Phoenix writes a .hoot file
        break;

      case SIM:
        Logger.addDataReceiver(new NT4Publisher()); // Publishes all Logger logs to NetworkTables
        if (Boolean.getBoolean("simLogging")) {
          new File("logs/main/").mkdirs(); // Create folders for logs
          new File("logs/ctre/").mkdirs();

          Logger.addDataReceiver(new WPILOGWriter("logs/main/"));

          DataLogManager.start("logs/main/"); // Starts saving logs
          NetworkTableInstance.getDefault() // Saves all NetworkTable logs
              .startEntryDataLog(DataLogManager.getLog(), "", "");
          SignalLogger.setPath("logs/ctre/"); // Overrides the real-robot path so .hoot files go
                                              // where we want
          SignalLogger.enableAutoLogging(true); // Phoenix writes a .hoot file
        } else {
          SignalLogger.enableAutoLogging(false); // Stops Phoenix from writing a .hoot file in sim
        }
        break;

      case REPLAY:
        String inPath = LogFileUtil.findReplayLog();
        Logger.setReplaySource(new WPILOGReader(inPath)); // Sets the log file to replay
        // The addPathSuffix function generates a new filename by adding the suffix.
        // If running replay repeatedly, a numeric index is added to the filename instead.
        Logger.addDataReceiver(new WPILOGWriter(LogFileUtil.addPathSuffix(inPath, "_sim")));
        SignalLogger.enableAutoLogging(false); // No live devices in replay, so no Phoenix logs to
                                               // capture
        break;
    }
    Logger.start();

    // Silence joystick alerts
    DriverStation.silenceJoystickConnectionWarning(true);

    // Log active commands
    Map<String, Integer> commandCounts = new HashMap<>();
    BiConsumer<Command, Boolean> logCommandFunction = (Command command, Boolean active) -> {
      String name = command.getName();
      int count = commandCounts.getOrDefault(name, 0) + (active ? 1 : -1);
      commandCounts.put(name, count);
      Logger.recordOutput("CommandsUnique/" + name + "_" + Integer.toHexString(command.hashCode()),
          active);
      Logger.recordOutput("CommandsAll/" + name, count > 0);
    };
    CommandScheduler.getInstance()
        .onCommandInitialize((Command command) -> logCommandFunction.accept(command, true));
    CommandScheduler.getInstance()
        .onCommandFinish((Command command) -> logCommandFunction.accept(command, false));
    CommandScheduler.getInstance()
        .onCommandInterrupt((Command command) -> logCommandFunction.accept(command, false));

    // Configure Driver Station for sim
    RoboRioSim.setTeamNumber(201);
    if (RobotMap.getRobotMode() == RobotMap.robotState.SIM) {
      DriverStationSim.setAllianceStationId(AllianceStationID.Blue1);
      DriverStationSim.notifyNewData();
    }

    m_robotContainer = new RobotContainer();

    // Start with "not jammed" so the dashboard shows it from the moment the code starts
    JamIndicator.setJammed(false);
  }

  @Override
  public void robotPeriodic() {
    CommandScheduler.getInstance().run();

    // Runs the simulator's pretend hardware and draws the rollers (see ChallengeSim.java)
    ChallengeSim.update();

    // TODO: impl me - if you mark a class with @Logged (WPILib Epilogue), tick it here so it
    // publishes to NetworkTables, eg:
    // var backend = Epilogue.getConfig().backend;
    // Epilogue.mySubsystemLogger.update(backend.getNested("@Logged/MySubsystem"),
    // m_robotContainer.getMySubsystem());
  }

  @Override
  public void disabledInit() {}

  @Override
  public void disabledPeriodic() {}

  @Override
  public void disabledExit() {}

  @Override
  public void autonomousInit() {}

  @Override
  public void autonomousPeriodic() {}

  @Override
  public void autonomousExit() {}

  @Override
  public void teleopInit() {}

  @Override
  public void teleopPeriodic() {}

  @Override
  public void teleopExit() {}

  @Override
  public void testInit() {
    CommandScheduler.getInstance().cancelAll();
  }

  @Override
  public void testPeriodic() {}

  @Override
  public void testExit() {}

  @Override
  public void simulationInit() {}

  @Override
  public void simulationPeriodic() {}
}
