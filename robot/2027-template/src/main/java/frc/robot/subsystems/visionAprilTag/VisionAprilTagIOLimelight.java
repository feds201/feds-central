package frc.robot.subsystems.visionAprilTag;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

import org.wpilib.drivers.vision.limelight.Limelight;
import org.wpilib.math.geometry.Pose3d;
import org.wpilib.math.geometry.Rotation2d;

import frc.robot.subsystems.visionAprilTag.VisionAprilTagConstants.RobotAprilTagCameras;

public class VisionAprilTagIOLimelight implements VisionAprilTagIO {

  private final Limelight camera;
  private final Supplier<Rotation2d> rotationSupplier;
  private final RobotAprilTagCameras selection;

  /**
   * Creates a new VisionIOLimelight.
   *
   * @param selection        The configured camera to use for vision processing.
   * @param rotationSupplier Supplier for the current estimated rotation, used for
   *                         MegaTag 2.
   */
  public VisionAprilTagIOLimelight(RobotAprilTagCameras selection, Supplier<Rotation2d> rotationSupplier) {
    camera = new Limelight(
        selection.getName(),
        new Pose3d(selection.getRobotToCamera().getTranslation(), selection.getRobotToCamera().getRotation()));
    this.rotationSupplier = rotationSupplier;
    this.selection = selection;
  }

  @Override
  public void updateInputs(VisionAprilTagIOInputs inputs) {
    // Seed camera type
    inputs.cameraSelection = selection;

    // Update orientation for MegaTag 2
    camera.setRobotOrientation(rotationSupplier.get().getDegrees());

    // Read all unread frames atomically
    var resultsQueue = camera.readResultsQueue();
    inputs.connected = camera.isConnected();

    Set<Integer> tagIds = new HashSet<>();
    List<PoseObservation> poseObservations = new LinkedList<>();
    for (var results : resultsQueue) {
      // Collect fielded tag IDs and single-tag ambiguity
      int fieldedTagCount = 0;
      double singleTagAmbiguity = 0.0;
      for (var fiducial : results.fiducialTargets) {
        if (fiducial.fielded) {
          tagIds.add(fiducial.fiducialId);
          if (fieldedTagCount == 0) {
            singleTagAmbiguity = fiducial.ambiguity;
          }
          fieldedTagCount++;
        }
      }
      if (fieldedTagCount == 0) {
        continue;
      }

      // Compute latency-compensated capture timestamp
      double timestamp = results.receiveTimestampSeconds
          - (results.captureLatencyMillis + results.targetingLatencyMillis) / 1000.0;

      // Add MegaTag 1 observation
      if (!results.robotPoseMT1.equals(Pose3d.ZERO)) {
        poseObservations.add(
            new PoseObservation(
                timestamp,
                results.robotPoseMT1,
                fieldedTagCount == 1 ? singleTagAmbiguity : 0.0,
                fieldedTagCount,
                results.avgTagDistanceMeters,
                PoseObservationType.MEGATAG_1));
      }

      // Add MegaTag 2 observation
      if (!results.robotPoseMT2.equals(Pose3d.ZERO)) {
        poseObservations.add(
            new PoseObservation(
                timestamp,
                results.robotPoseMT2,
                0.0, // Already disambiguated
                fieldedTagCount,
                results.avgTagDistanceMeters,
                PoseObservationType.MEGATAG_2));
      }
    }

    // Save pose observations to inputs object
    inputs.poseObservations = new PoseObservation[poseObservations.size()];
    for (int i = 0; i < poseObservations.size(); i++) {
      inputs.poseObservations[i] = poseObservations.get(i);
    }

    // Save tag IDs to inputs object
    inputs.tagIds = new int[tagIds.size()];
    int i = 0;
    for (int id : tagIds) {
      inputs.tagIds[i++] = id;
    }
  }

}
