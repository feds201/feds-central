package frc.robot.utils;


//TODO: Refactor Pit Testing to function with IO structure. Code left commented as refrence for future implementation.

// import java.util.HashMap;

// import com.ctre.phoenix6.Orchestra;
// import com.ctre.phoenix6.hardware.CANcoder;
// import com.ctre.phoenix6.hardware.Pigeon2;
// import com.ctre.phoenix6.hardware.TalonFX;
// import com.ctre.phoenix6.swerve.SwerveRequest;

// import org.wpilib.command2.*;
// import org.wpilib.networktables.GenericEntry;
// import org.wpilib.shuffleboard.BuiltInLayouts;
// import org.wpilib.shuffleboard.Shuffleboard;
// import org.wpilib.shuffleboard.ShuffleboardLayout;
// import org.wpilib.shuffleboard.ShuffleboardTab;
// import frc.robot.subsystems.intake.Intake;
// import frc.robot.subsystems.intake.Intake.IntakeState;
// import frc.robot.subsystems.intake.Intake.RollerState;
// import frc.robot.subsystems.feeder.FeederSubsystem;
// import frc.robot.subsystems.feeder.FeederSubsystem.feeder_state;
// import frc.robot.subsystems.shooter.hood.ShooterHoodSubsystem.shooterhood_state;
// import frc.robot.subsystems.shooter.wheels.Flywheel;
// import frc.robot.subsystems.shooter.wheels.Flywheel.shooter_state;
// import frc.robot.subsystems.shooter.hood.ShooterHoodSubsystem;
// import frc.robot.subsystems.spindexer.SpindexerSubsystem;
// import frc.robot.subsystems.spindexer.SpindexerSubsystem.spindexer_state;
// import frc.robot.subsystems.swerve.CommandSwerveDrivetrain;
// import frc.robot.subsystems.testing.Testing;
// import frc.robot.subsystems.testing.Testing.MotorState;
// import frc.robot.RobotContainer;
// import frc.robot.RobotMap;

// //
// //
// // TODO: update, limelights, storage, encoders/voltage, website.
// //
// //
// public class PitTesting {
//   static double poweredThreshold = RobotMap.PitConstants.kPoweredThresholdVolts;


//   static RobotContainer container = RobotContainer.getInstance();
//   static Orchestra testOrchestra = new Orchestra();

//   static CommandSwerveDrivetrain drivetrain = container.getDrivetrain();
//   static Intake intake = container.getIntakeSubsystem();
//   static FeederSubsystem feeder = container.getFeederSubsystem();
//   static SpindexerSubsystem spindexer = container.getSpindexer();
//   static ShooterHoodSubsystem shooterHood = container.getShooterHood();
//   static Flywheel shooterWheels = container.getShooterWheels();
//   static Testing testing = new Testing();

//   // static DigitalInput limit_switch = intake.getLimitSwitch();

//   private static String[] moduleNames = {"Front Left", "Front Right", "Back Left", "Back Right"};

//   private static SwerveRequest.FieldCentric driveRequest = new SwerveRequest.FieldCentric();


//   private static ShuffleboardTab pitTab = Shuffleboard.getTab("Pit Testing");
//   private static HashMap<String, GenericEntry> entryMap = new HashMap<String, GenericEntry>();
//   private static ShuffleboardLayout testLayout = Shuffleboard.getTab("Pit Commands")
//       .getLayout("Test Commands", BuiltInLayouts.kList).withSize(2, 5);


//   private static double testTime = 1.5;
//   private static double drivetrainTestTime = 0.75;
//   private static double musicTime = 1.0;


//   private static Orchestra orchestra = new Orchestra();

//   private static GenericEntry tent = pitTab.add("testState", false).getEntry();


