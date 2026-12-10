package frc.robot;

import com.ctre.phoenix6.configs.MotorOutputConfigs;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.InvertedValue;
import edu.wpi.first.math.system.plant.DCMotor;
import edu.wpi.first.math.system.plant.LinearSystemId;
import edu.wpi.first.math.util.Units;
import edu.wpi.first.networktables.NetworkTable;
import edu.wpi.first.networktables.NetworkTableInstance;
import edu.wpi.first.wpilibj.DriverStation;
import edu.wpi.first.wpilibj.Notifier;
import edu.wpi.first.wpilibj.RobotBase;
import edu.wpi.first.wpilibj.simulation.DCMotorSim;
import edu.wpi.first.wpilibj.util.Color8Bit;
import org.littletonrobotics.junction.Logger;
import org.littletonrobotics.junction.mechanism.LoggedMechanism2d;
import org.littletonrobotics.junction.mechanism.LoggedMechanismLigament2d;
import org.littletonrobotics.junction.mechanism.LoggedMechanismRoot2d;

/**
 * Lets your end effector code run on a laptop, with no robot. You don't need to change this file.
 *
 * <p>
 * Give it your motor once, where you create the motor:
 *
 * <pre>
 * ChallengeSim.attach(motor);
 * </pre>
 *
 * <p>
 * In the simulator it then pretends to be the hardware: a motor that spins when your code sends it
 * volts, a cone or cube that the rollers pull in and that stops them at the end, and a Limelight
 * that sees AprilTag 23 on the cone. It also draws the rollers and the game piece. On the real
 * robot it only draws the rollers turning. See the README for how to run it and which keys to use.
 *
 * <p>
 * It assumes positive volts pull the cone in and negative volts pull the cube in (like the real end
 * effector, the cube goes the opposite way), the motor turns 2.5 times per roller turn, and the
 * rollers are 2 in across. It follows your motor's Inverted setting.
 */
public final class ChallengeSim {
  private static ChallengeSim instance;

  /** Call this once, right after you create your motor. */
  public static void attach(TalonFX motor) {
    if (RobotBase.isSimulation() && motor.getDeviceID() != ChallengeConstants.MOTOR_CAN_ID) {
      DriverStation.reportError("ChallengeSim: the motor you gave it has CAN ID "
          + motor.getDeviceID() + ", which is not the end effector's motor. Nothing will move.",
          false);
      return;
    }
    instance = new ChallengeSim(motor);
  }

  /** Robot.java calls this every loop. It does nothing until attach() has been called. */
  public static void update() {
    if (instance == null) {
      return;
    }
    if (RobotBase.isSimulation()) {
      instance.updateSimDirection();
      instance.updateSimPiece();
    }
    instance.updatePicture();
  }

  private final TalonFX motor;
  private final NetworkTable limelight =
      NetworkTableInstance.getDefault().getTable(ChallengeConstants.LIMELIGHT_NAME);

  private ChallengeSim(TalonFX motor) {
    this.motor = motor;
    // the cone and cube are made first so that the rollers are drawn on top of them
    if (RobotBase.isSimulation()) {
      buildSimPicture();
    }
    buildMechanism2d();
    if (RobotBase.isSimulation()) {
      simMotorTimer.startPeriodic(SIM_MOTOR_STEP_SECONDS);
    }
  }

  private void updatePicture() {
    double rollerRotations = motor.getPosition().getValueAsDouble() / ChallengeConstants.GEAR_RATIO;
    // Drawn at 1/10 speed, otherwise the spokes spin too fast to see which way they turn.
    for (int i = 0; i < spokes.length; i++) {
      spokes[i].setAngle(spokeDirection[i] * rollerRotations * 360.0 / 10.0);
    }
    Logger.recordOutput("EndEffector/Mechanism", mechanism);
  }

  // ---- 2D picture: side view, laid out like the real end effector. Sizes are in meters. ----
  // The cone comes in from the lower right, tip first, heading up and to the left. One roller sits
  // on the upper side of the cone and two on the lower side, and the two sides turn opposite ways.
  private static final double PICTURE_WIDTH = 0.78;
  private static final double PICTURE_HEIGHT = 0.90;
  /** Direction the cone travels when it is pulled in, degrees (0 = right, 90 = up). */
  private static final double IN_ANGLE_DEG = 122.6;
  /** Where the cone's tip first meets the rollers. */
  private static final double MOUTH_X = 0.36;
  private static final double MOUTH_Y = 0.54;
  private static final double ROLLER_RADIUS =
      Units.inchesToMeters(ChallengeConstants.ROLLER_DIAMETER_INCHES / 2);
  /**
   * The two cone rollers' centers sit this far to either side of the cone's path. That is snug on
   * the cone's tip. Further in the cone is wider than the gap, and it is drawn passing behind the
   * rollers.
   */
  private static final double ROLLER_GAP = 0.055;

