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
import com.fpetrola.z80.method.Proof;
import com.fpetrola.z80.method.Technique;
import com.fpetrola.z80.method.Trace.Played;
import com.fpetrola.z80.method.Trace.ScreenReach;
import com.fpetrola.z80.method.techniques.PlayerByKeys;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Of the cells the keys move, whose are the player's: the one that goes as the keys say, and the one that draws with it. */
class PlayerByKeysTest {
  private static final int X = 0x9000, Y = 0x9010, SHOT = 0x9002, SHOTS_ROW = 0x9001, COPY = 0x9003, FRAME = 0x9004, LATE = 0x9005, HALF = 0x9006;
  private static final long LEFT = 1, RIGHT = 2, UP = 4;
  private final Random random = new Random(7);

  /** left and right walk, up jumps; the shot comes out of where the player is and goes its own way. */
  private List<int[]> play() {
    List<int[]> frames = new ArrayList<>();
    int x = 100, y = 100, shot = 0, row = 0, jump = 0;
    long keys = 0;
    for (int at = 0; at < 2000; at++) {
      if (at % 12 == 0)
        keys = new long[]{0, LEFT, RIGHT, UP}[random.nextInt(4)];
      x += keys == LEFT ? -1 : keys == RIGHT ? 1 : 0;
      jump = jump == 0 && keys == UP ? 16 : Math.max(0, jump - 1);
      y += jump > 8 ? -1 : jump > 0 ? 1 : 0;
      shot = at % 30 == 0 ? x : shot + 2;
      row = at % 30 == 0 ? y : row + at % 2;
      frames.add(new int[]{(int) keys, x & 0xff, y & 0xff, shot & 0xff, row & 0xff, y & 0xff, x & 0xff, x & 0xff, x >> 1 & 0xff});
    }
    return frames;
  }

  private Map<String, Object> chosen(ScreenReach... reaches) {
    return chosen(Blackboard.of(List.of(position("x", FRAME), position("x", LATE), position("x", X), position("x", SHOT), position("y", Y), position("y", SHOTS_ROW), position("y", COPY))), reaches);
  }

  private Map<String, Object> chosen(Blackboard positions, ScreenReach... reaches) {
    return result(positions, reaches).data();
  }

  private Technique.Result result(Blackboard positions, ScreenReach... reaches) {
    List<int[]> frames = play();
    List<Integer> order = List.of(X, Y, SHOT, SHOTS_ROW, COPY, FRAME, LATE, HALF);
    KeyedTrace trace = new KeyedTrace(new AnalysisDB(), List.of(), List.of(reaches), cells -> List.of(), cells -> frames.stream()
        .map(f -> new Played(f[0], java.util.Arrays.stream(cells).map(c -> f[1 + order.indexOf(c)]).toArray())).toList());
    return new PlayerByKeys().run(Capture.onlyTrace(trace), positions);
  }

  private static Fact position(String axis, int cell) {
    return Fact.of(7, "moved by keys", "position_" + axis, "position@" + cell, cell, cell, Proof.ambiguous("one of several"));
  }

  @Test
  void theXGoesAsTheKeysSayAndTheYDrawsWithIt() {
    // the row of the shot is kept nearer to the X, but is drawn by instructions of its own
    assertEquals(Map.of("x", X, "y", Y), chosen(new ScreenReach(0x8000, false, List.of(X), List.of(Y), List.of(), 500),
        new ScreenReach(0x8100, false, List.of(SHOT), List.of(SHOTS_ROW), List.of(), 900)));
  }

  @Test
  void whereBothDrawWithTheXTheNearestIsTheY() {
    assertEquals(Map.of("x", X, "y", COPY), chosen(new ScreenReach(0x8000, false, List.of(X), List.of(Y, COPY), List.of(), 500)));
  }

  /** the X draws with the Y so many times, and so many more without it. */
  private Technique.Result drawnWithTheY(long with, long without) {
    return result(Blackboard.of(List.of(position("x", X), position("y", Y))), new ScreenReach(0x8000, false, List.of(X), List.of(Y), List.of(), with),
        new ScreenReach(0x8100, false, List.of(X), List.of(), List.of(), without));
  }

