package frc.robot.subsystems.vision;

import edu.wpi.first.networktables.NetworkTable;
import edu.wpi.first.networktables.NetworkTableInstance;
import frc.robot.ChallengeConstants;

/** Reads the Limelight's NetworkTables values. */
public class VisionIOLimelight implements VisionIO {
  private final NetworkTable limelight =
      NetworkTableInstance.getDefault().getTable(ChallengeConstants.LIMELIGHT_NAME);

  @Override
  public void updateInputs(VisionIOInputs inputs) {
    inputs.hasTarget = limelight.getEntry("tv").getDouble(0) == 1;
    inputs.tagId = (int) limelight.getEntry("tid").getDouble(-1);
    inputs.targetPoseCameraSpace =
        limelight.getEntry("targetpose_cameraspace").getDoubleArray(new double[0]);
  }
}
