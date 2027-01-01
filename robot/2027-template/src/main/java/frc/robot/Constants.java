// Copyright (c) 2021-2026 Littleton Robotics
// http://github.com/Mechanical-Advantage
//
// Use of this source code is governed by a BSD license
// that can be found in the AdvantageKit-License.md file
// at the root directory of this project.

package frc.robot;

import org.wpilib.framework.RobotBase;

/**
 * This class defines the runtime mode used by AdvantageKit. The mode is always "real" when running
 * on a real robot. Change the value of "simMode" to switch between "sim" (physics sim) and "replay"
 * (log replay from a file).
 */
public final class Constants {
  public static final Mode simMode = Mode.valueOf(System.getProperty("simMode", "SIM"));
  public static final Mode currentMode = RobotBase.isReal() ? Mode.REAL : simMode;

  public static enum Mode {
    /** Running on a real robot. */
    REAL,

    /** Running a physics simulator. */
    SIM,

    /** Replaying from a log file. */
    REPLAY
  }

  public static class USBLoggingConstants {
    final static long STORAGE_PER_MATCH_BYTES = 100_000_000L; // confirmed we use ~100MB/match for
                                                              // logs!
    final static long STORAGE_ACCEPTABLE_BYTES = 4 * STORAGE_PER_MATCH_BYTES;
    static java.io.File usb = new java.io.File("/u/");
  }

   public static class PIDToPoseConstants {
    public static final double xP = 0.0;
    public static final double xI = 0.0;
    public static final double xD = 0.0;
    public static final double yP = 0.0;
    public static final double yI = 0.0;
    public static final double yD = 0.0;
    public static final double rotP = 0.0;
    public static final double rotI = 0.0;
    public static final double rotD = 0.0;
  }
}