//   public static void createDashboard() {
//     /*
//      * TODO IMPORTANT: non-drivetrain health reporting is not hooked up.
//      *
//      * The Connected and Powered indicators for the feeder, intake, roller, hood,
//      * spindexer, and shooter motors are not registered or updated. The intake
//      * limit-switch indicator is created but never updated. Their Elastic indicators
//      * may be false, missing, or stale and must not be used for diagnosis.
//      *
//      * Drivetrain, CANcoder, Pigeon, Limelight, and USB storage reporting still works.
//      * Restore these indicators through the subsystem IO layer before re-enabling them.
//      */
//     // to save io, music is commented out. TODO: implement music into each real subsystem, accessing
//     // this orchestra.
//     // // sound
//     // orchestra.addInstrument(feeder.getFeederMotor());
//     // orchestra.addInstrument(intake.getRackMotor());
//     // orchestra.addInstrument(intake.getRollerMotor());
//     // orchestra.addInstrument(shooterHood.getShooterHoodMotor());
//     // orchestra.addInstrument(shooterWheels.getShooterLeader());
//     // orchestra.addInstrument(shooterWheels.getShooterFollower1());
//     // orchestra.addInstrument(shooterWheels.getShooterFollower2());
//     // orchestra.addInstrument(shooterWheels.getShooterFollower3());
//     // testOrchestra.addInstrument(testing.getMotor());

//     // for (int i = 0; i < 4; ++i) {
//     // orchestra.addInstrument(drivetrain.getModule(i).getDriveMotor());
//     // orchestra.addInstrument(drivetrain.getModule(i).getSteerMotor());
//     // orchestra.addInstrument(drivetrain.getModule(i).getEncoder());
//     // }

//     // // TODO: add music
//     // var status = orchestra.loadMusic("output.chrp");
//     // if (!status.isOK()) {
//     // System.out.println("Failed to load music");
//     // }

//     // var testStatus = testOrchestra.loadMusic("output.chrp");
//     // if (!testStatus.isOK()) {
//     // System.out.println("Failed to load music");
//     // }

//     // registerEntry("feeder");
//     // registerEntry("intake");
//     // registerEntry("roller");
//     // registerEntry("hood");
//     // registerEntry("topRight");
//     // registerEntry("bottomLeft");
//     // registerEntry("bottomRight");
//     // registerEntry("topLeft");
//     // registerEntry("spindexer");
//     // registerEntry("testing");

//     entryMap.put("limit switch", pitTab.add("switch pressed", false).getEntry());

//     // drivetrain
//     for (int i = 0; i < 4; ++i) {
//       registerEntry("drive" + (i + 1));
//       registerEntry("steer" + (i + 1));
//       registerEntry("encoder" + (i + 1));
//     }

//     registerEntry("pigeon");
//     // Commands.parallel(
//     // new InstantCommand(() -> Elastic.sendNotification(new
//     // Elastic.Notification(Elastic.NotificationLevel.ERROR, "Robot Enabling", "Clear the area"))),
//     // Commands.sequence(
//     // new InstantCommand(() -> testOrchestra.play()),
//     // Commands.waitSeconds(musicTime),
//     // new InstantCommand(() -> testOrchestra.stop())
//     // )
//     // ),

//     // Add commands
//     testLayout.add("Run Testing",
//         Commands.sequence(
//             new InstantCommand(() -> Elastic.sendNotification(new Elastic.Notification(
//                 Elastic.NotificationLevel.ERROR, "Robot Enabling", "Clear the area"))),
//             new InstantCommand(() -> testOrchestra.play()), Commands.waitSeconds(musicTime),
//             new InstantCommand(() -> testOrchestra.stop()), testing.setStateCommand(MotorState.ON),
//             Commands.waitSeconds(testTime), testing.setStateCommand(MotorState.OFF)));