  private final LoggedMechanism2d mechanism = new LoggedMechanism2d(PICTURE_WIDTH, PICTURE_HEIGHT);
  private final LoggedMechanismLigament2d[] spokes = new LoggedMechanismLigament2d[3];
  /** +1 for rollers that turn counter-clockwise on intake, -1 for clockwise. */
  private final double[] spokeDirection = {-1, +1, -1};
  /** Center of the lowest roller: straight below the middle one. It is there for cubes. */
  private static final double[] CUBE_ROLLER_CENTER =
      {picturePoint(0.03, ROLLER_GAP)[0], picturePoint(0.03, ROLLER_GAP)[1] - 0.075};
  /** Center of the square bar the cube gets pressed against, below the lowest roller. */
  private static final double[] SQUARE_BAR_CENTER =
      {CUBE_ROLLER_CENTER[0], CUBE_ROLLER_CENTER[1] - 0.12};

  /**
   * A point "along" meters further in than the mouth and "across" meters to the cone's lower side.
   */
  private static double[] picturePoint(double along, double across) {
    double in = Math.toRadians(IN_ANGLE_DEG);
    return new double[] {MOUTH_X + along * Math.cos(in) - across * Math.sin(in),
        MOUTH_Y + along * Math.sin(in) + across * Math.cos(in)};
  }

  private void buildMechanism2d() {
    double[][] centers = {picturePoint(0.02, -ROLLER_GAP), // top roller: upper side of the cone
        picturePoint(0.03, ROLLER_GAP), // middle roller: lower side of the cone
        CUBE_ROLLER_CENTER // lowest roller: for cubes
    };
    // the square bar, drawn as a diamond like in the sketch
    double barHalf = 0.018;
    LoggedMechanismLigament2d bar =
        mechanism.getRoot("SquareBar", SQUARE_BAR_CENTER[0], SQUARE_BAR_CENTER[1] - barHalf)
            .append(new LoggedMechanismLigament2d("Bar0", barHalf * Math.sqrt(2), 45, 6,
                new Color8Bit(150, 160, 175)));
    for (int k = 1; k < 4; k++) {
      bar = bar.append(new LoggedMechanismLigament2d("Bar" + k, barHalf * Math.sqrt(2), 90, 6,
          new Color8Bit(150, 160, 175)));
    }
    Color8Bit rimColor = new Color8Bit(150, 160, 175);
    Color8Bit spokeColor = new Color8Bit(255, 255, 255);
    int sides = 16;
    Color8Bit fillColor = new Color8Bit(45, 45, 52);
    for (int i = 0; i < 3; i++) {
      // In the simulator the rollers are filled in, so the cone passes behind them: a fan of thick
      // lines from the center. (Not on the real robot: there is no cone to hide there.)
      if (RobotBase.isSimulation()) {
        LoggedMechanismRoot2d fill = mechanism.getRoot("Fill" + i, centers[i][0], centers[i][1]);
        for (int k = 0; k < 36; k++) {
          fill.append(new LoggedMechanismLigament2d("Fill" + i + "_" + k, ROLLER_RADIUS, k * 10.0,
              6, fillColor));
        }
      }
      // the round outline: a chain of short straight pieces
      double sideLength = 2 * ROLLER_RADIUS * Math.sin(Math.PI / sides);
      LoggedMechanismLigament2d piece =
          mechanism.getRoot("Rim" + i, centers[i][0] + ROLLER_RADIUS, centers[i][1])
              .append(new LoggedMechanismLigament2d("Rim" + i + "_0", sideLength,
                  90 + 180.0 / sides, 3, rimColor));
      for (int k = 1; k < sides; k++) {
        piece = piece.append(new LoggedMechanismLigament2d("Rim" + i + "_" + k, sideLength,
            360.0 / sides, 3, rimColor));
      }
      // the spoke turns with the roller so you can see it spin
      spokes[i] = mechanism.getRoot("Roller" + i, centers[i][0], centers[i][1])
          .append(new LoggedMechanismLigament2d("Spoke" + i, ROLLER_RADIUS, 0, 4, spokeColor));
    }
  }

