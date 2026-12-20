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
package com.fpetrola.z80.scenario;

import com.fpetrola.z80.method.Capture;
import com.fpetrola.z80.method.Engine;
import com.fpetrola.z80.method.Fact;
import com.fpetrola.z80.method.Keys;
import com.fpetrola.z80.method.Store;
import com.fpetrola.z80.method.Timeline;
import com.fpetrola.z80.method.techniques.CoordinatesScenario;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A game written by hand, tick by tick: a player the keys walk and make jump, a guardian that goes
 * back and forth on its own, a counter, and a cell of a buffer the picture goes through. The player's two
 * cells are found, and nothing else is taken for them.
 */
class CoordinatesScenarioTest {
  private static final int X = 0x9000, Y = 0x9001, GUARDIAN_X = 0x9010, GUARDIAN_Y = 0x9011, COUNTER = 0x9020, X_IN_PIXELS = 0x9030, X_WAS = 0x9031, BIRD_X = 0x9040, BIRD_Y = 0x9041, SLOT = 0x9050, SLOT_Y = 0x9051, KEYS_ONE_TICK_AGO = 0x5B00, KEYS_TWO_TICKS_AGO = 0x5B01, METER = 0x9060, BUFFER = 0xA000, AROUND = 0x9070, PUSHED_X = 0xFF30, PUSHED_Y = 0xFF31;
  private static final int MIRRORED = screen(10, 60);
  private static final long RIGHT = 1L << 25, LEFT = 1L << 26, JUMP = 1L << 35, SHIFT = 1L << 0;

  @Test
  void thePlayerIsThePairTheScreenFollowsAndTheKeysGovern() {
    Store.Run run = Engine.run(new CoordinatesScenario(Store.CONSOLE), Capture.ofTimeline(theGame(Play.WALKS)));
    assertTrue(run.clean(), "falls " + run.falls() + ", broken " + run.brokenChecks());
    assertEquals(List.of("9000 proven"), said(run, "player_x"));
    assertEquals(List.of("9001 proven"), said(run, "player_y"));
    assertEquals(4, run.board().ofType("on_screen").size(), "the player, his column in pixels with his row, the slot and the guardian");
    assertEquals(List.of(BUFFER), run.board().ofType("screen_copy").stream().map(Fact::lo).toList());
  }

  @Test
  void aPlayerNobodyMovesIsNotFound() {
    Store.Run run = Engine.run(new CoordinatesScenario(Store.CONSOLE), Capture.ofTimeline(theGame(Play.NOBODY)));
    assertEquals(List.of(), said(run, "player_x"), "with no key held the guardian is all that moves, and no key governs it");
  }

  /**
   * Chuckie Egg pushes the player's place on the stack (FF30/FF31) as it draws him, and the stack
   * holds other words at times: the copy is followed by the screen sooner, but not in every change.
   */
  @Test
  void thePlayerIsTheCellsTheScreenFollowsInEveryChangeNotACopyPushedAsHeIsDrawn() {
    Store.Run run = Engine.run(new CoordinatesScenario(Store.CONSOLE), Capture.ofTimeline(theGame(Play.PUSHED)));
    assertEquals(List.of("9000 proven"), said(run, "player_x"));
    assertEquals(List.of("9001 proven"), said(run, "player_y"));
  }

  /**
   * Technician Ted keeps no column and no row: only the address of his place in a copy of the screen
   * at 8000, moved a column by its low byte and a line by the display file's own steps. The column is
   * in the low byte, the row in the two together.
   */
  @Test
  void thePlayerKeptAsAScreenAddressIsTheWordOfIt() {
    Store.Run run = Engine.run(new CoordinatesScenario(Store.CONSOLE), Capture.ofTimeline(theGame(Play.BY_ADDRESS)));
    assertEquals(List.of("9000 proven"), said(run, "player_x"));
    assertEquals(List.of("9001 proven"), said(run, "player_y"));
  }

