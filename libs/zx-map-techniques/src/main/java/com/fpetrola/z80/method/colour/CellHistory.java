package com.fpetrola.z80.method.colour;

import java.util.NavigableMap;
import java.util.TreeMap;

/** The value a memory cell held on each frame it was seen. */
public final class CellHistory {
  private final NavigableMap<Integer, Integer> values = new TreeMap<>();

  public void at(int frame, int value) {
    values.put(frame, value);
  }

  public Integer valueAt(int frame) {
    return values.get(frame);
  }

  /** Did it hold a new value on this frame, compared with the frame before? */
  boolean changedAt(int frame) {
    Integer now = values.get(frame), before = values.get(frame - 1);
    return now != null && before != null && !now.equals(before);
  }

  /** Frames where this cell took a new value that the other took only on the next frame: this one is the source. */
  int leads(CellHistory other) {
    int count = 0;
    for (int frame : values.keySet()) {
      Integer mine = values.get(frame), theirsNow = other.valueAt(frame), theirsNext = other.valueAt(frame + 1);
      if (changedAt(frame) && theirsNow != null && !theirsNow.equals(mine) && mine.equals(theirsNext)) count++;
    }
    return count;
  }

  /**
   * Steps of the box where this cell did not go along: it changed while the box stood, or it moved against the
   * way it moves on most steps (on whichever axis, either sense, it follows best). Values are compared as plain
   * numbers: a byte wrapping 255 to 0 reads as a step backwards and counts as one break.
   */
  int breaksWith(Track track) {
    return breaksWith(track, 0);
  }

  /** The same, a step of at most {@code jitter} pixels on an axis taken as none on it. */
  int breaksWith(Track track, int jitter) {
    int[] steps = {0}, still = {0};
    int[][] along = new int[2][2];
    track.eachStep((from, to, step) -> {
      Integer before = values.get(from), after = values.get(to);
      if (before == null || after == null) return;
      int delta = Integer.signum(after - before);
      steps[0]++;
      int dx = Math.abs(step.dx()) <= jitter ? 0 : step.dx(), dy = Math.abs(step.dy()) <= jitter ? 0 : step.dy();
      if (dx == 0 && dy == 0) {
        if (delta != 0) still[0]++;
        return;
      }
      int[] axes = {Integer.signum(dx), Integer.signum(dy)};
      for (int axis = 0; axis < 2; axis++) {
        if (delta == axes[axis]) along[axis][0]++;
        if (delta == -axes[axis]) along[axis][1]++;
        if (delta == 0 && axes[axis] == 0) { along[axis][0]++; along[axis][1]++; }
      }
    });
    int best = 0;
    for (int[] axis : along) best = Math.max(best, Math.max(axis[0], axis[1]));
    return steps[0] - best;
  }
}
