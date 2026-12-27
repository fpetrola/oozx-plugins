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
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.OptionalInt;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A table some cell of which moves more humanly than its records may be none -Dan Dare's-: its record is followed only once the screen shows that it is the player. */
class ATableLeftOutIsFollowedOnceSeenTest {
  private static final int TABLE = 0x9000, SIZE = 6, X = 3, Y = 4, TICKS = 8000;
  private static final Timeline PLAYED = played();
  private final KeysFollowed keys = new KeysFollowed(null, true, () -> PLAYED);
  private int asked;

  @Test
  void unseenTheCellIsACell() {
    look(TABLE + X, false);
    assertEquals(1, asked);
    keys.answered(answer(TABLE + X), 3000);
    assertEquals(new KeysFollowed.Player(TABLE + X, TABLE + Y), keys.player());
    assertFalse(keys.toldByItsRecord());
  }

  @Test
  void seenItIsTheRecordInAnyRowAndIsNotAskedAgain() {
    look(TABLE + X, true);
    keys.answered(answer(TABLE + X), 3000);
    KeysFollowed.Player first = keys.player();
    assertTrue(RecordCells.isOne(first.x()));
    assertEquals("9000+3 9000+4", keys.records().name(first.x()) + " " + keys.records().name(first.y().getAsInt()));
    look(TABLE + SIZE + X, true);
    assertEquals(1, asked, "it was seen already");
    keys.answered(answer(TABLE + SIZE + X), 6000);
    assertEquals(first, keys.player());
  }

  /** That a row of the table is the player only while he is in it says nothing of the record, that passed by itself. */
  @Test
  void whatWasDoubtedOfTheCellIsNotOfARecordThatPassed() {
    look(TABLE + X, true);
    keys.answered(answer(TABLE + X, Doubt.PARTLY_THE_PLAYER, Doubt.FAR_Y), 3000);
    assertEquals("to check, the Y is far from the X", keys.sureness());
  }

  @Test
  void soItIsWhenTheRecordIsSeenAfterTheCellWasTold() {
    keys.answered(answer(TABLE + X, Doubt.PARTLY_THE_PLAYER), 3000);
    assertEquals("to check, the X is the player only part of the time", keys.sureness());
    look(TABLE + X, true);
    assertTrue(keys.toldByItsRecord());
    assertEquals("sure", keys.sureness());
  }

  @Test
  void aRecordThatIsItselfThePlayerOnlyPartOfTheTimeIsStillDoubted() {
    look(TABLE + X, true);
    keys.answered(answer(TABLE + X), 3000);
    keys.answered(answer(keys.player().x(), Doubt.PARTLY_THE_PLAYER), 6000);
    assertEquals("to check, the X is the player only part of the time", keys.sureness());
  }

  @Test
  void aCellOfNoTableIsNotAskedFor() {
    look(0x7000, true);
    assertEquals(0, asked);
  }

  /** The search was of what there was when it began; of so little, Castle Capers's column was not seen to go far enough. */
  @Test
  void aRecordIsLookedAtInAllThatWasPlayedByThen() {
    assertEquals(12660, KeysFollowed.toSeeARecordIn(12660, 3000));
    assertEquals(KeysFollowed.MOST, KeysFollowed.toSeeARecordIn(40000, 3000));
    assertEquals(3000, KeysFollowed.toSeeARecordIn(0, 3000), "a recording that is not being made");
  }

  /** What Dan Dare's false table does: a label that comes and goes in one row, and once in another. */
  @Test
  void aRecordThatIsAlwaysInTheRowOfTheCellIsNotFollowed() {
    Labelled record = new Labelled(TABLE, SIZE, 4, 0, 0);
    int[] memory = new int[0x10000];
    for (int row = 0; row < 4; row++)
      memory[TABLE + row * SIZE] = 9;
    Timeline.Builder builder = new Timeline.Builder("by hand", address -> memory[address]);
    for (int tick = 0; tick < 1000; tick++) {
      memory[TABLE] = tick % 100 < 44 ? 0 : 9;
      memory[TABLE + SIZE] = tick % 100 == 60 ? 0 : 9;
      memory[0x5C00] = tick & 1;
      builder.sample(0, tick, address -> memory[address]);
    }
    assertFalse(CellsFollowed.leavesTheRowOf(builder.build(), record, TABLE + X));
    assertTrue(CellsFollowed.leavesTheRowOf(PLAYED, record, TABLE + X));
    assertTrue(CellsFollowed.leavesTheRowOf(PLAYED, record, TABLE + SIZE + X));
  }