  /**
   * A player not drawn for some steps in a row, every so often, while his place goes on step by step, and
   * drawn again where it says: the changes the screen did not show are what hid him, and he is the pair
   * the screen follows, for sure.
   */
  @Test
  void aPlayerNotDrawnForSomeStepsInARowIsStillThePairTheScreenFollows() {
    Store.Run run = Engine.run(new CoordinatesScenario(Store.CONSOLE), Capture.ofTimeline(theGame(Play.NOT_ALWAYS_DRAWN)));
    Fact pair = run.board().ofType("on_screen").stream().filter(one -> (Integer) one.proof().evidence().get("x") == X).findFirst().orElseThrow();
    assertTrue((Integer) pair.proof().evidence().get("hidden") > 0, "the changes not shown are counted apart: " + pair);
    assertEquals(List.of("9000 proven"), said(run, "player_x"));
    assertEquals(List.of("9001 proven"), said(run, "player_y"));
  }

  /**
   * Jack the Nipper II: a guardian the keys turn now and then makes a pair, and the player, not drawn at
   * every step, makes none though a person walks him, holding keys and resting as long as they please.
   * The guardian does not move as a person moves it: the player is the column that does, not for sure.
   */
  @Test
  void aPairTheKeysGovernLessThanACellTheyWalkIsNoSurePlayer() {
    Store.Run run = Engine.run(new CoordinatesScenario(Store.CONSOLE), Capture.ofTimeline(theGame(Play.A_GUARDIAN_THE_KEYS_NUDGE)));
    List<String> told = said(run, "player_x");
    assertEquals(1, told.size(), "one player");
    assertTrue(told.get(0).startsWith("9000 ") && !told.get(0).endsWith("proven"), "the column a person walks, not for sure: " + told);
  }

  /**
   * Three Weeks in Paradise: Wally walks the same stretches over and over, and a bird that goes its own
   * way, as irregular as a person, and now and then where the keys send Wally, moves as a person moves it.
   * The keys govern Wally far more: he is the player, but not for sure, as he does not move as a person.
   */
  @Test
  void thePlayerIsWhatTheKeysGovernMostEvenIfABirdMovesMoreLikeAPerson() {
    Store.Run run = Engine.run(new CoordinatesScenario(Store.CONSOLE), Capture.ofTimeline(theGame(Play.A_BIRD)));
    List<String> told = said(run, "player_x");
    assertEquals(1, told.size(), "one player");
    assertTrue(told.get(0).startsWith("9000 ") && !told.get(0).endsWith("proven"), "the column the keys govern most, not for sure: " + told);
  }

  /**
   * Dynamite Dan II: Dan walks behind pillars and tree trunks drawn in front of him. While he is behind,
   * his place goes on step by step and the screen does not change in his box; he shows again where his
   * place says. He is the player for sure: what hid him explains every change the screen did not show.
   */
  @Test
  void aPlayerWhoWalksBehindAPillarIsStillThePairTheScreenFollows() {
    Store.Run run = Engine.run(new CoordinatesScenario(Store.CONSOLE), Capture.ofTimeline(theGame(Play.BEHIND_A_PILLAR)));
    assertEquals(List.of("9000 proven"), said(run, "player_x"));
    assertEquals(List.of("9001 proven"), said(run, "player_y"));
  }

  /**
   * Abu Simbel jumps two ticks after the button goes down: the jump is still the key's doing, and the row
   * is set going by it.
   */
  @Test
  void aJumpThatStartsTwoTicksAfterTheKeyIsSetGoingByIt() {
    Store.Run run = Engine.run(new CoordinatesScenario(Store.CONSOLE), Capture.ofTimeline(theGame(Play.JUMPS_LATE)));
    Fact row = run.board().ofType("governed_by_keys").stream().filter(f -> f.lo() == Y).findFirst().orElseThrow();
    assertTrue((Double) row.proof().evidence().get("set_going") > 0, "the jump key sets the row going: " + row.proof().reason());
  }

  /**
   * A meter at the right edge the walking keys push up and down is governed as much as the player's column,
   * more than his row, which only a jump sets going. With no pair to say which row goes with the column,
   * the player's row is the one whose box with the column the screen changes in: not the meter, drawn
   * far from him.
   */
  @Test
  void thePlayersRowIsTheOneThatGoesWithHisColumnNotTheRowTheKeysMoveMost() {
    Store.Run run = Engine.run(new CoordinatesScenario(Store.CONSOLE), Capture.ofTimeline(theGame(Play.A_METER)));
    assertEquals(List.of("9001"), said(run, "player_y").stream().map(s -> s.substring(0, 4)).toList());
  }

