package frc.robot.subsystems.visionAprilTag;

import org.wpilib.fields.Fields;

import org.wpilib.drivers.vision.limelight.Limelight;
import org.wpilib.fields.Field;
import org.wpilib.math.geometry.Rotation3d;
import org.wpilib.math.geometry.Transform3d;

public class VisionAprilTagConstants {
    // Field layout (defaults to the Center/Red coordinate system)
    // See here for details:
    // https://docs.advantagescope.org/more-features/coordinate-systems#center-red
    public static Field field = Field.loadField(Fields.DEFAULT_FIELD);

    // Enum for cameras on the robot
    public static enum RobotAprilTagCameras {
        NONE("NONE", 1.0, new Transform3d()),
        FRONT_LEFT(Limelight.SYSTEMCORE_USB0, 1.0, robotToFrontLeft),
        FRONT_RIGHT(Limelight.SYSTEMCORE_USB1, 1.0, robotToFrontRight);

        private final String name;
        private final double stdDevFactor;
        private final Transform3d robotToCamera;

        RobotAprilTagCameras(String name, double stdDevFactor, Transform3d robotToCamera) {
            this.name = name;
            this.stdDevFactor = stdDevFactor;
            this.robotToCamera = robotToCamera;
        }

        public String getName() {
            return name;
        }

        public double getStdDevFactor() {
            return stdDevFactor;
        }

        public Transform3d getRobotToCamera() {
            return robotToCamera;
        }
    }

    // Robot to camera transforms
    public static Transform3d robotToFrontLeft = new Transform3d(0.2, 0.0, 0.2, new Rotation3d(0.0, -0.4, Math.PI));
    public static Transform3d robotToFrontRight = new Transform3d(-0.2, 0.0, 0.2, new Rotation3d(0.0, -0.4, Math.PI));

    // Basic filtering thresholds
    public static double maxAmbiguity = 0.3;
    public static double maxZError = 0.75;

    // Standard deviation baselines, for 1 meter distance and 1 tag
    // (Adjusted automatically based on distance and # of tags)
    public static double linearStdDevBaseline = 0.02; // Meters
    public static double angularStdDevBaseline = 0.06; // Radians

    // Multipliers to apply for MegaTag 2 observations
    public static double linearStdDevMegatag2Factor = 0.5; // More stable than full 3D solve
    public static double angularStdDevMegatag2Factor = Double.POSITIVE_INFINITY; // No rotation data available
}
