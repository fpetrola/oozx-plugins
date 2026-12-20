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
package com.fpetrola.z80.analysis;

import com.fpetrola.z80.method.Blackboard;
import com.fpetrola.z80.method.Capture;
import com.fpetrola.z80.method.Fact;
import com.fpetrola.z80.method.Technique;
import com.fpetrola.z80.method.Trace;
import com.fpetrola.z80.method.Trace.KeyWrite;
import com.fpetrola.z80.method.Trace.Landed;
import com.fpetrola.z80.method.Trace.Played;
import com.fpetrola.z80.method.Trace.ScreenReach;
import com.fpetrola.z80.method.techniques.LandedLine;
import com.fpetrola.z80.method.techniques.MovedByKeys;
import com.fpetrola.z80.method.techniques.PlayerByKeys;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A cell the keys move that reaches the screen only through a copy with another layout -the squares of a reach, with no axis
 * in the bits of the address- takes its axis from where what the copy brought lands ({@link LandedLine}), and the player is
 * told among those as among the others.
 */
class AnAxisMeasuredWhereItLandsTest {
  static final int X = 0xED80, Y = 0xED81, BEAT = 0xED7E, DECOY = 0xED7F, COPY = 0x63BC, COPY_SITE = 0xD08D, WOBBLE = 0xED90;
  static final int LEFT = 0, RIGHT = 1, UP = 2, DOWN = 3;

  /** what the game did, frame by frame: the keys and the cells it keeps. */
  static final class Game {
    final List<KeyWrite> writes = new ArrayList<>();
    final List<ScreenReach> reaches = new ArrayList<>();
    final List<Landed> landed = new ArrayList<>();
    final List<Long> keys = new ArrayList<>();
    final Map<Integer, List<Integer>> held = new HashMap<>();

    Trace trace() {
      return new KeyedTrace(new AnalysisDB(), writes, reaches, cells -> List.of(), this::played, landed);
    }

    List<Played> played(int[] cells) {
      List<Played> played = new ArrayList<>();
      for (int f = 0; f < keys.size(); f++) {
        int[] now = new int[cells.length];
        for (int i = 0; i < cells.length; i++)
          now[i] = held.containsKey(cells[i]) ? held.get(cells[i]).get(f) : 0;
        played.add(new Played(keys.get(f), now));
      }
      return played;
    }
  }

  /**
   * The player walks with LEFT/RIGHT (X) and UP/DOWN (Y); a sprite of 2 by 24 is drawn in a buffer and copied by unrolled
   * LDIs: X and Y arrive only as squares at {@link #COPY_SITE} and land at column X and line Y + 40. {@code yLands} false:
   * the Y lands nowhere it follows (an animation counter rides the sprite instead).
   */
  static Game walking(boolean yLands) {
    Game game = new Game();
    Random random = new Random(5);
    int x = 10, y = 50, beat = 0;
    for (int f = 0; f < 400; f++) {
      int key = random.nextInt(5) - 1;
      long pressed = key < 0 ? 0 : 1L << key;
      game.keys.add(pressed);
      int nx = key == LEFT && x > 3 ? x - 1 : key == RIGHT && x < 25 ? x + 1 : x;
      int ny = key == UP && y > 10 ? y - 3 : key == DOWN && y < 100 ? y + 3 : y;
      if (nx != x)
        game.writes.add(new KeyWrite(f, 0x8000, X, 1, x, nx, true, pressed, pressed, 0, List.of()));
      if (ny != y)
        game.writes.add(new KeyWrite(f, 0x8010, Y, 1, y, ny, true, pressed, pressed, 0, List.of()));
      if (nx != x || ny != y) // a copy of the place, which moves with no key of its own
        game.writes.add(new KeyWrite(f, 0x8020, COPY, 1, y, ny + 1, false, pressed, pressed, 1, List.of()));
      x = nx;
      y = ny;
      beat = (beat + 7) & 0xff;
      game.held.computeIfAbsent(X, c -> new ArrayList<>()).add(x);
      game.held.computeIfAbsent(Y, c -> new ArrayList<>()).add(y);
      game.landed.add(new Landed(f, X, x, x, y + 40, x + 1, y + 63));
      game.landed.add(new Landed(f, yLands ? Y : BEAT, yLands ? y : beat, x, (yLands ? y : f * 37 % 100) + 40, x + 1, (yLands ? y : f * 37 % 100) + 63));
      game.landed.add(new Landed(f, COPY, y + 1, x, y + 40, x + 1, y + 63));
    }
    game.reaches.add(new ScreenReach(COPY_SITE, false, List.of(), List.of(), List.of(), List.of(X, Y, COPY), 400));
    return game;
  }