  /**
   * Saboteur's ninja is tall and, in a level of few floors, goes up and down little: his row never goes
   * twice his height away, but further than his height. It is still his row: a box his height away from where he is and was
   * is far enough to move his box to and see the screen not change there, as a pair asks.
   */
  @Test
  void aTallPlayerWhoGoesUpAndDownLittleStillHasARow() {
    Store.Run run = Engine.run(new CoordinatesScenario(Store.CONSOLE), Capture.ofTimeline(theGame(Play.LOW_JUMPS)));
    assertEquals(List.of("9001"), said(run, "player_y").stream().map(s -> s.substring(0, 4)).toList());
  }

  /**
   * Renegade's fighters are some 36 rows tall and walk a street of some 77: as Saboteur's ninja, the player's row never goes
   * twice his height away. A box that touches neither where he is nor where he was is far enough to compare with: moved there
   * the screen does not change, and his column and row are a pair. The guardian's column, which shares no box with him, still
   * pairs with no row of his.
   */
  @Test
  void aTallPlayerInABandNarrowerThanTwiceHisHeightIsStillThePairTheScreenFollows() {
    Store.Run run = Engine.run(new CoordinatesScenario(Store.CONSOLE), Capture.ofTimeline(theGame(Play.LOW_JUMPS)));
    List<String> pairs = run.board().ofType("on_screen").stream().map(Fact::key).toList();
    assertTrue(pairs.contains("9000@9001"), "pairs " + pairs);
    assertTrue(pairs.stream().noneMatch(pair -> pair.equals("9010@9001") || pair.equals("9000@9011")), "pairs " + pairs);
    assertEquals(List.of("9001 proven"), said(run, "player_y"));
  }

  /**
   * Renegade's 128K keys, as recorded, come as two bits each: left and right are CAPS SHIFT with 3 and with 4, CAPS
   * SHIFT held all the way. The column is sent right under the one and left under the other: a step counted under
   * each key held, and not only when one is, says so.
   */
  @Test
  void aColumnWalkedByKeysThatAlwaysComeWithAnotherBitIsSteeredByThem() {
    Store.Run run = Engine.run(new CoordinatesScenario(Store.CONSOLE), Capture.ofTimeline(theGame(Play.WITH_A_SHIFT)));
    Fact column = run.board().ofType("governed_by_keys").stream().filter(f -> f.lo() == X).findFirst().orElseThrow();
    assertTrue((Double) column.proof().evidence().get("steered") > 0.5, column.proof().reason());
    assertEquals(List.of("9000 proven"), said(run, "player_x"));
  }

  /**
   * Finders Keepers keeps the player as the first row of the table its characters are kept in: what
   * chases him goes where he went, as humanly as he does, and a table of things alike is no player. Of
   * the rows of a table the one the keys walk is, and a bird the keys do not walk is not.
   */
  @Test
  void aPlayerKeptInTheTableOfWhatChasesHimIsStillThePlayer() {
    Store.Run run = Engine.run(new CoordinatesScenario(Store.CONSOLE), Capture.ofTimeline(theGame(Play.IN_A_TABLE)));
    assertEquals(List.of("9000 proven"), said(run, "player_x"));
  }

  /**
   * Draconus keeps the row in a byte that goes round: jumping off the top of the screen the player's row is
   * 249..255, a few rows above it, and he is drawn in part. He is on the screen then, not put away.
   */
  @Test
  void aPlayerWhoJumpsPartlyOffTheTopIsStillThePairTheScreenFollows() {
    Store.Run run = Engine.run(new CoordinatesScenario(Store.CONSOLE), Capture.ofTimeline(theGame(Play.ABOVE_THE_TOP)));
    assertEquals(List.of("9000 proven"), said(run, "player_x"));
    assertEquals(List.of("9001 proven"), said(run, "player_y"));
  }

