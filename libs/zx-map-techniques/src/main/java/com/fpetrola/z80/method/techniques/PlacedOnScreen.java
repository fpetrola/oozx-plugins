/*
 *
 *  * Copyright (c) 2023-2026 Fernando Damian Petrola
 *  *
 *  * Licensed under the Apache License, Version 2.0 (the "License");
 *  * you may not use this file except in compliance with the License.
 *  * You may obtain a copy of the License at
 *  *
 *  *      http://www.apache.org/licenses/LICENSE-2.0
 *  *
 *  * Unless required by applicable law or agreed to in writing, software
 *  * distributed under the License is distributed on an "AS IS" BASIS,
 *  * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  * See the License for the specific language governing permissions and
 *  * limitations under the License.
 *
 */
package com.fpetrola.z80.method.techniques;

import com.fpetrola.z80.method.Blackboard;
import com.fpetrola.z80.method.Capture;
import com.fpetrola.z80.method.Decl;
import com.fpetrola.z80.method.Fact;
import com.fpetrola.z80.method.Proof;
import com.fpetrola.z80.method.Technique;
import com.fpetrola.z80.method.Trace;
import com.fpetrola.z80.method.Trace.Placed;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * WHERE THE KEYS' DRAWING GOES: the screen writes put where a cell the keys move says are the
 * drawing of what they move -with whatever is put back around it, which moves with it-. A cell those
 * writes are put by PLACES the drawing on an axis when the drawing moves with it: taking a times its
 * value from the edge of every write leaves them all within what the drawing spans in one frame,
 * while the cell itself goes further than that. a is a power of two or its inverse, on the value or
 * on its low five bits (the column of a packed screen pointer); the first that holds is said. A
 * placer made of another placer of the same axis -the row a game keeps apart- is left to the other.
 */
public final class PlacedOnScreen implements Technique {
  private static final int[][] SLOPES = {{1, 1}, {-1, 1}, {2, 1}, {-2, 1}, {4, 1}, {-4, 1}, {8, 1}, {-8, 1},
      {1, 2}, {-1, 2}, {1, 4}, {-1, 4}, {1, 8}, {-1, 8}};
  private static final Decl DECL = Decl.phase(8)
      .name("placed on screen")
      .says("a cell such that the drawing of a cell the keys move, less a times its value, stays within what the"
          + " drawing spans in one frame while the cell goes further, places that drawing on that axis")
      .witness("dd", "C873 gives the column of Dan's drawing and C872 its row")
      .frozenIn("PlacedOnScreenTest");

  public Decl decl() {
    return DECL;
  }

  public Result run(Capture capture, Blackboard board) {
    Trace t = capture == null ? null : capture.trace();
    if (t == null || t.placements().isEmpty())
      return Result.noData("the trace did not follow what places the screen writes");
    TreeSet<Integer> moved = new TreeSet<>();
    board.ofType("moved_by_key").forEach(f -> moved.add(f.lo()));
    List<Fact> facts = new ArrayList<>();
    Map<String, Object> data = new LinkedHashMap<>();
    StringBuilder report = new StringBuilder("===== PLACED ON SCREEN =====\n");
    for (int drawn : moved) {
      List<Placed> drawing = t.placements().stream().filter(p -> indexOf(p, drawn) >= 0).toList();
      if (drawing.isEmpty())
        continue;
      report.append(String.format("  the drawing of %04X: %d screen writes, %d wide and %d high at most in a frame%n", drawn,
          drawing.size(), span(drawing, 0), span(drawing, 1)));
      TreeSet<Integer> cells = new TreeSet<>();
      drawing.forEach(p -> { for (int c : p.cells()) cells.add(c); });
      for (int axis = 0; axis < 2; axis++) {
        Map<Integer, String> placers = new TreeMap<>();
        for (int cell : cells) {
          String relation = relation(drawing, cell, axis);
          if (relation != null)
            placers.put(cell, relation);
        }
        for (Map.Entry<Integer, String> placer : placers.entrySet()) {
          int cell = placer.getKey();
          String relation = placer.getValue();
          if (Arrays.stream(t.madeOf().getOrDefault(cell, new int[0])).anyMatch(from -> from != cell && placers.containsKey(from)))
            continue;
          String said = String.format("%04X places the drawing of %04X: %s", cell, drawn, relation);
          facts.add(Fact.of(8, DECL.name(), "placed_by", cell + ":" + (axis == 0 ? "x" : "y") + "@" + drawn, cell, cell,
              Proof.proven(said).with("relation", relation).with("drawing", drawn).with("axis", axis == 0 ? "x" : "y")));
          data.put(cell + ":" + axis + "@" + drawn, said);
          report.append("  ").append(said).append('\n');
        }
      }
    }
    return Result.of(facts, data, report.toString());
  }

  private static boolean contains(int[] cells, int cell) {
    for (int c : cells)
      if (c == cell)
        return true;
    return false;
  }

  private static int indexOf(Placed p, int cell) {
    for (int i = 0; i < p.cells().length; i++)
      if (p.cells()[i] == cell)
        return i;
    return -1;
  }

  /** the most the drawing spans on the axis within one frame. */
  static int span(List<Placed> drawing, int axis) {
    Map<Integer, int[]> frames = new HashMap<>();
    for (Placed p : drawing) {
      int e = edge(p.address(), axis);
      int[] range = frames.computeIfAbsent(p.frame(), f -> new int[]{e, e});
      range[0] = Math.min(range[0], e);
      range[1] = Math.max(range[1], e);
    }
    return frames.values().stream().mapToInt(r -> r[1] - r[0]).max().orElse(0);
  }

  /** how the drawing moves with the cell on the axis, or null when it does not. */
  static String relation(List<Placed> drawing, int cell, int axis) {
    int span = span(drawing, axis);
    for (boolean column : new boolean[]{false, true})
      for (int[] slope : SLOPES) {
        long low = Long.MAX_VALUE, high = Long.MIN_VALUE;
        int least = Integer.MAX_VALUE, most = Integer.MIN_VALUE;
        for (Placed p : drawing) {
          int at = indexOf(p, cell);
          if (at < 0)
            continue;
          int v = column ? p.values()[at] & 31 : p.values()[at];
          long offset = (long) edge(p.address(), axis) * slope[1] - (long) slope[0] * v;
          low = Math.min(low, offset);
          high = Math.max(high, offset);
          least = Math.min(least, v);
          most = Math.max(most, v);
        }
        boolean movesWithIt = high - low <= (long) span * slope[1];
        boolean goesFurther = (long) (most - least) * Math.abs(slope[0]) > (long) span * slope[1];
        if (low <= high && movesWithIt && goesFurther)
          return (axis == 0 ? "x" : "y") + " = " + (slope[1] == 1 ? "" + slope[0] : slope[0] + "/" + slope[1]) + " * "
              + (column ? "(v & 31)" : "v");
      }
    return null;
  }

  /** the column (x) or the pixel row (y) of a screen address, bitmap or attributes. */
  static int edge(int address, int axis) {
    if (axis == 0)
      return address & 31;
    if (address >= 0x5800)
      return (address - 0x5800 >> 5) * 8;
    return (address >> 8 & 7) | (address >> 2 & 0x38) | (address >> 5 & 0xC0);
  }
}
