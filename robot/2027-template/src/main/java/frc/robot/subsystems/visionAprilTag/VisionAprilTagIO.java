// Adapted from Advantagekit 2027 VisionTemplate
package frc.robot.subsystems.visionAprilTag;

import org.littletonrobotics.junction.AutoLog;
import org.littletonrobotics.junction.GenerateBlank;
import org.wpilib.math.geometry.Pose3d;

import frc.robot.subsystems.visionAprilTag.VisionAprilTagConstants.RobotAprilTagCameras;

@GenerateBlank
public interface VisionAprilTagIO {

    @AutoLog
    public static class VisionAprilTagIOInputs {
        public RobotAprilTagCameras cameraSelection = RobotAprilTagCameras.NONE;
        public boolean connected = false;
        public PoseObservation[] poseObservations = new PoseObservation[0];
        public int[] tagIds = new int[0];
    }

    public static record PoseObservation(
            double timestamp,
            Pose3d pose,
            double ambiguity,
            int tagCount,
            double averageTagDistance,
            PoseObservationType type) {}

    public static enum PoseObservationType {
        MEGATAG_1,
        MEGATAG_2,
        PHOTONVISION
    }

    public void updateInputs(VisionAprilTagIOInputs inputs);
}