  private static List<Integer> cells(Technique.Result result, String type) {
    return result.facts().stream().filter(f -> f.type().equals(type)).map(Fact::lo).toList();
  }

  @Test
  void aYAndAnXThatDrawLessTogetherThanApartLeaveTheXAlone() {
    Technique.Result result = drawnWithTheY(450, 550);
    assertEquals(Map.of("x", X, "y", -1), result.data());
    assertEquals(List.of(X), cells(result, "player_x"));
    assertEquals(List.of(), cells(result, "player_y"));
  }

  /** whichever of the two draws the rest: here all the X draws is drawn with the Y, which draws more besides. */
  @Test
  void aYThatDrawsMuchBesidesTheXIsNotToldEither() {
    Technique.Result result = result(Blackboard.of(List.of(position("x", X), position("y", Y))),
        new ScreenReach(0x8000, false, List.of(X), List.of(Y), List.of(), 450), new ScreenReach(0x8100, false, List.of(), List.of(Y), List.of(), 550));
    assertEquals(Map.of("x", X, "y", -1), result.data());
    assertEquals(List.of(), cells(result, "player_y"));
  }

  @Test
  void aYThatDrawsHalfOfItWithTheXIsTold() {
    Technique.Result result = drawnWithTheY(500, 500);
    assertEquals(Map.of("x", X, "y", Y), result.data());
    assertEquals(List.of(Y), cells(result, "player_y"));
  }

  /** what reads the report takes the cell after player_y for the Y: the one that is not told is named another way. */
  @Test
  void theReportNamesTheYThatIsNotToldAndWhatItDrawsWithTheX() {
    String report = drawnWithTheY(450, 550).report();
    assertTrue(Pattern.compile("(?m)^  no Y: 9010 draws the row in only 0[.,]45 of what 9000 draws the column of").matcher(report).find(), report);
    assertTrue(!report.contains("player_y "), report);
  }

  /** Camelot: the frame of animation goes as the keys say, as much as the X, but it is drawn with no row. */
  @Test
  void aColumnDrawnWithNoRowIsNoPlace() {
    assertEquals(X, chosen(new ScreenReach(0x8000, false, List.of(X), List.of(Y), List.of(), 500),
        new ScreenReach(0x8200, false, List.of(FRAME), List.of(), List.of(), 900)).get("x"));
  }

  /** Exolon: a copy of the X tells as much of the keys, and decides far less of what is drawn. */
  @Test
  void ofTwoThatTellAsMuchTheXIsTheOneThatDrawsMore() {
    assertEquals(X, chosen(new ScreenReach(0x8000, false, List.of(X), List.of(Y), List.of(), 500),
        new ScreenReach(0x8300, false, List.of(LATE), List.of(Y), List.of(), 4)).get("x"));
  }

  /** Saboteur: the X and the Y are drawn only summed into one cell, 30 times the Y plus the X, which says no axis; half the X, drawn with a row, tells less of the keys. */
  @Test
  void aPlaceKeptTwiceIsTheXAndTheYOfTheSum() {
    String sum = String.format("9100 = 30*%04X + %04X and a constant, every time they were still", Y, X);
    Fact x = Fact.of(7, "moved by keys", "position_x", "position@" + X, X, X, Proof.proven(sum));
    Fact y = Fact.of(7, "moved by keys", "position_y", "position@" + Y, Y, Y, Proof.proven(sum));
    assertEquals(Map.of("x", X, "y", Y), chosen(Blackboard.of(List.of(position("x", HALF), x, position("y", COPY), y)),
        new ScreenReach(0x8100, false, List.of(HALF), List.of(COPY), List.of(), 900)));
  }

