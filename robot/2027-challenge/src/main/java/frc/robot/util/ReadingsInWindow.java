package frc.robot.util;

import java.util.Arrays;
import org.littletonrobotics.junction.networktables.LoggedNetworkNumber;

/**
 * Remembers whether each of the most recent readings was true, and triggers when enough of them
 * were. For example: 16 of the last 20 current readings at or above the stall current.
 */
public class ReadingsInWindow {
  // true readings needed to trigger; tunable at /Tuning/ReadingsInWindow/ReadingsNeeded
  private static final LoggedNetworkNumber kReadingsNeeded =
      new LoggedNetworkNumber("/Tuning/ReadingsInWindow/ReadingsNeeded", 16);
  // out of this many most recent readings; not tunable, since it sets the buffer's size
  private static final int kWindowReadings = 20;

  private final boolean[] readings = new boolean[kWindowReadings];
  private int nextIndex = 0;

  /** Adds the newest reading, replacing the oldest once the window is full. */
  public void add(boolean reading) {
    readings[nextIndex] = reading;
    nextIndex = (nextIndex + 1) % kWindowReadings;
  }

  /**
   * True when at least kReadingsNeeded of the last kWindowReadings readings were true. A tuned
   * kReadingsNeeded above the window size counts as the window size, so it can still trigger.
   */
  public boolean isTriggered() {
    int trueReadings = 0;
    for (boolean reading : readings) {
      if (reading)
        trueReadings++;
    }
    return trueReadings >= Math.min(kReadingsNeeded.get(), kWindowReadings);
  }

  /** Forgets every reading. */
  public void reset() {
    Arrays.fill(readings, false);
    nextIndex = 0;
  }
}
