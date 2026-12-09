package frc.robot;

/**
 * Facts about the challenge hardware, in one place. The simulator uses these. Your code can use
 * them too, for example {@code ChallengeConstants.GEAR_RATIO}.
 */
public final class ChallengeConstants {
  /** Motor turns per roller turn: 12T pulley on the motor, 30T on the roller. */
  public static final double GEAR_RATIO = 30.0 / 12.0;
  /** Roller diameter, inches. One roller turn moves the roller's surface pi times this far. */
  public static final double ROLLER_DIAMETER_INCHES = 2.0;
  /** The AprilTag taped to the cone. */
  public static final int CONE_TAG_ID = 23;
  /** Name of the Limelight, as set in its own settings page. */
  public static final String LIMELIGHT_NAME = "limelight-three";
  /** CAN ID of the end effector's motor. The simulator only works with a motor at this ID. */
  public static final int MOTOR_CAN_ID = 61;

  private ChallengeConstants() {}
}