  // ---- Simulation only: a pretend motor and a pretend game piece, so this runs on a laptop ----
  // None of this runs on the real robot.
  /**
   * How far a cone goes in, inches: its whole height. It stops when its wide base reaches the
   * rollers. There is no wall; the red line only marks where the tip ends up.
   */
  private static final double SIM_CONE_END_DEPTH_INCHES = 12.8125;
  /** How far a cube goes in before it is fully held, inches. */
  private static final double SIM_CUBE_END_DEPTH_INCHES = 4.0;
  /** Roller is 2 in across, so one roller turn moves the piece this many inches. */
  private static final double SIM_INCHES_PER_ROLLER_TURN =
      ChallengeConstants.ROLLER_DIAMETER_INCHES * Math.PI;
  /**
   * Cone inches moved per inch the rollers turn. On the mentors' end effector the rollers turn
   * about 8 in to pull a cone all the way in, so the cone seems to travel faster than expected.
   * TODO(mihai): investigate why.
   */
  private static final double SIM_CONE_SLIP = SIM_CONE_END_DEPTH_INCHES / 8.0;

  private static final int NONE = 0;
  private static final int CONE = 1;
  private static final int CUBE = 2;
  private int simPiece = NONE; // the c key steps through cone, cube, none
  private boolean simCrooked = false; // the j key puts in a cone that gets stuck partway
  /**
   * How far the cone's tip is from the rollers, inches. Up/down arrow keys move it. 0 = touching.
   */
  private double simAwayInches = 0.0;
  /** Where the c key puts a new cone: this far from the rollers, inches. */
  private static final double SIM_CONE_PLACED_AWAY_INCHES = 3.0;
  /** Pretend camera-to-tag distance when the cone's tip is just touching the rollers, inches. */
  private static final double SIM_TAG_DISTANCE_WHEN_TOUCHING_INCHES = 20.0;
  /** How far a crooked cone gets before it sticks, inches. */
  private static final double SIM_CROOKED_STUCK_DEPTH_INCHES = 4.0;
  private double simDepthInches = 0.0; // 0 = just touching the rollers
  private double simLastRollerTurns = 0.0;
  private LoggedMechanismRoot2d simConeRoot;

  // Cone drawn on its side, tip first: narrow at the tip, wide at the base, with its square foot.
  private static final double CONE_LENGTH = Units.inchesToMeters(12.8125);
  private static final double CONE_TIP_HALF = 0.02;
  private static final double CONE_BASE_HALF = 0.06;
  private static final double CONE_FOOT_HALF = Units.inchesToMeters(8.375 / 2);
  private static final double CONE_SIDE = Math.hypot(CONE_LENGTH, CONE_BASE_HALF - CONE_TIP_HALF);
  private static final double CONE_SLOPE_DEG =
      Math.toDegrees(Math.atan2(CONE_BASE_HALF - CONE_TIP_HALF, CONE_LENGTH));
  private static final double[] CONE_PIECE_LENGTHS =
      {2 * CONE_TIP_HALF, CONE_SIDE, 2 * CONE_BASE_HALF, CONE_SIDE, 2 * CONE_FOOT_HALF};

  private LoggedMechanismRoot2d simFootRoot;
  private final LoggedMechanismLigament2d[] simConePieces = new LoggedMechanismLigament2d[5];

