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
import com.fpetrola.z80.method.DrawnAt;
import com.fpetrola.z80.method.Timeline;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.OptionalInt;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The cells whose moves are the least to be foretold are tried before the keys are followed; what they say is to check until the keys say it too. */
class TheLeastForetoldAreTriedFirstTest {
  private static final String TO_CHECK = "to check, found by how it moves and not confirmed by the keys";

  @AfterEach
  void asItWas() {
    System.clearProperty(KeysFollowed.UNPREDICTABLE_FIRST);
  }

  @Test
  void theyAreUnlessAskedNotTo() {
    assertTrue(KeysFollowed.unpredictableFirst(0));
    assertFalse(KeysFollowed.unpredictableFirst(3000), "only in the first search: the ones after are by the keys, and confirm it or not");
    System.setProperty(KeysFollowed.UNPREDICTABLE_FIRST, "false");
    assertFalse(KeysFollowed.unpredictableFirst(0));
  }

  @Test
  void copiesAreOneMoveAndAreTriedTogether() {
    int[][] walks = new int[12][];
    Arrays.setAll(walks, seed -> walk(seed < 5 ? 1 : seed));
    assertEquals(12, LeastForetold.cells(played(walks), new RecordCells()).length, "five copies are one of the eight");
  }

  @Test
  void eightMovesAreTried() {
    int[][] walks = new int[12][];
    Arrays.setAll(walks, seed -> walk(seed + 1));
    assertEquals(8, LeastForetold.cells(played(walks), new RecordCells()).length);
  }

  @Test
  void withNoGamePlayedThereAreNone() {
    assertEquals(0, LeastForetold.cells(null, new RecordCells()).length);
  }

  @Test
  void whatTheySayIsToCheckThoughOnePassedAlone() {
    KeysFollowed keys = foundByItsMoves();
    assertEquals(new KeysFollowed.Player(0x9C41, 0x9C40), keys.player());
    assertEquals(TO_CHECK, keys.sureness());
  }

  @Test
  void itIsSureOnceTheKeysSayTheSame() {
    KeysFollowed keys = foundByItsMoves();
    keys.answered(answer(0x9C41, OptionalInt.of(0x9C40), Way.USUAL), 15000);
    assertEquals(new KeysFollowed.Player(0x9C41, 0x9C40), keys.player());
    assertEquals("sure", keys.sureness());
  }

  @Test
  void whatTheKeysSayTakesItsPlaceAndIsTold() {
    KeysFollowed keys = foundByItsMoves();
    keys.answered(answer(0x5B98, OptionalInt.of(0x5B99), Way.USUAL), 15000);
    assertEquals(new KeysFollowed.Player(0x5B98, 0x5B99), keys.player());
    assertEquals("sure", keys.sureness());
    assertTrue(keys.told().contains("in the place of 9C41, found by how it moves"), keys.told());
  }

  @Test
  void theLaterSearchesByTheKeysTakeItsPlaceToo() {
    KeysFollowed keys = foundByItsMoves();
    keys.answered(answer(0xEA5A, OptionalInt.of(0xEA5B), Way.BY_LAPS), 15000);
    assertEquals(new KeysFollowed.Player(0xEA5A, 0xEA5B), keys.player());
  }

  @Test
  void itStaysInDoubtWhenTheKeysSayNothing() {
    KeysFollowed keys = foundByItsMoves();
    keys.answered(new PlayerByTrial.Answer(OptionalInt.empty(), OptionalInt.empty(), DrawnAt.UNKNOWN, DrawnAt.UNKNOWN, 0, "", List.of()), 15000);
    assertEquals(new KeysFollowed.Player(0x9C41, 0x9C40), keys.player());
    assertEquals(TO_CHECK, keys.sureness());
  }

  @Test
  void anotherXTheKeysSayWithoutAYDoesNotTakeItsPlace() {
    KeysFollowed keys = foundByItsMoves();
    keys.answered(answer(0x5B98, OptionalInt.empty(), Way.USUAL), 15000);
    assertEquals(new KeysFollowed.Player(0x9C41, 0x9C40), keys.player());
    assertEquals(TO_CHECK, keys.sureness());
  }

  private static KeysFollowed foundByItsMoves() {
    KeysFollowed keys = new KeysFollowed(null, true, () -> null);
    keys.answered(answer(0x9C41, OptionalInt.of(0x9C40), Way.BY_ITS_MOVES), 3000);
    return keys;
  }

  private static PlayerByTrial.Answer answer(int x, OptionalInt y, Way way) {
    return new PlayerByTrial.Answer(OptionalInt.of(x), y, DrawnAt.UNKNOWN, DrawnAt.UNKNOWN, 1, "", List.of(x), Set.<Doubt>of(), way);
  }

  /** a column walked for as long as one pleases, resting as long as one pleases. */
  private static int[] walk(int seed) {
    Random pleases = new Random(seed);
    int[] values = new int[4000];
    int at = 100, tick = 0;
    while (tick < values.length) {
      int way = pleases.nextBoolean() ? 1 : -1;
      for (int steps = 1 + pleases.nextInt(20); steps > 0 && tick < values.length; steps--)
        values[tick++] = at = Math.floorMod(at + way, 200);
      for (int rest = pleases.nextInt(30); rest > 0 && tick < values.length; rest--)
        values[tick++] = at;
    }
    return values;
  }

  /** a game played where each cell from 9000 on takes those values. */
  private static Timeline played(int[]... cells) {
    int[] memory = new int[0x10000];
    Timeline.Builder builder = new Timeline.Builder("by hand", address -> memory[address]);
    for (int tick = 0; tick < cells[0].length; tick++) {
      for (int cell = 0; cell < cells.length; cell++)
        memory[0x9000 + cell] = cells[cell][tick];
      builder.sample(0, tick, address -> memory[address]);
    }
    return builder.build();
  }
}
