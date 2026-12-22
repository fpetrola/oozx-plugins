package com.fpetrola.z80.method.colour;

/** How many steps of a track went the way the keys said, of all the steps it took. */
public final class Agreement {
  /**
   * How sure the weight by steps is (the z of the normal, about 95%): the share agreed is taken as the lowest it may be with this
   * many steps (Wilson's lower bound), so a tag that barely moves, right in 10 of 11 steps (Saboteur from frame 1500, 0.62), loses
   * to the player's 85 of 100 (0.77); with as many steps it is the share again.
   */
  private static final double SURE = 1.96;
  private int agreed, steps;

  void count(boolean agrees) {
    steps++;
    if (agrees) agreed++;
  }

  public double ratio() {
    return steps == 0 ? 0 : (double) agreed / steps;
  }

  public int steps() {
    return steps;
  }

  /** the share agreed weighed by how many steps: the lowest it may be with these few (Wilson's lower bound, {@link #SURE}). */
  double weighed() {
    if (steps == 0) return 0;
    double p = ratio(), z2 = SURE * SURE;
    return (p + z2 / (2 * steps) - SURE * Math.sqrt(p * (1 - p) / steps + z2 / (4.0 * steps * steps))) / (1 + z2 / steps);
  }

  boolean beats(Agreement other) {
    return other == null || weighed() > other.weighed() || weighed() == other.weighed() && steps > other.steps;
  }

  public String toString() {
    return String.format("%.2f of %d", ratio(), steps);
  }
}