  /** What passes only part of the time is not among those that passed; the record is, and the answer is never silent of how sure it is. */
  @Test
  void aCellThatDidNotPassIsToldAsTheRecordThatDid() {
    look(TABLE + X, true);
    keys.answered(partly(), 3000);
    assertEquals("sure", keys.sureness());
    assertEquals(Certainty.SURE, keys.certainty());
  }

  @Test
  void soItIsWhenTheRecordIsSeenLater() {
    keys.answered(partly(), 3000);
    look(TABLE + X, true);
    assertTrue(keys.toldByItsRecord());
    assertEquals("sure", keys.sureness());
  }

  /** "sure" asks that the X obeys the keys, of a record too: in the place of the cell's doubt goes what its own trial leaves in doubt. */
  @Test
  void aRecordThatHardlyObeysSaysSo() {
    look(TABLE + X, Set.of(Doubt.HARDLY_OBEYS));
    keys.answered(partly(), 3000);
    assertEquals("to check, the X hardly obeys the keys", keys.sureness());
  }

  @Test
  void anotherCellThatPassedIsStillTold() {
    look(TABLE + X, true);
    keys.answered(partly(0x7000), 3000);
    assertEquals("to check, 2 cells passed: 7000 9000+3", keys.sureness());
  }

  private static PlayerByTrial.Answer partly(Integer... passed) {
    return new PlayerByTrial.Answer(OptionalInt.of(TABLE + X), OptionalInt.of(TABLE + Y), DrawnAt.UNKNOWN, DrawnAt.UNKNOWN, 1, "", List.of(passed), Set.of(Doubt.PARTLY_THE_PLAYER), Way.USUAL);
  }

  private void look(int x, boolean seen) {
    look(x, seen ? Set.of() : null);
  }

  private void look(int x, Set<Doubt> itsDoubts) {
    keys.lookForItsRecord(answer(x), (its, cells) -> {
      asked++;
      assertEquals("9000+3", keys.records().name(its));
      return itsDoubts;
    });
  }

  private static PlayerByTrial.Answer answer(int x, Doubt... doubts) {
    return new PlayerByTrial.Answer(OptionalInt.of(x), OptionalInt.of(x + 1), DrawnAt.UNKNOWN, DrawnAt.UNKNOWN, 1, "", List.of(x), Set.of(doubts), Way.USUAL);
  }

  /** four records of six cells: label, two that never matter, the column, the row, a drawing. That labelled 0 walks a little and changes rows with the next all the time; in the third row, nearly always, one that walks more, labelled as the last. */
  private static Timeline played() {
    int[] walks = walked(21, 9, 14, 240), rows = walked(22, 9, 14, 100), more = walked(23, 40, 41, 240);
    int[] memory = new int[0x10000], order = {0, 1, 2, 3};
    Timeline.Builder builder = null;
    for (int tick = 0; tick < TICKS; tick++) {
      int first = tick % 9 == 8 ? 0 : tick % 2000 == 1000 ? 2 : -1;
      if (first >= 0) {
        int its = order[first];
        order[first] = order[first + 1];
        order[first + 1] = its;
      }
      for (int at = 0; at < order.length; at++) {
        int[] record = switch (order[at]) {
          case 0 -> new int[]{0, 7, 9, walks[tick], rows[tick], tick / 3 % 4};
          case 1 -> new int[]{1, 8, 10, 100, 30, 40 + tick / 5 % 4};
          case 2 -> new int[]{5, 9, 11, more[tick], 60, 50 + tick / 5 % 4};
          default -> new int[]{5, 10, 12, 130, 90, 60 + tick / 5 % 4};
        };
        System.arraycopy(record, 0, memory, TABLE + at * SIZE, SIZE);
      }
      memory[0x5C00] = ~tick & 1;
      if (builder == null)
        builder = new Timeline.Builder("by hand", address -> memory[address]);
      builder.sample(0, tick, address -> memory[address]);
    }
    return builder.build();
  }

  private static int[] walked(long seed, int longest, int rests, int last) {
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
        resting = random.nextInt(rests);
        way = random.nextBoolean() ? 1 : -1;
      }
      values[tick] = at;
    }
    return values;
  }
}