  /**
   * A byte near the player's row that jitters and goes round, 226..255 and 0..22, is no row of his: read going round
   * it is still not followed by the screen, and it pairs with nothing.
   */
  @Test
  void aByteThatGoesRoundButIsNotTheRowPairsWithNothing() {
    Store.Run run = Engine.run(new CoordinatesScenario(Store.CONSOLE), Capture.ofTimeline(theGame(Play.ROUND_JITTER)));
    assertEquals(List.of(), run.board().ofType("on_screen").stream().filter(one -> (Integer) one.proof().evidence().get("y") == AROUND).map(Fact::toString).toList());
    assertEquals(List.of("9001 proven"), said(run, "player_y"));
  }

  /**
   * Draconus keeps the column in a byte, -1 as 255 when the player goes off the left and is drawn cut at column 0, while
   * something at column 31 changes all the time. The column is the byte going round, not its low five bits, which put him at 31.
   */
  @Test
  void aColumnThatGoesRoundOffTheLeftIsReadGoingRoundNotByItsLowBits() {
    Store.Run run = Engine.run(new CoordinatesScenario(Store.CONSOLE), Capture.ofTimeline(theGame(Play.OFF_THE_LEFT)));
    Fact column = run.board().ofType("screen_column").stream().filter(f -> f.lo() == X).findFirst().orElseThrow();
    assertEquals(0, column.proof().evidence().get("slope"), "v, not v & 31: " + column.proof().evidence());
  }

  /**
   * A column and a row kept with a bias, column + 20 and row + 90 or + 130: the numbers cross 31/32 and 191/192 -or
   * 225/226- as the player walks and jumps, and are no place going round. They are still the player's, read v - 20 and v - 90.
   */
  @Test
  void aPlaceKeptWithABiasPastTheEndsOfTheScreenIsStillThePlayer() {
    for (Play play : List.of(Play.KEPT_PAST_191, Play.KEPT_PAST_225)) {
      Store.Run run = Engine.run(new CoordinatesScenario(Store.CONSOLE), Capture.ofTimeline(theGame(play)));
      assertEquals(List.of("9000 proven"), said(run, "player_x"), play.name());
      assertEquals(List.of("9001 proven"), said(run, "player_y"), play.name());
    }
  }

  private static List<String> said(Store.Run run, String type) {
    return run.board().ofType(type).stream().map(f -> String.format("%04X %s", f.lo(), f.proof().holds() ? "proven" : f.proof().reason())).toList();
  }

  /**
   * 1200 ticks: right for a while, left for a while, a jump every so often; one byte of the screen the
   * guardian crosses is kept in a buffer too. When pushed, the player is drawn where he was the tick
   * before, his place is copied as he is drawn, and every 101 ticks the copy holds another word for ten.
   * By address, his two cells hold the address of his place in a copy of the screen at 8000. His column
   * is kept in pixels too, as Wanted: Monty Mole keeps it on screen besides in the room, and, when he only
   * walks, where it was before its last step, as Sir Fred keeps it, and in a slot that holds his column but
   * for some of the times he stands, when it holds the guardian's, as Monty on the Run's FF02 holds something else when he is
   * out of play.
   */
  private enum Play {NOBODY, WALKS, PUSHED, BY_ADDRESS, NOT_ALWAYS_DRAWN, A_GUARDIAN_THE_KEYS_NUDGE, A_BIRD, BEHIND_A_PILLAR, JUMPS_LATE, A_METER, LOW_JUMPS, IN_A_TABLE, ABOVE_THE_TOP, ROUND_JITTER, OFF_THE_LEFT, KEPT_PAST_191, KEPT_PAST_225, WITH_A_SHIFT}

