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

import com.fpetrola.z80.method.Decl;
import com.fpetrola.z80.method.Fact;
import com.fpetrola.z80.method.Knob;
import com.fpetrola.z80.method.Proof;
import com.fpetrola.z80.method.Trace.Landed;
import com.fpetrola.z80.method.techniques.Screen.Line;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;

/**
 * The line from what a cell holds to where on the screen what a copy brought for it landed ({@link Landed}): the same
 * reckoning {@link ScreenAxis} makes over the rows and columns that change, made over the box of each landing. A cell that
 * arrives only through a buffer copied with another layout has no axis in the bits of the address; where it lands still has one.
 *
 * <p>As {@link ScreenAxis}, it asks the landings at which the value changed, and it counts each over every row (or column)
 * of its box: the screen changes all along a sprite, not only at its edge. A box much smaller or much larger than the
 * usual one of the cell is left out ({@code piece.share}): a copy drawn by strips brings, some frames, only a piece of the
 * sprite, and a box that spans the whole screen is several things at once.
 */
public final class LandedLine {
  static final Decl DECL = Decl.phase(4)
      .name("where it lands")
      .says("a cell brought to the screen by a copy with no axis places something along the way a line over its value"
          + " names, when the boxes it lands in follow that line at nearly every change of it")
      .witness("draconus", "ED80, the X: column = v in all of its 72 changes of 3000 frames")
      .knob(Knob.of("piece.share", 0.5, "a box less than this share of the usual one of the cell -its median- is a piece"
          + " of the drawing a copy by strips brought that frame, and a box more than its inverse is several things at once:"
          + " neither says where the drawing is"))
      .frozenIn("LandedLineTest");

  private LandedLine() {
  }

  /**
   * The column ({@code rows} false) or row a line over the value of {@code cell} lands at, judged as {@link ScreenAxis}
   * judges its own: enough changes and values, nearly all of them followed, and a line that takes the drawing further than
   * the drawing is wide or high. Null when none is worth offering. Landings of other cells are not looked at.
   */
  public static Fact of(int cell, List<Landed> landed, boolean rows) {
    List<Landed> changes = new ArrayList<>();
    for (Landed l : landed)
      if (l.cell() == cell && (changes.isEmpty() || changes.get(changes.size() - 1).value() != l.value()))
        changes.add(l);
    if (changes.isEmpty())
      return null;
    int[] sizes = changes.stream().mapToInt(l -> sizeOf(l, rows)).sorted().toArray();
    double usual = sizes[sizes.length / 2], piece = DECL.knob("piece.share").value();
    List<Landed> whole = new ArrayList<>();
    BitSet values = new BitSet(256);
    for (Landed l : changes)
      if (sizeOf(l, rows) >= piece * usual && sizeOf(l, rows) <= usual / piece) {
        whole.add(l);
        values.set(l.value() & 0xff);
      }
    if (whole.size() < ScreenAxis.knob("changes.minimum") || values.cardinality() < ScreenAxis.knob("values.minimum"))
      return null;
    int slopes = rows ? Line.PACKED : Line.SLOPES_AND_PACKED; // a packed row reads the cell before, which a landing does not bring
    int[][] hits = new int[Line.SLOPES_AND_PACKED][2 * ScreenAxis.MIDDLE];
    for (Landed l : whole)
      for (int slope = 0; slope < slopes; slope++) {
        int at = Line.bare(rows, slope, l.value()), going = ScreenAxis.going(rows, slope, l.value());
        for (int place = first(l, rows); place <= last(l, rows); place++) {
          hits[slope][place - at + ScreenAxis.MIDDLE]++;
          if (going != at)
            hits[slope][place - going + ScreenAxis.MIDDLE]++;
        }
      }
    int[] best = ScreenAxis.best(hits, whole.size());
    if (best[2] < ScreenAxis.knob("support.worth.pairing") * 1000)
      return null;
    int most = hits[best[0]][best[1]], from = best[1], size = 1;
    double drawn = most * ScreenAxis.knob("drawn.share");
    while (hits[best[0]][from - 1] >= drawn)
      from--;
    while (hits[best[0]][from + size] >= drawn)
      size++;
    Line line = new Line(rows, best[0], from - ScreenAxis.MIDDLE, size);
    int nearest = Integer.MAX_VALUE, furthest = Integer.MIN_VALUE;
    for (Landed l : whole) // only where the line was followed: a landing it misses says nothing of how far it goes
      for (int at : new int[]{line.at(l.value()), ScreenAxis.going(rows, line.slope(), l.value()) + line.offset()})
        if (at >= first(l, rows) && at <= last(l, rows)) {
          nearest = Math.min(nearest, at);
          furthest = Math.max(furthest, at);
          break;
        }
    if (furthest - nearest <= Math.max(size, usual)) // it never takes the drawing further than the drawing is wide or high
      return null;
    Proof proof = most == whole.size() ? Proof.proven("its boxes hold the line at every one of its " + most + " changes")
        : Proof.ambiguous("its boxes hold the line at " + most + " of its " + whole.size() + " changes");
    return Fact.of(4, DECL.name(), rows ? "screen_row" : "screen_column", String.format("%04X", cell), cell, cell,
        proof.with("slope", line.slope()).with("offset", line.offset()).with("size", size).with("usual", (int) usual).with("hits", most)
            .with("samples", whole.size()).with("changes", changes.size()));
  }

  private static int first(Landed l, boolean rows) {
    return rows ? l.line() : l.column();
  }

  private static int last(Landed l, boolean rows) {
    return rows ? l.bottom() : l.right();
  }

  private static int sizeOf(Landed l, boolean rows) {
    return last(l, rows) - first(l, rows) + 1;
  }
}