  static List<Fact> moved(Game game) {
    return new MovedByKeys().run(Capture.onlyTrace(game.trace()), Blackboard.EMPTY).facts();
  }

  static String position(List<Fact> facts, int cell) {
    return facts.stream().filter(f -> f.type().startsWith("position_") && f.lo() == cell).map(Fact::type).findFirst().orElse("none");
  }

  @Test
  void aCellThatOnlyArrivesThroughACopyIsTheXWhenWhatItBringsMovesAlongTheColumns() {
    List<Fact> facts = moved(walking(true));
    assertEquals("position_x", position(facts, X));
    Fact x = facts.stream().filter(f -> f.type().equals("position_x") && f.lo() == X).findFirst().orElseThrow();
    assertEquals("screen_column", x.proof().evidence().get("landed"));
    assertEquals(1, x.proof().evidence().get("sites"));
  }

  @Test
  void aCellThatOnlyArrivesThroughACopyIsTheYWhenWhatItBringsMovesAlongTheRows() {
    List<Fact> facts = moved(walking(true));
    assertEquals("position_y", position(facts, Y));
    Fact y = facts.stream().filter(f -> f.type().equals("position_y") && f.lo() == Y).findFirst().orElseThrow();
    assertEquals("screen_row", y.proof().evidence().get("landed"));
  }

  @Test
  void aCellWhoseLandingFollowsNoLineIsLeftWithNoAxis() {
    Game game = walking(false);
    game.landed.replaceAll(l -> l.cell() == BEAT ? new Landed(l.frame(), Y, l.value(), l.column(), l.line(), l.right(), l.bottom()) : l);
    assertEquals("none", position(moved(game), Y));
  }

  @Test
  void aCopyIsNoCandidateEvenIfItLands() {
    assertEquals("none", position(moved(walking(true)), COPY));
  }

  @Test
  void aCellWithAnAxisOfItsOwnAddressKeepsItWhateverItsLandingSays() {
    Game game = walking(true);
    game.reaches.add(new ScreenReach(0x9000, false, List.of(), List.of(X), List.of(), 50)); // X picks the rows by its bits
    List<Fact> facts = moved(game);
    assertEquals("position_y", position(facts, X));
    assertFalse(facts.stream().anyMatch(f -> f.lo() == X && f.type().startsWith("position_") && f.proof().evidence().containsKey("landed")));
  }

  /**
   * a decoy the address says is a Y, moved by keys and drawn at another site, as near to the X as the true Y and lower:
   * with nothing drawn together, the tie of the nearest goes to it.
   */
  @Test
  void anXAndAYMeasuredWhereTheyLandAreChosenTogether() {
    Game game = walking(true);
    int decoy = 40;
    for (int f = 0; f < game.keys.size(); f++) {
      long pressed = game.keys.get(f);
      if (pressed == 1L << UP) {
        game.writes.add(new KeyWrite(f, 0x8030, DECOY, 1, decoy, decoy + 1 & 0xff, true, pressed, pressed, 0, List.of()));
        decoy = decoy + 1 & 0xff;
      }
      game.held.computeIfAbsent(DECOY, c -> new ArrayList<>()).add(decoy);
    }
    game.reaches.add(new ScreenReach(0x9100, false, List.of(), List.of(DECOY), List.of(), 400));
    List<Fact> moved = moved(game);
    assertEquals("position_y", position(moved, DECOY));
    Technique.Result player = new PlayerByKeys().run(Capture.onlyTrace(game.trace()), Blackboard.EMPTY.plus(moved));
    assertEquals(X, player.data().get("x"));
    assertEquals(Y, player.data().get("y"));
  }

