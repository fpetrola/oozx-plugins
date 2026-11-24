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
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * WHERE THE KEYS' DRAWING GOES: the screen writes put where a cell the keys move says are the
 * drawing of what they move. A cell of those writes PLACES the drawing on an axis when, between two
 * drawings in which only it and what is made of it changed, the drawing's edge moved exactly a times
 * what the cell moved, the same a in every such pair: a power of two or its inverse, on the value or
 * on its low five bits (the column of a packed screen pointer). One pair that does not fit refutes
 * it. What is made directly of the cell is left out of the comparison -the row a game keeps apart,
 * the entry of a table of screen rows read at it- because it changes with it.
 */
public final class PlacedOnScreen implements Technique {
  private static final int[][] SLOPES = {{1, 1}, {-1, 1}, {2, 1}, {-2, 1}, {4, 1}, {-4, 1}, {8, 1}, {-8, 1},
      {1, 2}, {-1, 2}, {1, 4}, {-1, 4}, {1, 8}, {-1, 8}};
  private static final Decl DECL = Decl.phase(8)
      .name("placed on screen")
      .says("a cell such that, between drawings where only it and what is made of it changed, the edge of the"
          + " drawing of a cell the keys move moved exactly a times what it moved places that drawing on that axis")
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
          String relation = relation(drawing, cell, axis, madeOf(cell, t.madeOf()));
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

  /** the cells made directly of the cell: stored from it, or read at an address made of it. */
  static Set<Integer> madeOf(int cell, Map<Integer, int[]> madeOf) {
    Set<Integer> out = new HashSet<>();
    madeOf.forEach((made, from) -> {
      for (int f : from)
        if (f == cell && made != cell)
          out.add(made);
    });
    return out;
  }

  /** the exact way the drawing's edge follows the cell when nothing else that places it changed, or null. */
  static String relation(List<Placed> drawing, int cell, int axis, Set<Integer> changingWithIt) {
    Map<String, Map<Integer, Integer>> byTheRest = new HashMap<>();
    Map<String, Integer> edges = new HashMap<>();
    for (Placed p : drawing) {
      int at = indexOf(p, cell);
      if (at < 0)
        continue;
      StringBuilder rest = new StringBuilder();
      for (int i = 0; i < p.cells().length; i++)
        if (i != at && !changingWithIt.contains(p.cells()[i]))
          rest.append(p.cells()[i]).append('=').append(p.values()[i]).append(',');
      edges.merge(p.frame() + "|" + rest + "|" + p.values()[at], edge(p.address(), axis), Math::min);
    }
    edges.forEach((key, edge) -> {
      String[] parts = key.split("\\|", -1);
      byTheRest.computeIfAbsent(parts[1], k -> new TreeMap<>()).put(Integer.parseInt(parts[2]), edge);
    });
    for (boolean column : new boolean[]{false, true})
      for (int[] slope : SLOPES) {
        int pairs = 0;
        boolean fits = true;
        for (Map<Integer, Integer> drawn : byTheRest.values()) {
          Integer previous = null;
          for (Map.Entry<Integer, Integer> e : drawn.entrySet()) {
            if (previous != null) {
              int dv = (column ? e.getKey() & 31 : e.getKey()) - (column ? previous & 31 : previous);
              if (dv != 0) {
                pairs++;
                fits &= (e.getValue() - drawn.get(previous)) * slope[1] == slope[0] * dv;
              }
            }
            previous = e.getKey();
          }
        }
        if (fits && pairs > 0)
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
