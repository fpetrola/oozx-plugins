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
import com.fpetrola.z80.method.DrawnAt;
import com.fpetrola.z80.method.Fact;
import com.fpetrola.z80.method.Proof;
import com.fpetrola.z80.method.Technique;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

/**
 * THE PLAYER, TOLD FROM OUTSIDE: another algorithm -{@link PlayerByKeys}, or somebody- says which cells keep them, and
 * all there is to work out is how the screen reads each as a place: the cell, or for the X the byte after it when that one
 * changes less often and the screen follows it better, for the cell was the fraction of a place kept in two. Says nothing when it follows neither.
 *
 * <p>A game may take the player off the screen before it reads the keys, which is when a tick is taken: then the screen never
 * shows them and the cell seems to follow something else -Jungle Trouble, a fire-. When where they were seen drawn is told
 * too and the line that fits best moves by another step, the line is the one they were seen by.
 */
public final class PlayerTold implements Technique {
  private static final Decl DECL = Decl.phase(7)
      .name("player told")
      .says("the cells said to keep the player, each read as the place on the screen that follows it best")
      .witness("jsw", "85D3 and 85CF")
      .frozenIn("PlayerByKeysTest");
  /** the X may turn out to be the byte after it, once a round. */
  private static final int BYTES_AFTER = 8;
  private int x, y;
  private final DrawnAt across, down;
  /** how the one cell that keeps both is read, when it is known; null otherwise. */
  private final PlaceInAMap place;

  public PlayerTold(int x, int y) {
    this(x, y, DrawnAt.UNKNOWN, DrawnAt.UNKNOWN);
  }

  /** Knowing besides where the player was seen drawn by each cell. */
  public PlayerTold(int x, int y, DrawnAt across, DrawnAt down) {
    this(x, y, across, down, null);
  }

  /** Both in one cell, and how it is read: nothing is asked of the screen. */
  public PlayerTold(PlaceInAMap place) {
    this(place.cell(), place.cell(), DrawnAt.UNKNOWN, DrawnAt.UNKNOWN, place);
  }

  private PlayerTold(int x, int y, DrawnAt across, DrawnAt down, PlaceInAMap place) {
    this.place = place;
    this.x = x;
    this.y = y;
    this.across = across;
    this.down = down;
  }

  /** The line the screen reads the cell by: the one the screen offers, or the one it follows it best by, told as such; null when none. */
  private static Fact lineOf(Capture capture, Blackboard board, int cell, boolean row) {
    // its own line, said a round ago, is no one else's: it would be taken back the next
    Fact offered = board.ofType(row ? "screen_row" : "screen_column").stream().filter(f -> f.lo() == cell && !f.proof().evidence().containsKey("told")).findFirst().orElse(null);
    if (offered != null)
      return offered;
    Fact line = ScreenAxis.placeOf(capture.timeline(), board, cell, row);
    return line == null ? null : Fact.of(line.phase(), line.technique(), line.type(), line.key(), line.lo(), line.hi(), line.proof().with("told", true));
  }

  /** Where it was seen drawn as a line over the value of the cell; null when that is not known or no line moves by its step. */
  private static Screen.Line line(DrawnAt drawn, boolean rows) {
    if (drawn.size() > 0)
      for (int slope = 0; slope < Screen.Line.PACKED; slope++)
        if (Screen.Line.pixelsAStep(rows, slope) == drawn.step()) {
          int end = drawn.from() + drawn.size() - 1, first = rows ? drawn.from() : Math.floorDiv(drawn.from(), 8), last = rows ? end : Math.floorDiv(end, 8);
          return new Screen.Line(rows, slope, first, last - first + 1);
        }
    return null;
  }

  /** The line the cell was seen to be drawn by, when the one that fits best moves by another step; null when there is nothing to mend. */
  private static Fact seen(DrawnAt drawn, Fact read, int cell, boolean row) {
    Screen.Line line = line(drawn, row);
    if (line == null || read != null && Screen.Line.pixelsAStep(row, Screen.Line.of(read).slope()) == drawn.step())
      return null;
    return Fact.of(4, DECL.name(), row ? "screen_row" : "screen_column", String.format("%04X", cell), cell, cell, Proof.ambiguous("the player was seen drawn there")
        .with("slope", line.slope()).with("offset", line.offset()).with("size", line.size()).with("hits", 0).with("samples", 1).with("told", true));
  }

  private static double followed(Fact line) {
    return (double) (Integer) line.proof().evidence().get("hits") / (Integer) line.proof().evidence().get("samples");
  }

  /** The only cells it reads the lines of. */
  int[] cells() {
    return IntStream.concat(IntStream.of(y), IntStream.rangeClosed(x, x + BYTES_AFTER)).map(cell -> cell & 0xffff).toArray();
  }

  public Decl decl() {
    return DECL;
  }

  public Result run(Capture capture, Blackboard board) {
    if (capture.timeline() == null)
      return Result.noData("this run has no timeline");
    if (place != null) {
      Proof read = Proof.proven("told").with(PlaceInAMap.class.getSimpleName(), place);
      return Result.of(List.of(Fact.of(7, DECL.name(), "player_x", String.format("%04X", x), x, x, read), Fact.of(7, DECL.name(), "player_y", String.format("%04X", y), y, y, read)),
          Map.of("x", x, "y", y), String.format("===== PLAYER TOLD =====%n  %04X, a place in a map of %d columns%n", x, place.width()));
    }
    List<Fact> facts = new ArrayList<>();
    int[] said = new int[2];
    for (boolean row : new boolean[]{false, true}) {
      int cell = -1;
      Fact read = null;
      // an X may be kept with a fraction in the byte below it -Horace, King's Valley-: then the byte after, which changes less often than the
      // fraction, is the one the screen follows in more of its changes; never the Y, and a Y is told as it is
      int told = row ? y : x, after = told + 1 & 0xffff;
      boolean fraction = !row && after != y && capture.timeline().changesOf(after).length < capture.timeline().changesOf(told).length;
      for (int byte_ : fraction ? new int[]{told, after} : new int[]{told}) {
        Fact line = lineOf(capture, board, byte_, row);
        if (line != null && (read == null || followed(line) > followed(read))) {
          read = line;
          cell = byte_;
        }
      }
      Fact seen = seen(row ? down : across, read, told, row);
      if (seen != null) {
        read = seen;
        cell = told;
      }
      if (read == null)
        return Result.noData(String.format("the screen does not follow %04X", row ? y : x));
      if (read.proof().evidence().containsKey("told"))
        facts.add(read);
      said[row ? 1 : 0] = cell;
      facts.add(Fact.of(7, DECL.name(), row ? "player_y" : "player_x", String.format("%04X", cell), cell, cell, Proof.proven("told")));
    }
    x = said[0];
    y = said[1];
    return Result.of(facts, Map.of("x", x, "y", y), String.format("===== PLAYER TOLD =====%n  %04X and %04X%n", x, y));
  }
}