  private void buildSimPicture() {
    // red line = where the cone's tip is when the cone is all the way in (a marker, not a wall)
    double[] end = picturePoint(Units.inchesToMeters(SIM_CONE_END_DEPTH_INCHES), 0.10);
    mechanism.getRoot("End", end[0], end[1]).append(new LoggedMechanismLigament2d("EndLine", 0.20,
        IN_ANGLE_DEG + 270, 4, new Color8Bit(230, 40, 40)));
    // orange outline = the cone, drawn only when one is present (lengths are 0 until then)
    Color8Bit orange = new Color8Bit(255, 150, 20);
    simConeRoot = mechanism.getRoot("Cone", MOUTH_X, MOUTH_Y);
    simConePieces[0] =
        simConeRoot.append(new LoggedMechanismLigament2d("Tip", 0, IN_ANGLE_DEG + 90, 5, orange));
    simConePieces[1] = simConePieces[0]
        .append(new LoggedMechanismLigament2d("Bottom", 0, 90 - CONE_SLOPE_DEG, 5, orange));
    simConePieces[2] = simConePieces[1]
        .append(new LoggedMechanismLigament2d("Base", 0, 90 + CONE_SLOPE_DEG, 5, orange));
    simConePieces[3] = simConePieces[2]
        .append(new LoggedMechanismLigament2d("Top", 0, 90 + CONE_SLOPE_DEG, 5, orange));
    simFootRoot = mechanism.getRoot("ConeFoot", MOUTH_X, MOUTH_Y);
    simConePieces[4] =
        simFootRoot.append(new LoggedMechanismLigament2d("Foot", 0, IN_ANGLE_DEG + 270, 8, orange));
    // purple square = the cube, sucked in from the right between the lowest roller and the bar
    Color8Bit purple = new Color8Bit(160, 90, 255);
    simCubeRoot = mechanism.getRoot("Cube", 0, 0);
    simCubeSides[0] = simCubeRoot.append(new LoggedMechanismLigament2d("Cube0", 0, 0, 5, purple));
    for (int k = 1; k < 4; k++) {
      simCubeSides[k] =
          simCubeSides[k - 1].append(new LoggedMechanismLigament2d("Cube" + k, 0, 90, 5, purple));
    }
  }

  /** Cube is drawn squished to this size, meters. */
  private static final double CUBE_DRAWN_SIZE = 0.12;

  private LoggedMechanismRoot2d simCubeRoot;
  private final LoggedMechanismLigament2d[] simCubeSides = new LoggedMechanismLigament2d[4];

