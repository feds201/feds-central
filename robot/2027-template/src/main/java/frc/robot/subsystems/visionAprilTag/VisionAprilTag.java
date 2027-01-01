// Copyright (c) 2021-2026 Littleton Robotics
// http://github.com/Mechanical-Advantage
//
// Use of this source code is governed by a BSD license
// that can be found in the AdvantageKit-License.md file
// at the root directory of this project.

package frc.robot.subsystems.visionAprilTag;

import static frc.robot.subsystems.visionAprilTag.VisionAprilTagConstants.*;

import java.util.LinkedList;
import java.util.List;
import java.util.function.Supplier;
import org.littletonrobotics.junction.Logger;
import org.wpilib.command2.SubsystemBase;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Pose3d;
import org.wpilib.math.linalg.Matrix;
import org.wpilib.math.linalg.VecBuilder;
import org.wpilib.math.numbers.N1;
import org.wpilib.math.numbers.N3;
import org.wpilib.util.Alert;

import frc.robot.subsystems.visionAprilTag.VisionAprilTagConstants.RobotAprilTagCameras;
import frc.robot.subsystems.visionAprilTag.VisionAprilTagIO.PoseObservationType;

public class VisionAprilTag extends SubsystemBase {

    public enum ActiveCameras {
        FRONT_LEFT,
        FRONT_RIGHT,
        BOTH,
        NONE
    }

    private final VisionConsumer consumer;
    private final Supplier<Pose2d> poseSupplier;
    private final VisionAprilTagIO frontLeftIO;
    private final VisionAprilTagIO frontRightIO;

    private final VisionAprilTagIOInputsAutoLogged frontLeftInputs = new VisionAprilTagIOInputsAutoLogged();
    private final VisionAprilTagIOInputsAutoLogged frontRightInputs = new VisionAprilTagIOInputsAutoLogged();

    private List<PendingVisionObservation> pendingVisionObservations = new LinkedList<>();
    private ActiveCameras activeCameras = ActiveCameras.BOTH;

    private final Alert frontLeftDisconnectedAlert = new Alert("Vision camera FRONT_LEFT is disconnected.",
            Alert.Level.MEDIUM);
    private final Alert frontRightDisconnectedAlert = new Alert("Vision camera FRONT_RIGHT is disconnected.",
            Alert.Level.MEDIUM);

    public VisionAprilTag(VisionConsumer consumer, Supplier<Pose2d> poseSupplier, VisionAprilTagIO frontLeftIO,
            VisionAprilTagIO frontRightIO) {
        this.consumer = consumer;
        this.poseSupplier = poseSupplier;
        this.frontLeftIO = frontLeftIO;
        this.frontRightIO = frontRightIO;
    }

    @Override
    public void periodic() {
        frontLeftIO.updateInputs(frontLeftInputs);
        frontRightIO.updateInputs(frontRightInputs);
        Logger.processInputs("Vision/ApriltagCameras0", frontLeftInputs);
        Logger.processInputs("Vision/ApriltagCameras1", frontRightInputs);

        // Initialize logging values
        List<Pose3d> allTagPoses = new LinkedList<>();
        List<Pose3d> allRobotPoses = new LinkedList<>();
        List<Pose3d> allRobotPosesAccepted = new LinkedList<>();
        List<Pose3d> allRobotPosesRejected = new LinkedList<>();

        // Update alerts
        frontLeftDisconnectedAlert.set(!frontLeftInputs.connected);
        frontRightDisconnectedAlert.set(!frontRightInputs.connected);

        // Interpret camera observations
        interpretCamera(frontLeftInputs, allTagPoses, allRobotPoses, allRobotPosesAccepted, allRobotPosesRejected);
        interpretCamera(frontRightInputs, allTagPoses, allRobotPoses, allRobotPosesAccepted, allRobotPosesRejected);

        // Remove any pending observations that are not from the active cameras
        switch (activeCameras) {
            case FRONT_LEFT:
                pendingVisionObservations.removeIf(obs -> obs.camera() != RobotAprilTagCameras.FRONT_LEFT);
                break;
            case FRONT_RIGHT:
                pendingVisionObservations.removeIf(obs -> obs.camera() != RobotAprilTagCameras.FRONT_RIGHT);
                break;
            case NONE:
                pendingVisionObservations.clear();
                break;
            default:
                break;
        }

        // Send remaining pending observations to consumer
            for (var observation : pendingVisionObservations) {
                consumer.accept(
                        observation.visionRobotPoseMeters,
                        observation.timestampSeconds,
                        observation.visionMeasurementStdDevs);
            }
            pendingVisionObservations.clear();

        // Log summary data
        Logger.recordOutput("Vision/Summary/TagPoses", allTagPoses.toArray(new Pose3d[0]));
        Logger.recordOutput("Vision/Summary/RobotPoses", allRobotPoses.toArray(new Pose3d[0]));
        Logger.recordOutput(
                "Vision/Summary/RobotPosesAccepted", allRobotPosesAccepted.toArray(new Pose3d[0]));
        Logger.recordOutput(
                "Vision/Summary/RobotPosesRejected", allRobotPosesRejected.toArray(new Pose3d[0]));
    }

