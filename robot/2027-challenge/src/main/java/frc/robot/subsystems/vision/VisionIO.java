package frc.robot.subsystems.vision;

import org.littletonrobotics.junction.AutoLog;

public interface VisionIO {

  @AutoLog
  public static class VisionIOInputs {
    public boolean hasTarget = false;
    public int tagId = -1;
    public double[] targetPoseCameraSpace = new double[0];
  }

  public default void updateInputs(VisionIOInputs inputs) {}

}