  private synchronized void updateSimPiece() {
    // c key (keyboard joystick on slot 5, button 1) steps through: cone, cube, nothing
    if (DriverStation.isJoystickConnected(5) && DriverStation.getStickButtonPressed(5, 1)) {
      simPiece = (simPiece + 1) % 3;
      simDepthInches = 0.0;
      simCrooked = false;
      simAwayInches = SIM_CONE_PLACED_AWAY_INCHES; // up arrow slides it onto the rollers
    }
    // j key (button 2) puts a crooked cone against the rollers
    if (DriverStation.isJoystickConnected(5) && DriverStation.getStickButtonPressed(5, 2)) {
      simPiece = CONE;
      simDepthInches = 0.0;
      simAwayInches = 0.0;
      simCrooked = true;
    }
    // up / down arrow keys (buttons 3 and 4) slide a cone toward / away from the rollers
    if (DriverStation.isJoystickConnected(5) && simPiece == CONE && simDepthInches <= 0) {
      if (DriverStation.getStickButton(5, 3)) {
        simAwayInches = Math.max(0, simAwayInches - 6.0 * 0.02);
      }
      if (DriverStation.getStickButton(5, 4)) {
        simAwayInches = Math.min(8.0, simAwayInches + 6.0 * 0.02);
      }
    }
    if (simPiece != CONE) {
      simAwayInches = 0;
    }
    double turns = motorSim.getAngularPositionRotations();
    double deltaTurns = turns - simLastRollerTurns;
    simLastRollerTurns = turns;
    if (simAwayInches > 0) {
      deltaTurns = 0; // not touching: the rollers can't move it
    }
    // which way the rollers turn to pull this piece in: the cube goes the opposite way to the cone
    double inDirection = simPiece == CUBE ? -1.0 : 1.0;
    double endDepth = simPiece == CUBE ? SIM_CUBE_END_DEPTH_INCHES : SIM_CONE_END_DEPTH_INCHES;
    // how far the piece moves for one turn of the rollers
    double inchesPerTurn = SIM_INCHES_PER_ROLLER_TURN * (simPiece == CONE ? SIM_CONE_SLIP : 1.0);
    if (simPiece != NONE) {
      simDepthInches += inDirection * deltaTurns * inchesPerTurn;
      if (simDepthInches < -0.5) {
        simPiece = NONE; // pushed back out past the rollers: gone
      }
    }
    // The piece can't go past its stop, and it holds the rollers there with it. So work out how
    // many more turns the rollers have before that happens.
    double stopDepth = simCrooked ? SIM_CROOKED_STUCK_DEPTH_INCHES : endDepth;
    boolean pieceOnRollers = simPiece != NONE && simAwayInches <= 0;
    simStopDirection = pieceOnRollers ? inDirection : 0.0;
    simStopRollerTurns = turns + inDirection * (stopDepth - simDepthInches) / inchesPerTurn;
    double depth = Units.inchesToMeters(simDepthInches - simAwayInches);

    // pretend Limelight: it sees tag 23 on the cone until the cone is a few inches into the rollers
    boolean simSeesTag = simPiece == CONE && simDepthInches < 3.0;
    limelight.getEntry("hb").setDouble(++simLimelightHeartbeat); // counts up while it is alive
    limelight.getEntry("tv").setDouble(simSeesTag ? 1 : 0);
    limelight.getEntry("tid").setDouble(simSeesTag ? ChallengeConstants.CONE_TAG_ID : -1);
    double simTagMeters = Units
        .inchesToMeters(SIM_TAG_DISTANCE_WHEN_TOUCHING_INCHES + simAwayInches - simDepthInches);
    limelight.getEntry("targetpose_cameraspace")
        .setDoubleArray(new double[] {0, 0, simSeesTag ? simTagMeters : 0, 0, 0, 0});
    // The other simple things a Limelight says about a tag. The pretend tag is always dead ahead,
    // so the angles off centre are 0. The area is how much of the picture the tag fills, percent.
    double simTagAreaPercent = simSeesTag
        ? Math.min(100.0,
            100.0 * Math.pow(SIM_TAG_SIZE_METERS / simTagMeters, 2) / SIM_CAMERA_VIEW_AT_ONE_METER)
        : 0.0;
    for (String angle : new String[] {"tx", "ty", "txnc", "tync"}) {
      limelight.getEntry(angle).setDouble(0);
    }
    limelight.getEntry("ta").setDouble(simTagAreaPercent);
    // one entry per tag seen: id, txnc, tync, ta, distance to camera (m), distance to robot (m),
    // ambiguity
    limelight.getEntry("rawfiducials")
        .setDoubleArray(simSeesTag
            ? new double[] {ChallengeConstants.CONE_TAG_ID, 0, 0, simTagAreaPercent, simTagMeters,
                simTagMeters, 0}
            : new double[0]);

    double[] tipCorner = picturePoint(depth, -CONE_TIP_HALF);
    double[] footCorner = picturePoint(depth - CONE_LENGTH, CONE_FOOT_HALF);
    simConeRoot.setPosition(tipCorner[0], tipCorner[1]);
    simFootRoot.setPosition(footCorner[0], footCorner[1]);
    for (int i = 0; i < simConePieces.length; i++) {
      simConePieces[i].setLength(simPiece == CONE ? CONE_PIECE_LENGTHS[i] : 0.0);
      simConePieces[i]
          .setColor(simCrooked ? new Color8Bit(255, 60, 60) : new Color8Bit(255, 150, 20));
    }

    // cube: its left edge starts just right of the lowest roller and moves left as it is pulled in
    double cubeMidY = (CUBE_ROLLER_CENTER[1] + SQUARE_BAR_CENTER[1]) / 2;
    simCubeRoot.setPosition(CUBE_ROLLER_CENTER[0] + 0.02 - depth, cubeMidY - CUBE_DRAWN_SIZE / 2);
    for (LoggedMechanismLigament2d side : simCubeSides) {
      side.setLength(simPiece == CUBE ? CUBE_DRAWN_SIZE : 0.0);
    }

    Logger.recordOutput("EndEffector/Sim/Piece",
        simPiece == CONE ? (simCrooked ? "crooked cone" : "cone")
            : simPiece == CUBE ? "cube" : "none");
    Logger.recordOutput("EndEffector/Sim/GapToEndInches",
        simPiece == NONE ? -1.0 : endDepth - simDepthInches);
  }

  private double simLimelightHeartbeat = 0;

  /** Where the rollers have to stop because the piece is against its stop, in roller turns. */
  private double simStopRollerTurns = 0.0;
  /** Which way they were turning to get there: +1, -1, or 0 when nothing is in the way. */
  private double simStopDirection = 0.0;

