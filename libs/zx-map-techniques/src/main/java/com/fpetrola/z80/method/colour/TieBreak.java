package com.fpetrola.z80.method.colour;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.ToIntFunction;

/**
 * AMONG CELLS THAT FIT THE PLAYER'S BOX EQUALLY, PICK THE ORIGINAL, NEVER BY HOW WELL THEY FIT. In order:
 * (1) the cell the keys write (KeyFlow's answer, given from outside: keys pick between original and copy);
 * (2) the one that changes first, as the source precedes its copy by a frame;
 * (3) the one that never stops following the box, as a shared work copy holds enemies on some frames.
 * Still tied, the first one given wins, so the choice is the same every time.
 */
public final class TieBreak {
  /** A step of the box of at most this many pixels on an axis is no step on it: a sprite animated bobs, the player does not move. */
  private final int jitter;

  public TieBreak() {
    this(0);
  }

  public TieBreak(int jitter) {
    this.jitter = jitter;
  }

  public <T> T choose(Map<T, CellHistory> cells, Track box, Set<T> keyWritten) {
    List<T> left = new ArrayList<>(cells.keySet());
    if (left.stream().anyMatch(keyWritten::contains)) left.removeIf(cell -> !keyWritten.contains(cell));
    List<T> rivals = left;
    left = best(left, cell -> lead(cell, rivals, cells));
    left = best(left, cell -> -cells.get(cell).breaksWith(box, jitter));
    return left.get(0);
  }

  /** Net lead of a cell over the rivals still in the running, not over the cells the keys already ruled out. */
  private <T> int lead(T cell, List<T> rivals, Map<T, CellHistory> cells) {
    CellHistory mine = cells.get(cell);
    int lead = 0;
    for (T rival : rivals)
      if (!rival.equals(cell)) lead += mine.leads(cells.get(rival)) - cells.get(rival).leads(mine);
    return lead;
  }

  private <T> List<T> best(List<T> cells, ToIntFunction<T> score) {
    int top = cells.stream().mapToInt(score).max().orElseThrow();
    List<T> kept = new ArrayList<>(cells);
    kept.removeIf(cell -> score.applyAsInt(cell) != top);
    return kept;
  }
}