  /**
   * Draconus: a copy of the X measured where it lands tells as much of the keys as an X drawn by its address, confirmed by
   * where it lands too, which also arrives as squares. Both count the same writes -those with their column and those as squares-, so the one by its
   * address, which arrives at more, is not beaten by counting the squares of only the measured one.
   */
  @Test
  void anXMeasuredWhereItLandsAndOneByItsAddressAreWeighedAlike() {
    Fact measured = Fact.of(7, "moved by keys", "position_x", "position@" + LATE, LATE, LATE, Proof.ambiguous("measured").with("landed", "screen_column"));
    Fact byItsAddress = Fact.of(7, "moved by keys", "position_x", "position@" + X, X, X, Proof.ambiguous("by its address").with("confirmed", "screen_column"));
    assertEquals(X, chosen(Blackboard.of(List.of(byItsAddress, measured, position("y", Y))),
        new ScreenReach(0x8000, false, List.of(X), List.of(Y), List.of(), List.of(), 10),
        new ScreenReach(0xD08D, false, List.of(), List.of(Y), List.of(), List.of(X), 1000),
        new ScreenReach(0xD090, false, List.of(), List.of(Y), List.of(), List.of(LATE), 500)).get("x"));
  }

  /**
   * King's Valley: two X by their address tell as much of the keys; where what a copy brings of one lands follows a column
   * line over its value, and the other lands on none. The one the screen confirms is the X, though the other draws more.
   */
  @Test
  void ofTwoXThatTellAsMuchTheOneWhoseLandingConfirmsTheColumnIsTheX() {
    Fact confirmed = Fact.of(7, "moved by keys", "position_x", "position@" + LATE, LATE, LATE, Proof.ambiguous("by its address").with("confirmed", "screen_column"));
    assertEquals(LATE, chosen(Blackboard.of(List.of(position("x", X), confirmed, position("y", Y))),
        new ScreenReach(0x8000, false, List.of(X), List.of(Y), List.of(), 900),
        new ScreenReach(0x8300, false, List.of(LATE), List.of(Y), List.of(), 10)).get("x"));
  }

  /**
   * King's Valley: F275, the column the screen confirms, tells clearly less of the keys than F274 (0.636 bits against 0.834),
   * and is still the X: the confirmation chooses among the columns before what they tell does. (A guard against a confirmed
   * one far below would change this.)
   */
  @Test
  void aConfirmedXThatTellsClearlyLessIsStillTheX() {
    Fact confirmed = Fact.of(7, "moved by keys", "position_x", "position@" + HALF, HALF, HALF, Proof.ambiguous("by its address").with("confirmed", "screen_column"));
    assertEquals(HALF, chosen(Blackboard.of(List.of(position("x", X), confirmed, position("y", Y))),
        new ScreenReach(0x8000, false, List.of(X), List.of(Y), List.of(), 900),
        new ScreenReach(0x8300, false, List.of(HALF), List.of(Y), List.of(), 900)).get("x"));
    assertEquals(X, chosen(Blackboard.of(List.of(position("x", X), position("x", HALF), position("y", Y))),
        new ScreenReach(0x8000, false, List.of(X), List.of(Y), List.of(), 900),
        new ScreenReach(0x8300, false, List.of(HALF), List.of(Y), List.of(), 900)).get("x"), "unconfirmed, the one that tells more");
  }

  /** X and LATE, both drawn with the Y, LATE by more writes: what each held, frame by frame, decides which is the X. */
  private Technique.Result ofTheTwo(List<Played> played) {
    KeyedTrace trace = new KeyedTrace(new AnalysisDB(), List.of(), List.of(new ScreenReach(0x8000, false, List.of(X), List.of(Y), List.of(), 500),
        new ScreenReach(0x8300, false, List.of(LATE), List.of(Y), List.of(), 900)), cells -> List.of(), cells -> played.stream()
        .map(p -> new Played(p.keys(), java.util.Arrays.stream(cells).map(c -> p.held()[c == X ? 0 : c == LATE ? 1 : 2]).toArray())).toList());
    return new PlayerByKeys().run(Capture.onlyTrace(trace), Blackboard.of(List.of(position("x", LATE), position("x", X), position("y", Y))));
  }