  /** -1 if your motor is set to Inverted, +1 if not. Asked once each time the robot is enabled. */
  /** The tag's black square is 6.5 in on each side. */
  private static final double SIM_TAG_SIZE_METERS = Units.inchesToMeters(6.5);
  /**
   * How big an area the pretend camera sees one meter away, square meters. It looks 29.8 degrees to
   * each side and 24.85 degrees up and down.
   */
  private static final double SIM_CAMERA_VIEW_AT_ONE_METER =
      2 * Math.tan(Math.toRadians(29.8)) * 2 * Math.tan(Math.toRadians(24.85));

  private double simMotorDirection = 1.0;
  private boolean simWasEnabled = false;

  /**
   * An inverted TalonFX reports and takes everything backwards compared to the pretend motor here,
   * so find out which way round yours is.
   */
  private synchronized void updateSimDirection() {
    boolean enabled = DriverStation.isEnabled();
    if (enabled && !simWasEnabled) {
      MotorOutputConfigs motorOutput = new MotorOutputConfigs();
      if (motor.getConfigurator().refresh(motorOutput).isOK()) {
        double direction = motorOutput.Inverted == InvertedValue.Clockwise_Positive ? -1.0 : 1.0;
        if (direction != simMotorDirection) {
          // keep the pretend motor where your code thinks it is
          motorSim.setState(-motorSim.getAngularPositionRad(), 0);
          simLastRollerTurns = -simLastRollerTurns;
          simMotorDirection = direction;
          simStopDirection = 0.0; // worked out again on the next line of update()
        }
      }
    }
    simWasEnabled = enabled;
  }

  // The TalonFX works out its own pretend current, and it does that as a Kraken X60. The pretend
  // motor here has to be the same kind, or the two disagree and the current reads wrong.
  private final DCMotorSim motorSim =
      new DCMotorSim(LinearSystemId.createDCMotorSystem(DCMotor.getKrakenX60Foc(1), 0.0001,
          ChallengeConstants.GEAR_RATIO), DCMotor.getKrakenX60Foc(1));

  /**
   * Motor current while the rollers are pulling a piece, amps. Measured on the mentors' end
   * effector with a cone at 1.5 V.
   */
  private static final double SIM_GRIP_CURRENT_AMPS = 13.3;
  /** The volts it takes to push that current through the pretend motor. */
  private static final double SIM_GRIP_DRAG_VOLTS =
      SIM_GRIP_CURRENT_AMPS * DCMotor.getKrakenX60Foc(1).rOhms;

  // The pretend motor is updated much more often than the robot loop. With slow updates the
  // TalonFX thinks the motor is slow to get going, and reports a high current for too long.
  private static final double SIM_MOTOR_STEP_SECONDS = 0.001;
  private final Notifier simMotorTimer = new Notifier(this::stepSimMotor);

  /** Spin the pretend motor for one small step with the volts the TalonFX is putting out. */
  private synchronized void stepSimMotor() {
    var simState = motor.getSimState();
    simState.setSupplyVoltage(12.0);
    double volts = simMotorDirection * simState.getMotorVoltage();
    if (simStopDirection != 0) {
      // a piece is in the rollers and drags on them: some of the volts go into fighting that
      double speed = motorSim.getAngularVelocityRadPerSec();
      if (Math.abs(speed) > 8.0) {
        volts -= Math.signum(speed) * SIM_GRIP_DRAG_VOLTS;
      } else if (Math.abs(volts) > SIM_GRIP_DRAG_VOLTS) {
        volts -= Math.signum(volts) * SIM_GRIP_DRAG_VOLTS;
      } else {
        volts = 0; // too weak to move the piece at all
      }
    }
    motorSim.setInputVoltage(volts);
    motorSim.update(SIM_MOTOR_STEP_SECONDS);
    double turns = motorSim.getAngularPositionRotations();
    if (simStopDirection != 0 && simStopDirection * (turns - simStopRollerTurns) > 0) {
      // the piece is against its stop: it stops the rollers with it, so the current shoots up
      motorSim.setState(Units.rotationsToRadians(simStopRollerTurns), 0);
    }
    // tell the TalonFX where the pretend motor is, so your code reads it like a real one
    simState.setRawRotorPosition(
        simMotorDirection * motorSim.getAngularPositionRotations() * ChallengeConstants.GEAR_RATIO);
    simState.setRotorVelocity(simMotorDirection * motorSim.getAngularVelocityRPM() / 60.0
        * ChallengeConstants.GEAR_RATIO);
  }
}
