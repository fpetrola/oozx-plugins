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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * WHERE THE KEYS' DRAWING GOES: the screen writes made of a cell the keys move are the drawing of
 * what they move. Grouped by frame and by the values of the cells they were made of -an erase and a
 * redraw in one frame are two groups-, each group is a box on the screen. A cell of those writes
 * PLACES the drawing on an axis when its value gives the box's edge on that axis, exactly, in every
 * group: edge = a * v + b, with a a power of two or its inverse, v the value or its low five bits
 * (the column of a packed screen pointer). One group that does not fit refutes it.
 */
public final class PlacedOnScreen implements Technique {
  private static final int[][] SLOPES = {{1, 1}, {-1, 1}, {2, 1}, {-2, 1}, {4, 1}, {-4, 1}, {8, 1}, {-8, 1},
      {1, 2}, {-1, 2}, {1, 4}, {-1, 4}, {1, 8}, {-1, 8}};
  private static final Decl DECL = Decl.phase(8)
      .name("placed on screen")
      .says("a cell whose value gives exactly, in every frame, an edge of the box of the screen writes made of"
          + " a cell the keys move places that drawing on that axis")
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
      TreeSet<Integer> cells = new TreeSet<>();
      drawing.forEach(p -> { for (int c : p.cells()) cells.add(c); });
      for (int cell : cells)
        for (int axis = 0; axis < 2; axis++) {
          String relation = relation(drawing, drawn, cell, axis);
          if (relation == null)
            continue;
          String said = String.format("%04X places the drawing of %04X: %s", cell, drawn, relation);
          facts.add(Fact.of(8, DECL.name(), "placed_by", cell + ":" + (axis == 0 ? "x" : "y") + "@" + drawn, cell, cell,
              Proof.proven(said).with("relation", relation).with("drawing", drawn).with("axis", axis == 0 ? "x" : "y")));
          data.put(cell + ":" + axis + "@" + drawn, said);
          report.append("  ").append(said).append('\n');
        }
    }
    return Result.of(facts, data, report.toString());
  }

  private static int indexOf(Placed p, int cell) {
    for (int i = 0; i < p.cells().length; i++)
      if (p.cells()[i] == cell)
        return i;
    return -1;
  }

  /** the exact relation between the cell's value and the drawing's edge on the axis, or null. */
  static String relation(List<Placed> drawing, int drawn, int cell, int axis) {
    Map<String, int[]> groups = new TreeMap<>();
    for (Placed p : drawing) {
      int at = indexOf(p, cell);
      if (at < 0)
        continue;
      int v = p.values()[at];
      int[] box = groups.computeIfAbsent(p.frame() + ":" + p.values()[indexOf(p, drawn)] + ":" + v,
          k -> new int[]{v, Integer.MAX_VALUE});
      box[1] = Math.min(box[1], edge(p.address(), axis));
    }
    for (boolean column : new boolean[]{false, true}) {
      TreeSet<Integer> values = new TreeSet<>();
      groups.values().forEach(g -> values.add(column ? g[0] & 31 : g[0]));
      if (values.size() < 2)
        continue;
      for (int[] slope : SLOPES) {
        int[] first = groups.values().iterator().next();
        int b = first[1] * slope[1] - slope[0] * (column ? first[0] & 31 : first[0]);
        boolean fits = groups.values().stream()
            .allMatch(g -> g[1] * slope[1] == slope[0] * (column ? g[0] & 31 : g[0]) + b);
        if (fits)
          return (axis == 0 ? "x" : "y") + " = " + (slope[1] == 1 ? "" + slope[0] : slope[0] + "/" + slope[1]) + " * "
              + (column ? "(v & 31)" : "v") + " + " + (slope[1] == 1 ? "" + b : b + "/" + slope[1]);
      }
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