  /** what the report says of the cell after that word. */
  private static double said(Technique.Result result, int cell, String word) {
    Matcher said = Pattern.compile(String.format("(?m)^  told %04X.*?%s(-?\\d+[.,]\\d+)", cell, word)).matcher(result.report());
    assertTrue(said.find(), result.report());
    return Double.parseDouble(said.group(1).replace(',', '.'));
  }

  /**
   * Turmoil: 5B03 goes one up while any key is held, whichever it is, and tells more of the keys than the X, which goes
   * up with one, down with the other and only one frame in four. That it goes says a key is held; not which.
   */
  @Test
  void aCellThatGoesTheSameWayWhicheverKeyIsHeldIsNotTheX() {
    List<Played> played = new ArrayList<>();
    int x = 100, beat = 0;
    long keys = 0;
    for (int at = 0; at < 2000; at++) {
      if (at % 12 == 0)
        keys = new long[]{0, LEFT, RIGHT}[random.nextInt(3)];
      x += at % 4 != 0 ? 0 : keys == LEFT ? -1 : keys == RIGHT ? 1 : 0;
      beat += keys == 0 ? 0 : 1;
      played.add(new Played(keys, new int[]{x & 0xff, beat & 0xff, at / 9 & 0xff}));
    }
    Technique.Result result = ofTheTwo(played);
    assertTrue(said(result, LATE, "x  ") > said(result, X, "x  "), "it tells more of the keys");
    assertEquals(X, result.data().get("x"));
  }

  /**
   * Uwol: which way it goes is not enough by itself either. The other goes as the keys say, and up or down by itself
   * while none is held: always going, it says a little more by its way than the X, still one frame in ten, and far less in all.
   */
  @Test
  void aLittleMoreByItsWayDoesNotMakeUpForTellingFarLess() {
    List<Played> played = new ArrayList<>();
    int x = 100, other = 100;
    for (int at = 0; at < 4000; at++) {
      long keys = new long[]{0, 0, LEFT, RIGHT}[random.nextInt(4)];
      int step = keys == LEFT ? -1 : keys == RIGHT ? 1 : 0;
      x += random.nextInt(10) == 0 ? 0 : step;
      other += step != 0 ? step : random.nextBoolean() ? 1 : -1;
      played.add(new Played(keys, new int[]{x & 0xff, other & 0xff, at / 9 & 0xff}));
    }
    Technique.Result result = ofTheTwo(played);
    assertTrue(said(result, LATE, "way ") > said(result, X, "way ") + 0.01, "the other says more by its way");
    assertEquals(X, result.data().get("x"));
  }

  /**
   * a recording that only goes one way: no cell says anything by its way, and the X is the one that tells more of the
   * keys, though the other, which goes one frame in three, decides more of the column drawn.
   */
  @Test
  void whereNoneSaysAnythingByItsWayTheXIsTheOneThatTellsMore() {
    List<Played> played = new ArrayList<>();
    int x = 0, other = 0;
    long keys = 0;
    for (int at = 0; at < 2000; at++) {
      if (at % 12 == 0)
        keys = random.nextBoolean() ? RIGHT : 0;
      x += keys == RIGHT ? 1 : 0;
      other += keys == RIGHT && at % 3 == 0 ? 1 : 0;
      played.add(new Played(keys, new int[]{x & 0xff, other & 0xff, at / 9 & 0xff}));
    }
    Technique.Result result = ofTheTwo(played);
    assertEquals(0, said(result, X, "way "));
    assertEquals(0, said(result, LATE, "way "));
    assertTrue(said(result, X, "x  ") > said(result, LATE, "x  ") + 0.1, "the X tells clearly more");
    assertEquals(X, result.data().get("x"));
  }

  @Test
  void withNoPositionNothingIsSaid() {
    assertTrue(new PlayerByKeys().run(Capture.onlyTrace(new KeyedTrace(new AnalysisDB(), List.of(), List.of())), Blackboard.EMPTY).facts().isEmpty());
  }
}
