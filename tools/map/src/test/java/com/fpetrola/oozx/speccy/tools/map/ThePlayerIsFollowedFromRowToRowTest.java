/*
 * Copyright (c) 2023-2026 Fernando Damian Petrola
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.fpetrola.oozx.speccy.tools.map;

import com.fpetrola.z80.analysis.PlayerByTrial;
import com.fpetrola.z80.analysis.PlayerByTrial.Doubt;
import com.fpetrola.z80.analysis.PlayerByTrial.Way;
import com.fpetrola.z80.analysis.RecordCells;
import com.fpetrola.z80.analysis.RecordCells.Labelled;
import com.fpetrola.z80.method.DrawnAt;
import com.fpetrola.z80.method.Timeline;
import com.fpetrola.z80.method.techniques.PlayerAndRoom;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.OptionalInt;
import java.util.Random;
import java.util.Set;
import java.util.function.IntUnaryOperator;

import static org.junit.jupiter.api.Assertions.*;

/** The player is a record of a table that goes from row to row: a cell of the table found by trial is theirs only while they are in its row, and what is followed is the record. */
class ThePlayerIsFollowedFromRowToRowTest {
  private static final int TABLE = 0x9000, SIZE = 6, X = 3, Y = 4, TICKS = 8000;
  private static final int[] COLUMN = walked(18, 40, 240), ROW = walked(19, 15, 100);
  private static final int[][] ROWS = rows();
  private static final Timeline PLAYED = played();

  @Test
  void theCellsOfAnyRowAreOnePlayer() {
    KeysFollowed keys = answered(TABLE + X, TABLE + Y);
    KeysFollowed.Player first = keys.player();
    keys.answered(answer(TABLE + 2 * SIZE + X, TABLE + 2 * SIZE + Y), 6000);
    assertEquals(first, keys.player(), "in another row it is the same");
    assertTrue(keys.isSteady(), "and two searches said it");
    assertTrue(keys.told().startsWith("9000+3 and 9000+4 in 6000 frames"), keys.told());
  }

  @Test
  void thoseOfSeveralRowsThatPassAreOneCell() {
    KeysFollowed keys = new KeysFollowed(null, true, () -> PLAYED);
    keys.answered(new PlayerByTrial.Answer(OptionalInt.of(TABLE + X), OptionalInt.of(TABLE + Y), DrawnAt.UNKNOWN, DrawnAt.UNKNOWN, 1, "",
        List.of(TABLE + X, TABLE + SIZE + X), Set.<Doubt>of(), Way.USUAL), 3000);
    assertEquals("sure", keys.sureness());
  }

  /** With little played there may be no table yet, and then what was a cell is the record that was there. */
  @Test
  void whoWasACellIsTheRecordOnceThereIsATable() {
    Timeline[] played = {PLAYED.first(20)};
    KeysFollowed keys = new KeysFollowed(null, true, () -> played[0]);
    keys.answered(answer(TABLE + X, TABLE + Y), 3000);
    assertEquals(new KeysFollowed.Player(TABLE + X, TABLE + Y), keys.player());
    played[0] = PLAYED;
    keys.answered(answer(TABLE + SIZE + X, TABLE + SIZE + Y), 6000);
    assertEquals("9000+3 and 9000+4", keys.records().name(keys.player().x()) + " and " + keys.records().name(keys.player().y().getAsInt()));
    assertTrue(keys.isSteady(), "the same was said twice");
  }

  /** Without waiting for another search: the one under way may take long. */
  @Test
  void whoWasACellIsTheRecordAsSoonAsMoreWasPlayed() {
    Timeline[] played = {PLAYED.first(20)};
    KeysFollowed keys = new KeysFollowed(null, true, () -> played[0]);
    keys.answered(answer(TABLE + X, TABLE + Y), 3000);
    assertFalse(keys.toldByItsRecord());
    played[0] = PLAYED;
    assertTrue(keys.toldByItsRecord());
    assertEquals("9000+3 and 9000+4", keys.records().name(keys.player().x()) + " and " + keys.records().name(keys.player().y().getAsInt()));
    assertEquals("sure", keys.sureness());
    assertFalse(keys.toldByItsRecord(), "nothing new");
  }

  @Test
  void aYNotSeenIsToCheckAndSaysWhy() {
    KeysFollowed keys = new KeysFollowed(null, true, () -> PLAYED);
    keys.answered(answerOfX(TABLE + X), 3000);
    KeysFollowed.Player alone = keys.player();
    PlayerByTrial.Answer was = answerOfX(alone.x()), found = new PlayerByTrial.Answer(was.x(), OptionalInt.of(alone.x() + 1), DrawnAt.UNKNOWN, DrawnAt.UNKNOWN, 0, "", was.passed(), Set.of(Doubt.OF_ITS_RECORD), Way.USUAL);
    keys.withItsY(new KeysFollowed.Player(1), was, found, 3000);
    assertEquals(alone, keys.player(), "the player is another by now");
    keys.withItsY(alone, was, found, 3000);
    assertEquals(OptionalInt.of(alone.x() + 1), keys.player().y());
    assertEquals("to check, the Y is its record's by how it moves and was not seen on the screen", keys.sureness());
    assertFalse(keys.isSteady());
  }

  @Test
  void aTableSaidToBeginElsewhereIsTheSame() {
    Labelled first = new Labelled(TABLE, SIZE, 4, 0, 0), later = new Labelled(TABLE - 2, SIZE, 4, 2, 0);
    assertTrue(CellsFollowed.isTheSame(PLAYED, first, later));
    assertFalse(CellsFollowed.isTheSame(PLAYED, first, new Labelled(TABLE, SIZE, 4, 0, 1)), "another record");
  }

