package com.fpetrola.z80.method.colour;

/** How many steps of a track went the way the keys said, of all the steps it took. */
public final class Agreement {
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

  boolean beats(Agreement other) {
    return other == null || ratio() > other.ratio() || ratio() == other.ratio() && steps > other.steps;
  }

  public String toString() {
    return String.format("%.2f of %d", ratio(), steps);
  }
}