  private static Timeline theGame(Play play) {
    boolean nobodyPlays = play == Play.NOBODY, pushed = play == Play.PUSHED;
    int[] memory = new int[0x10000];
    int x = 10, y = 120, guardian = 3, way = 1, height = 40, fall = 2, rising = 0, drawnX = shownColumn(play, x), drawnY = y;
    keep(memory, play, x, y);
    drawnY = shown(play, y);
    memory[GUARDIAN_X] = guardian;
    memory[GUARDIAN_Y] = height;
    drawPlayer(memory, play, shownColumn(play, x), shown(play, y), 1);
    draw(memory, guardian, height, 1);
    Timeline.Builder builder = new Timeline.Builder("by hand", address -> memory[address]);
    boolean byAPerson = play == Play.A_GUARDIAN_THE_KEYS_NUDGE || play == Play.A_METER || play == Play.IN_A_TABLE;
    int meter = 100;
    int[] was = new int[6000];
    long seed = 12345, held = 0;
    int holding = 0, resting = 0, pixel = x * 8, bird = 120, birdHolding = 0, birdResting = 0, birdWay = 1;
    for (int tick = 0; tick < (byAPerson ? 6000 : 1200); tick++) {
      seed = seed * 6364136223846793005L + 1442695040888963407L;
      int chance = (int) (seed >>> 33);
      if (byAPerson && holding > 0 && --holding == 0)
        resting = chance % 41;
      else if (byAPerson && holding == 0 && (resting == 0 || --resting == 0)) {
        holding = 1 + chance % 60;
        held = chance / 60 % 2 == 0 ? RIGHT : LEFT;
      }
      long walk = byAPerson ? (holding > 0 ? held : 0) : tick / 37 % 3 == 0 ? RIGHT : tick / 37 % 3 == 1 ? LEFT : 0;
      boolean jumps = play == Play.A_METER ? chance % 47 == 0 : tick % 53 == 5 || tick % 61 == 3;
      long keys = nobodyPlays ? 0 : walk | (jumps ? JUMP : 0) | (play == Play.WITH_A_SHIFT && walk != 0 ? SHIFT : 0);
      boolean undrawn = (play == Play.NOT_ALWAYS_DRAWN || play == Play.A_GUARDIAN_THE_KEYS_NUDGE) && tick % 40 >= 10 && tick % 40 < (byAPerson ? 12 : 14)
          || play == Play.BEHIND_A_PILLAR && x >= 12 && x <= 14 || play == Play.A_METER && tick % 400 < 30;
      if (!undrawn)
        drawPlayer(memory, play, drawnX, drawnY, 0);
      draw(memory, guardian, height, 0);
      int wasX = x, wasY = y;
      if (byAPerson) {
        pixel = Math.max(8, Math.min(232, pixel + ((keys & RIGHT) != 0 ? 1 : (keys & LEFT) != 0 ? -1 : 0)));
        x = pixel / 8;
      } else {
        if ((keys & RIGHT) != 0 && x < 29) x++;
        if ((keys & LEFT) != 0 && x > 1) x--;
      }
      if (play == Play.JUMPS_LATE ? (tick >= 2 && (memory[KEYS_TWO_TICKS_AGO] & 1) != 0) && rising == 0 : (keys & JUMP) != 0 && rising == 0) rising = 40;
      if (rising > 0 && play == Play.LOW_JUMPS && rising > 16)
        rising = 16;
      if (rising > 0) y += rising-- > (play == Play.LOW_JUMPS ? 8 : 20) ? -2 : 2;
      if (guardian == 3 || guardian == 20) way = guardian == 3 ? 1 : -1;
      else if (play == Play.A_GUARDIAN_THE_KEYS_NUDGE && tick % 16 == 0 && keys != 0)
        way = (keys & RIGHT) != 0 ? 1 : (keys & LEFT) != 0 ? -1 : way;
      guardian += way;
      if (height == 40 || height == 80) fall = height == 40 ? 2 : -2;
      height += fall;
      if (play == Play.A_BIRD || play == Play.IN_A_TABLE) {
        if (birdHolding > 0 && --birdHolding == 0)
          birdResting = chance % 41;
        else if (birdHolding == 0 && (birdResting == 0 || --birdResting == 0)) {
          birdHolding = 1 + chance % 60;
          birdWay = (keys & RIGHT) != 0 && chance % 3 == 0 ? 1 : (keys & LEFT) != 0 && chance % 3 == 0 ? -1 : chance / 60 % 2 == 0 ? 1 : -1;
        }
        draw(memory, bird / 8, 30, 0);
        bird = Math.max(8, Math.min(232, bird + (birdHolding > 0 ? birdWay : 0)));
        draw(memory, bird / 8, 30, tick + 2);
        memory[BIRD_X] = bird;
        memory[BIRD_Y] = 30 + (tick / 7 % 3);
      }
      if (play == Play.A_METER) {
        draw(memory, 28, meter, 0);
        meter = Math.max(60, Math.min(160, meter + ((keys & RIGHT) != 0 ? 1 : (keys & LEFT) != 0 ? -1 : 0)));
        draw(memory, 28, meter, tick + 2);
        memory[METER] = meter;
      }
      keep(memory, play, x, y);
      if (byAPerson)
        memory[X] = pixel;
      was[tick] = pixel;
      for (int row = 1; play == Play.IN_A_TABLE && row < 4; row++)
        memory[X + row * 0x22] = was[Math.max(0, tick - 5 * row)];
      memory[GUARDIAN_X] = guardian;
      memory[GUARDIAN_Y] = height;
      memory[COUNTER] = tick % 19;
      if (play == Play.ROUND_JITTER)
        memory[AROUND] = y - 110 + (tick * 7 % 13) & 0xFF;
      memory[X_IN_PIXELS] = x * 8 + 4 & 0xFF;
      if (play == Play.WALKS && x != wasX)
        memory[X_WAS] = wasX;
      if (play == Play.WALKS) {
        boolean outOfPlay = tick % 333 >= 300 && tick % 333 < 325;
        memory[SLOT] = outOfPlay ? guardian : x + 1;
        memory[SLOT_Y] = outOfPlay ? height : y;
      }
      if (!undrawn) {
        drawnX = pushed ? wasX : shownColumn(play, x);
        drawnY = pushed ? wasY : shown(play, y);
        drawPlayer(memory, play, drawnX, drawnY, tick + 2);
        if (play == Play.OFF_THE_LEFT)
          draw(memory, 31, 176, tick + 2);
      }
      if (pushed) {
        memory[PUSHED_X] = tick % 101 < 10 ? 31 : drawnX;
        memory[PUSHED_Y] = tick % 101 < 10 ? 0 : drawnY;
      }
      draw(memory, guardian, height, tick + 2);
      memory[BUFFER] = memory[MIRRORED];
      memory[KEYS_TWO_TICKS_AGO] = memory[KEYS_ONE_TICK_AGO];
      memory[KEYS_ONE_TICK_AGO] = (keys & JUMP) != 0 ? 1 : 0;
      builder.sample(keys, tick, address -> memory[address]);
    }
    assertEquals("P", Keys.name(25));
    return builder.build();
  }

