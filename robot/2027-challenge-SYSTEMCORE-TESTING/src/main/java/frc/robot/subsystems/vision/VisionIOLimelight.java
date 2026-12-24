package frc.robot.subsystems.vision;

import org.wpilib.drivers.vision.limelight.Limelight;

/** Reads the Limelight's NetworkTables values. */
public class VisionIOLimelight implements VisionIO {
  private final Limelight limelight = new Limelight(Limelight.SYSTEMCORE_USB0);

  @Override
  public void updateInputs(VisionIOInputs inputs) {
    inputs.hasTarget = limelight.getLatestResults().valid;
    inputs.tagId = (int) limelight.getLatestResults().getPrimaryTagId();
    inputs.targetDistanceMeters = limelight.getLatestResults().targetDistanceMeters;
  }
}