    /**
     * Interprets the observations from a single camera. This includes filtering out
     * invalid observations,
     * calculating standard deviations, and sending valid observations to the
     * pending list for processing.
     * 
     * @param inputs                The inputs from the camera.
     * @param allTagPoses           The list of all tag poses.
     * @param allRobotPoses         The list of all robot poses.
     * @param allRobotPosesAccepted The list of all accepted robot poses.
     * @param allRobotPosesRejected The list of all rejected robot poses.
     */
    private void interpretCamera(VisionAprilTagIOInputsAutoLogged inputs, List<Pose3d> allTagPoses,
            List<Pose3d> allRobotPoses, List<Pose3d> allRobotPosesAccepted, List<Pose3d> allRobotPosesRejected) {
        // Initialize logging values
        List<Pose3d> tagPoses = new LinkedList<>();
        List<Pose3d> robotPoses = new LinkedList<>();
        List<Pose3d> robotPosesAccepted = new LinkedList<>();
        List<Pose3d> robotPosesRejected = new LinkedList<>();

        // Add tag poses
        for (int tagID : inputs.tagIds) {
            var tagPose = VisionAprilTagConstants.field.getTagPose(tagID);
            if (tagPose.isPresent()) {
                tagPoses.add(tagPose.get());
            }
        }

        // Loop over pose observations
        for (var observation : inputs.poseObservations) {
            // Check whether to reject pose
            boolean rejectPose = observation.tagCount() == 0 // Must have at least one tag
                    || (observation.tagCount() == 1
                            && observation.ambiguity() > maxAmbiguity) // Cannot be high ambiguity
                    || Math.abs(observation.pose().getZ()) > maxZError // Must have realistic Z coordinate
                    // Must be within the field boundaries
                    || Math.abs(observation.pose().getX()) > field.length / 2.0
                    || Math.abs(observation.pose().getY()) > field.width / 2.0;

            // Add pose to log
            robotPoses.add(observation.pose());
            if (rejectPose) {
                robotPosesRejected.add(observation.pose());
            } else {
                robotPosesAccepted.add(observation.pose());
            }

            // Skip if rejected
            if (rejectPose) {
                continue;
            }

            // Calculate standard deviations
            double stdDevFactor = Math.pow(observation.averageTagDistance(), 2.0) / observation.tagCount();
            double linearStdDev = linearStdDevBaseline * stdDevFactor;
            double angularStdDev = angularStdDevBaseline * stdDevFactor;
            if (observation.type() == PoseObservationType.MEGATAG_2) {
                linearStdDev *= linearStdDevMegatag2Factor;
                angularStdDev *= angularStdDevMegatag2Factor;
            }
            linearStdDev *= inputs.cameraSelection.getStdDevFactor();
            angularStdDev *= inputs.cameraSelection.getStdDevFactor();

            // Send vision observation for pending processing
            pendingVisionObservations.add(new PendingVisionObservation(
                    observation.pose().toPose2d(),
                    observation.timestamp(),
                    VecBuilder.fill(linearStdDev, linearStdDev, angularStdDev),
                    inputs.cameraSelection));
        }

        // Log camera metadata
        Logger.recordOutput(
                "Vision/ApriltagCameras" + inputs.cameraSelection.name() + "/CameraPose",
                new Pose3d(poseSupplier.get()).transformBy(inputs.cameraSelection.getRobotToCamera()));
        Logger.recordOutput(
                "Vision/ApriltagCameras" + inputs.cameraSelection.name() + "/TagPoses",
                tagPoses.toArray(new Pose3d[0]));
        Logger.recordOutput(
                "Vision/ApriltagCameras" + inputs.cameraSelection.name() + "/RobotPoses",
                robotPoses.toArray(new Pose3d[0]));
        Logger.recordOutput(
                "Vision/ApriltagCameras" + inputs.cameraSelection.name() + "/RobotPosesAccepted",
                robotPosesAccepted.toArray(new Pose3d[0]));
        Logger.recordOutput(
                "Vision/ApriltagCameras" + inputs.cameraSelection.name() + "/RobotPosesRejected",
                robotPosesRejected.toArray(new Pose3d[0]));

        allTagPoses.addAll(tagPoses);
        allRobotPoses.addAll(robotPoses);
        allRobotPosesAccepted.addAll(robotPosesAccepted);
        allRobotPosesRejected.addAll(robotPosesRejected);
    }

    /**
     * Sets the active cameras for vision processing. Observations from inactive
     * cameras will be ignored.
     * 
     * @param activeCameras The active cameras to use for vision processing.
     */
    public void setActiveCameras(ActiveCameras activeCameras) {
        this.activeCameras = activeCameras;
    }

    @FunctionalInterface
    public static interface VisionConsumer {
        public void accept(
                Pose2d visionRobotPoseMeters,
                double timestampSeconds,
                Matrix<N3, N1> visionMeasurementStdDevs);
    }

    private final record PendingVisionObservation(
            Pose2d visionRobotPoseMeters, double timestampSeconds, Matrix<N3, N1> visionMeasurementStdDevs,
            RobotAprilTagCameras camera) {
    }
}