  private static void keep(int[] memory, Play play, int x, int y) {
    int address = 0x8000 | screen(x, y) & 0x1FFF;
    int[] bias = play == Play.KEPT_PAST_191 ? new int[]{20, 90} : play == Play.KEPT_PAST_225 ? new int[]{20, 130} : new int[2];
    memory[X] = play == Play.BY_ADDRESS ? address & 0xFF : shownColumn(play, x) + bias[0] & 0xFF;
    memory[Y] = play == Play.BY_ADDRESS ? address >> 8 : shown(play, y) + bias[1] & 0xFF;
  }

  /** the row the player is at on the screen: above the top, the highest jumps, when he walks near it. */
  private static int shown(Play play, int y) {
    return play == Play.ABOVE_THE_TOP ? y - 83 : y;
  }

  private static int screen(int column, int row) {
    return 0x4000 | (row & 0xC0) << 5 | (row & 7) << 8 | (row & 0x38) << 2 | column;
  }

  /** the column the player is at on the screen: one left of it, at -1 kept as 255, when he walks to the left end. */
  private static int shownColumn(Play play, int x) {
    return play == Play.OFF_THE_LEFT ? x - 2 : x;
  }

  /** the player, two bytes wide when he goes off the left, cut where the screen ends. */
  private static void drawPlayer(int[] memory, Play play, int column, int row, int step) {
    for (int at = column; at < column + (play == Play.OFF_THE_LEFT ? 2 : 1); at++)
      if (at >= 0)
        draw(memory, at, row, step);
  }

  /** eight rows of one byte at the column and row, each row with its own pattern, another at every step; 0 rubs it out. */
  private static void draw(int[] memory, int column, int row, int step) {
    for (int line = Math.max(0, row); line < row + 8; line++)
      memory[screen(column, line)] = step == 0 ? 0 : (step * 37 + (line - row) * 11 & 0x7F) | 0x80;
  }
}