//     testLayout.add("Run Feeder",
//         Commands.sequence(
//             new InstantCommand(() -> Elastic.sendNotification(new Elastic.Notification(
//                 Elastic.NotificationLevel.ERROR, "Robot Enabling", "Clear the area"))),
//             new InstantCommand(() -> orchestra.play()), Commands.waitSeconds(musicTime),
//             new InstantCommand(() -> orchestra.stop()), feeder.setStateCommand(feeder_state.RUN),
//             Commands.waitSeconds(testTime), feeder.setStateCommand(feeder_state.STOP)));

//     testLayout.add("Run Intake",
//         Commands.sequence(
//             new InstantCommand(() -> Elastic.sendNotification(new Elastic.Notification(
//                 Elastic.NotificationLevel.ERROR, "Robot Enabling", "Clear the area"))),
//             new InstantCommand(() -> orchestra.play()), Commands.waitSeconds(musicTime),
//             new InstantCommand(() -> orchestra.stop()),
//             intake.setIntakeStateCommand(IntakeState.INTAKING), Commands.waitSeconds(testTime),
//             intake.setIntakeStateCommand(IntakeState.DEFAULT)));

//     testLayout.add("Run Intake and Rollers",
//         Commands.sequence(
//             new InstantCommand(() -> Elastic.sendNotification(new Elastic.Notification(
//                 Elastic.NotificationLevel.ERROR, "Robot Enabling", "Clear the area"))),
//             new InstantCommand(() -> orchestra.play()), Commands.waitSeconds(musicTime),
//             new InstantCommand(() -> orchestra.stop()),
//             intake.setIntakeStateCommand(IntakeState.INTAKING), Commands.waitSeconds(testTime),
//             intake.setRollerStateCommand(RollerState.AGITATEON), Commands.waitSeconds(testTime),
//             intake.setRollerStateCommand(RollerState.OFF), Commands.waitSeconds(testTime),
//             intake.setIntakeStateCommand(IntakeState.DEFAULT)));

//     testLayout.add("Run Spindexer",
//         Commands.sequence(
//             new InstantCommand(() -> Elastic.sendNotification(new Elastic.Notification(
//                 Elastic.NotificationLevel.ERROR, "Robot Enabling", "Clear the area"))),
//             new InstantCommand(() -> orchestra.play()), Commands.waitSeconds(musicTime),
//             new InstantCommand(() -> orchestra.stop()),
//             spindexer.setStateCommand(spindexer_state.RUN), Commands.waitSeconds(testTime),
//             spindexer.setStateCommand(spindexer_state.STOP)));

//     testLayout.add("Run Shooter Wheels",
//         Commands.sequence(
//             new InstantCommand(() -> Elastic.sendNotification(new Elastic.Notification(
//                 Elastic.NotificationLevel.ERROR, "Robot Enabling", "Clear the area"))),
//             new InstantCommand(() -> orchestra.play()), Commands.waitSeconds(musicTime),
//             new InstantCommand(() -> orchestra.stop()),
//             shooterWheels.setStateCommand(shooter_state.SHOOTING), Commands.waitSeconds(testTime),
//             shooterWheels.setStateCommand(shooter_state.IDLE)));

//     testLayout.add("Move Shooter Hood",
//         Commands.sequence(
//             new InstantCommand(() -> Elastic.sendNotification(new Elastic.Notification(
//                 Elastic.NotificationLevel.ERROR, "Robot Enabling", "Clear the area"))),
//             new InstantCommand(() -> orchestra.play()), Commands.waitSeconds(musicTime),
//             new InstantCommand(() -> orchestra.stop()),
//             shooterHood.setStateCommand(shooterhood_state.OUT), Commands.waitSeconds(testTime),
//             shooterHood.setStateCommand(shooterhood_state.IN)));

