//TODO: I commented everything due to the absence of TunerConstants and Advantagekit TalonFXSwerve. Uncomment when those are implemented.

// // Copyright (c) FIRST and other WPILib contributors.
// // Open Source Software; you can modify and/or share it under the terms of
// // the WPILib BSD license file in the root directory of this project.

// package frc.robot.commands.swerve;

// import static org.wpilib.units.Units.DegreesPerSecond;
// import static org.wpilib.units.Units.MetersPerSecond;
// import static org.wpilib.units.Units.RadiansPerSecond;
// import static org.wpilib.units.Units.RotationsPerSecond;

// import com.ctre.phoenix6.swerve.SwerveRequest;

// import org.wpilib.math.util.MathUtil;
// import org.wpilib.math.controller.PIDController;
// import org.wpilib.math.geometry.Pose2d;
// import org.wpilib.telemetry.Telemetry;
// import org.wpilib.tunable.Tunable;
// import org.wpilib.tunable.Selectable;
// import org.wpilib.command2.Command;
// import frc.robot.Constants;

// /*
//  * You should consider using the more terse Command factories API instead
//  * https://docs.wpilib.org/en/stable/docs/software/commandbased/organizing-command-based.html#
//  * defining-commands
//  */
// public class PIDToPose extends Command {
//   /** Creates a new PIDToPose. */

//   // TODO: Implement when tunerconstants comes around 
//   public static final double MAX_SPEED = 0; //TunerConstants.kSpeedAt12Volts.in(MetersPerSecond);
//   public static final double MAX_ANGULAR_RATE = RotationsPerSecond.of(2).in(RadiansPerSecond);

//   // tune these values
//   private final PIDController xPID = new PIDController(Constants.PIDToPoseConstants.xP,
//       Constants.PIDToPoseConstants.xI, Constants.PIDToPoseConstants.xD);
//   private final PIDController yPID = new PIDController(Constants.PIDToPoseConstants.yP,
//       Constants.PIDToPoseConstants.yI, Constants.PIDToPoseConstants.yD);
//   private final PIDController rotPID = new PIDController(Constants.PIDToPoseConstants.rotP,
//       Constants.PIDToPoseConstants.rotI, Constants.PIDToPoseConstants.rotD);

//     //TODO: fix when Advantagekit TalonFXSwerve is implemented
//   //private CommandSwerveDrivetrain dt;
//   private Pose2d targetPose;

//   private SwerveRequest.FieldCentric driveRequest;

//   public PIDToPose(CommandSwerveDrivetrain dt, Pose2d targetPose) {
//     this.dt = dt;
//     this.targetPose = targetPose;

//     driveRequest = new SwerveRequest.FieldCentric().withDeadband(MAX_SPEED * .07)
//         .withRotationalDeadband(MAX_ANGULAR_RATE * .07);

//     rotPID.enableContinuousInput(-180, 180);
//     rotPID.setTolerance(3);

//     addRequirements(this.dt);
//   }

//   // Called when the command is initially scheduled.
//   @Override
//   public void initialize() {
//     xPID.reset();
//     yPID.reset();
//     rotPID.reset();
//   }

//   // Called every time the scheduler runs while the command is scheduled.
//   @Override
//   public void execute() {
//     Pose2d currentPose = dt.getState().Pose;

//     double rotationOutput = rotPID.calculate(currentPose.getRotation().getDegrees(), // current
//                                                                                      // rotation
//         targetPose.getRotation().getDegrees()); // target rotation
//     double xTransOutput = xPID.calculate(currentPose.getX(), targetPose.getX());
//     double yTransOutput = yPID.calculate(currentPose.getY(), targetPose.getY());

//     double maxAngularRateDegreesPerSecond = RotationsPerSecond.of(2).in(DegreesPerSecond);
//     rotationOutput = Math.clamp(rotationOutput, -maxAngularRateDegreesPerSecond,
//         maxAngularRateDegreesPerSecond);
//     xTransOutput = Math.clamp(xTransOutput, -MAX_SPEED, MAX_SPEED);
//     yTransOutput = Math.clamp(yTransOutput, -MAX_SPEED, MAX_SPEED);

//     Telemetry.log("rotationoutput", rotationOutput);
//     Telemetry.log("xTransOutput", xTransOutput);
//     Telemetry.log("yTransOutput", yTransOutput);

//     dt.setControl(driveRequest.withVelocityX(MetersPerSecond.of(xTransOutput))
//         .withVelocityY(MetersPerSecond.of(yTransOutput))
//         .withRotationalRate(DegreesPerSecond.of(rotationOutput)));
//   }

//   // Called once the command ends or is interrupted.
//   @Override
//   public void end(boolean interrupted) {
//     dt.setControl(new SwerveRequest.Idle());
//   }

//   // Returns true when the command should end.
//   @Override
//   public boolean isFinished() {
//     return false;
//   }
// }
