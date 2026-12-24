package frc.robot;

import org.wpilib.smartdashboard.Mechanism2d;
import org.wpilib.telemetry.Telemetry;
import org.wpilib.tunable.Tunable;
import org.wpilib.tunable.Selectable;
import org.wpilib.util.Color8Bit;

/**
 * Tells the dashboard whether the cone is stuck.
 *
 * <p>
 * Call {@code JamIndicator.setJammed(true)} when your code decides the cone is stuck, and
 * {@code JamIndicator.setJammed(false)} when it no longer is. Every group uses this same call, so
 * one dashboard works with everyone's code. Don't change what it publishes.
 */
public final class JamIndicator {
  private static final Color8Bit JAMMED_COLOR = new Color8Bit(230, 30, 30); // red
  private static final Color8Bit NOT_JAMMED_COLOR = new Color8Bit(30, 30, 30); // dark gray

  /** An empty picture that is only there for its background color: it turns red when jammed. */
  private static final Mechanism2d light = new Mechanism2d(1, 1);

  static {
    Telemetry.log("JammedLight", light);
  }

  private JamIndicator() {}

  public static void setJammed(boolean jammed) {
    Telemetry.log("Jammed", jammed);
    light.setBackgroundColor(jammed ? JAMMED_COLOR : NOT_JAMMED_COLOR);
  }
}