//     testLayout.add("test Drivetrain translation",
//         Commands.sequence(
//             new InstantCommand(() -> Elastic.sendNotification(new Elastic.Notification(
//                 Elastic.NotificationLevel.ERROR, "Robot Enabling", "Clear the area"))),
//             new InstantCommand(() -> orchestra.play()), Commands.waitSeconds(musicTime),
//             new InstantCommand(() -> orchestra.stop()),
//             drivetrain.runOnce(() -> drivetrain.setControl(driveRequest.withVelocityX(0.5))),
//             Commands.waitSeconds(drivetrainTestTime),
//             drivetrain.runOnce(() -> drivetrain.setControl(new SwerveRequest.Idle()))));

//     testLayout.add("test Drivetrain rotation",
//         Commands.sequence(
//             new InstantCommand(() -> Elastic.sendNotification(new Elastic.Notification(
//                 Elastic.NotificationLevel.ERROR, "Robot Enabling", "Clear the area"))),
//             new InstantCommand(() -> orchestra.play()), Commands.waitSeconds(musicTime),
//             new InstantCommand(() -> orchestra.stop()),
//             drivetrain.runOnce(() -> drivetrain.setControl(driveRequest.withRotationalRate(1.0))),
//             Commands.waitSeconds(drivetrainTestTime),
//             drivetrain.runOnce(() -> drivetrain.setControl(new SwerveRequest.Idle()))));
//   }

//   public static void updateDashboard() {
//     // //Seems to not do anything? commenting out to save io layer
//     // updateEntry("feeder", feeder.getFeederMotor());
//     // updateEntry("intake", intake.getRackMotor());
//     // updateEntry("roller", intake.getRollerMotor());
//     // updateEntry("hood", shooterHood.getShooterHoodMotor());
//     // updateEntry("topRight", shooterWheels.getShooterLeader());
//     // updateEntry("bottomLeft", shooterWheels.getShooterFollower1());
//     // updateEntry("bottomRight", shooterWheels.getShooterFollower2());
//     // updateEntry("topLeft", shooterWheels.getShooterFollower3());
//     // updateEntry("spindexer", spindexer.getSpindexerMotor());
//     // updateEntry("testing", testing.getMotor());

//     // TODO: reimplement limit switch ot pit testing dash
//     // entryMap.get("limit switch").setBoolean(!limit_switch.get());

//     tent.setBoolean(testing.getState() == MotorState.ON);

//     for (int i = 0; i < 4; ++i) {
//       updateEntry("drive" + (i + 1), drivetrain.getModule(i).getDriveMotor());
//       updateEntry("steer" + (i + 1), drivetrain.getModule(i).getSteerMotor());
//       updateEntry("encoder" + (i + 1), drivetrain.getModule(i).getEncoder());
//     }

//     updateEntry("pigeon", drivetrain.getPigeon2());
//   }

//   private static void registerEntry(String name) {
//     entryMap.put(name + " Connected", pitTab.add(name + " Connected", false).getEntry());
//     entryMap.put(name + " Powered", pitTab.add(name + " Powered", false).getEntry());
//   }

//   private static void updateEntry(String name, TalonFX motor) {
//     if (entryMap.get(name + " Connected") != null) {
//       entryMap.get(name + " Connected").setBoolean(motor.isConnected());
//       entryMap.get(name + " Powered")
//           .setBoolean(motor.getSupplyVoltage().getValueAsDouble() > poweredThreshold);
//     }
//   }

//   private static void updateEntry(String name, CANcoder encoder) {
//     if (entryMap.get(name + " Connected") != null) {
//       entryMap.get(name + " Connected").setBoolean(encoder.isConnected());
//       entryMap.get(name + " Powered")
//           .setBoolean(encoder.getSupplyVoltage().getValueAsDouble() > poweredThreshold);
//     }
//   }

//   private static void updateEntry(String name, Pigeon2 pigeon) {
//     if (entryMap.get(name + " Connected") != null) {
//       entryMap.get(name + " Connected").setBoolean(pigeon.isConnected());
//       entryMap.get(name + " Powered")
//           .setBoolean(pigeon.getSupplyVoltage().getValueAsDouble() > poweredThreshold);
//     }
//   }
// }