  @Test
  void whatWasSeenStaysWhenTheSameCellsAreToldInAnotherWay() {
    Sighting.lost();
    Sighting.cells(1, 2, 3);
    long generation = Sighting.generation();
    Sighting.renamed(0x10001, 0x10002);
    Sighting.cells(0x10001, 0x10002, 3);
    assertEquals(generation, Sighting.generation());
    Sighting.cells(0x10001, 0x10003, 3);
    assertNotEquals(generation, Sighting.generation());
    Sighting.lost();
  }

  @Test
  void aPlayerInNoTableIsACell() {
    assertEquals(new KeysFollowed.Player(0x7000, 0x7001), answered(0x7000, 0x7001).player());
  }

  @Test
  void whatIsReadIsTheRecordWhereverItIs() {
    KeysFollowed keys = answered(TABLE + X, TABLE + Y);
    CellsFollowed follows = CellsFollowed.of(PLAYED, keys.player(), keys.records());
    int x = follows.cell(keys.player().x()), y = follows.cell(keys.player().y().getAsInt());
    assertArrayEquals(COLUMN, follows.timeline().trail(x));
    assertArrayEquals(ROW, follows.timeline().trail(y));
    assertEquals(keys.player().x(), follows.told(x));
    assertEquals(0x7000, follows.told(0x7000));

    PlayerAndRoom told = PlayerAndRoom.told(follows.timeline(), Deduced.QUIET, x, y, new DrawnAt(1, 0, 16), new DrawnAt(1, 0, 16));
    assertNotNull(told.kept());
    for (int tick : new int[]{0, 1000, 4321, TICKS - 1}) {
      IntUnaryOperator memory = follows.in(memoryAt(tick));
      assertEquals(COLUMN[tick], memory.applyAsInt(x));
      assertEquals(ROW[tick], told.kept().boxIn(memory)[2]);
    }
  }

  @Test
  void withoutItsLabelThereIsNoPlace() {
    KeysFollowed keys = answered(TABLE + X, TABLE + Y);
    CellsFollowed follows = CellsFollowed.of(PLAYED, keys.player(), keys.records());
    assertNull(follows.in(address -> 0), "in every row");
    assertNull(follows.in(address -> 77), "in none");
  }

  @Test
  void theCellsOfTheMemoryAreReadAsTheyAre() {
    CellsFollowed follows = CellsFollowed.of(PLAYED, new KeysFollowed.Player(0x7000, 0x7001), new RecordCells());
    assertSame(PLAYED, follows.timeline());
    IntUnaryOperator memory = address -> 5;
    assertSame(memory, follows.in(memory));
  }

  private static KeysFollowed answered(int x, int y) {
    KeysFollowed keys = new KeysFollowed(null, true, () -> PLAYED);
    keys.answered(answer(x, y), 3000);
    return keys;
  }

  private static PlayerByTrial.Answer answer(int x, int y) {
    return new PlayerByTrial.Answer(OptionalInt.of(x), OptionalInt.of(y), DrawnAt.UNKNOWN, DrawnAt.UNKNOWN, 1, "", List.of(x), Set.<Doubt>of(), Way.USUAL);
  }

  private static PlayerByTrial.Answer answerOfX(int x) {
    return new PlayerByTrial.Answer(OptionalInt.of(x), OptionalInt.empty(), DrawnAt.UNKNOWN, DrawnAt.UNKNOWN, 1, "", List.of(x), Set.<Doubt>of(), Way.USUAL);
  }

  private static IntUnaryOperator memoryAt(int tick) {
    return address -> address >= TABLE && address < TABLE + ROWS[tick].length ? ROWS[tick][address - TABLE] : 0;
  }

  /** four records of six cells: label, two that never matter, the column, the row, a drawing; every so often two change rows. The player's is labelled 0. */
  private static int[][] rows() {
    int[][] rows = new int[TICKS][4 * SIZE];
    int[] order = {0, 1, 2, 3};
    Random random = new Random(20);
    for (int tick = 0; tick < TICKS; tick++) {
      if (tick % 9 == 8) {
        int one = random.nextInt(3), its = order[one];
        order[one] = order[one + 1];
        order[one + 1] = its;
      }
      for (int at = 0; at < order.length; at++) {
        int who = order[at];
        int[] record = who == 0 ? new int[]{0, 7, 9, COLUMN[tick], ROW[tick], tick / 3 % 4}
            : new int[]{who, 7 + who, 9 + who, 100 + Math.abs(tick % 200 % (20 * who) - 10 * who), 30 * who, 40 + tick / 5 % 4};
        System.arraycopy(record, 0, rows[tick], at * SIZE, SIZE);
      }
    }
    return rows;
  }

  private static int[] walked(long seed, int longest, int last) {
    Random random = new Random(seed);
    int[] values = new int[TICKS];
    int holding = 0, resting = 0, way = 1, at = last / 2;
    for (int tick = 0; tick < values.length; tick++) {
      if (holding > 0) {
        holding--;
        at = Math.floorMod(at + way, last + 1);
      } else if (resting > 0)
        resting--;
      else {
        holding = 1 + random.nextInt(longest);
        resting = random.nextInt(41);
        way = random.nextBoolean() ? 1 : -1;
      }
      values[tick] = at;
    }
    return values;
  }

  private static Timeline played() {
    int[] memory = new int[0x10000];
    System.arraycopy(ROWS[0], 0, memory, TABLE, ROWS[0].length);
    Timeline.Builder builder = new Timeline.Builder("by hand", address -> memory[address]);
    for (int tick = 0; tick < TICKS; tick++) {
      System.arraycopy(ROWS[tick], 0, memory, TABLE, ROWS[tick].length);
      memory[0x5C00] = ~tick & 1;
      builder.sample(0, tick, address -> memory[address]);
    }
    return builder.build();
  }
}