  /** a cell with steps of its own that no key moves one way -only affected- is no candidate, however well it lands. */
  @Test
  void aCellTheKeysOnlyAffectIsNoCandidateEvenIfItLandsOnALine() {
    Game game = walking(true);
    int wobble = 3, step = 0;
    for (int f = 0; f < game.keys.size(); f++)
      if (game.keys.get(f) == 1L << RIGHT) { // up three, down two: neither way four times to one
        int next = wobble + (step++ % 5 < 3 ? 1 : -1) & 0xff;
        game.writes.add(new KeyWrite(f, 0x8040, WOBBLE, 1, wobble, next, true, 1L << RIGHT, 1L << RIGHT, 0, List.of()));
        wobble = next;
        game.landed.add(new Landed(f, WOBBLE, wobble, wobble & 31, 60, (wobble & 31) + 1, 83));
      }
    game.reaches.add(new ScreenReach(COPY_SITE + 2, false, List.of(), List.of(), List.of(), List.of(WOBBLE), 100));
    List<Fact> facts = moved(game);
    assertTrue(facts.stream().anyMatch(f -> f.type().equals("affected_by_key") && f.lo() == WOBBLE));
    assertEquals("none", position(facts, WOBBLE));
  }

  /** a cell with a column by its address whose landing follows a column line too has that axis confirmed by the screen. */
  @Test
  void aCellWhoseLandingFollowsTheAxisOfItsAddressHasItConfirmed() {
    Game game = walking(true);
    game.reaches.add(new ScreenReach(0x9000, false, List.of(X), List.of(), List.of(), 50));
    game.reaches.add(new ScreenReach(0x9010, false, List.of(), List.of(Y), List.of(), 50));
    List<Fact> facts = moved(game);
    Fact x = facts.stream().filter(f -> f.type().equals("position_x") && f.lo() == X).findFirst().orElseThrow();
    assertEquals("screen_column", x.proof().evidence().get("confirmed"));
    assertFalse(x.proof().evidence().containsKey("landed"));
    Fact y = facts.stream().filter(f -> f.type().equals("position_y") && f.lo() == Y).findFirst().orElseThrow();
    assertEquals("screen_row", y.proof().evidence().get("confirmed"));
  }

  /** a column by the address that lands along the rows is not confirmed: the line names another axis. */
  @Test
  void aLandingAlongAnotherAxisConfirmsNothing() {
    Game game = walking(true);
    game.reaches.add(new ScreenReach(0x9000, false, List.of(Y), List.of(), List.of(), 50));
    Fact y = moved(game).stream().filter(f -> f.type().startsWith("position_") && f.lo() == Y).findFirst().orElseThrow();
    assertEquals("position_x", y.type());
    assertFalse(y.proof().evidence().containsKey("confirmed"));
  }

  /** a row by the address that lands along a column line is not confirmed either: the line names another axis. */
  @Test
  void aRowByTheAddressLandingOnAColumnLineIsNotConfirmed() {
    Game game = walking(true);
    game.reaches.add(new ScreenReach(0x9000, false, List.of(), List.of(X), List.of(), 50));
    Fact x = moved(game).stream().filter(f -> f.type().startsWith("position_") && f.lo() == X).findFirst().orElseThrow();
    assertEquals("position_y", x.type());
    assertFalse(x.proof().evidence().containsKey("confirmed"));
  }
}
