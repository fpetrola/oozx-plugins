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

import com.fpetrola.z80.method.Timeline;
import com.fpetrola.z80.method.techniques.PlayerAndRoom;
import com.fpetrola.z80.method.techniques.PlayerPosition;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Leap after leap, the screen of Three Weeks in Paradise takes now Wally's 6CB6 and 6CB7, now the drawing routine's
 * copy of them, 6CBF and 6CC0: the map is made from one and stays so, but when the keys say otherwise.
 */
class ALeapDoesNotSwapThePlayerForItsCopyTest {
  private static final int X = 0x6CB6, Y = 0x6CB7, COPY_X = 0x6CBF, COPY_Y = 0x6CC0;
  private static final Map<Integer, Integer> COPIES = Map.of(COPY_X, X, COPY_Y, Y);

  @Test
  void leapsThatGoFromTheCellsToTheirCopiesStayOnTheCells() {
    HeldAnswer held = new HeldAnswer();
    assertEquals("6CB6/6CB7", cells(take(held, answer(X, Y), null)));
    assertEquals("6CB6/6CB7", cells(take(held, answer(COPY_X, COPY_Y), null)));
    assertEquals("6CB6/6CB7", cells(take(held, answer(X, Y), null)));
    assertEquals("6CB6/6CB7", cells(take(held, answer(COPY_X, Y), null)));
  }

  @Test
  void leapsThatStartOnTheCopiesGoToTheCellsAndStay() {
    HeldAnswer held = new HeldAnswer();
    assertEquals("6CBF/6CC0", cells(take(held, answer(COPY_X, COPY_Y), null)));
    assertEquals("6CB6/6CB7", cells(take(held, answer(X, Y), null)));
    assertEquals("6CB6/6CB7", cells(take(held, answer(COPY_X, COPY_Y), null)));
  }

  @Test
  void theKeysSayingTheCopiesLetTheMapGoToThem() {
    HeldAnswer held = new HeldAnswer();
    take(held, answer(X, Y), null);
    assertEquals("6CBF/6CC0", cells(take(held, answer(COPY_X, COPY_Y), new KeysFollowed.Player(COPY_X, COPY_Y))));
    assertEquals("6CB6/6CB7", cells(take(held, answer(X, Y), null)), "back from a copy is no loss");
  }

  @Test
  void leapsThatTakeTheColumnForItsCopyAndMoveTheRowKeepTheColumnAndTakeTheRow() {
    HeldAnswer held = new HeldAnswer();
    take(held, answer(X, Y), null);
    for (int leap = 0; leap < 10_000; leap++)
      assertEquals(String.format("6CB6/%04X", 0x9000 + leap % 2), cells(take(held, answer(COPY_X, 0x9000 + leap % 2), null)));
  }

  @Test
  void nothingFoundIsNothingToMakeAMapFrom() {
    assertNull(take(new HeldAnswer(), new PlayerAndRoom(null, new int[0], false), null));
  }

  /** a leap: what the map is made from, held for the next. */
  private static PlayerAndRoom take(HeldAnswer held, PlayerAndRoom found, KeysFollowed.Player byKeys) {
    PlayerAndRoom chosen = held.choose(found, byKeys);
    if (chosen != null)
      held.made(chosen);
    return chosen;
  }

  private static String cells(PlayerAndRoom answer) {
    return String.format("%04X/%04X", answer.kept().xCell(), answer.kept().yCell());
  }

  private static PlayerAndRoom answer(int x, int y) {
    return new PlayerAndRoom(new PlayerPosition.Kept() {
      public int xCell() {
        return x;
      }

      public int yCell() {
        return y;
      }

      public int[] box(int column, int row) {
        return new int[]{column, 1, row, 1};
      }

      public int[] trail(Timeline timeline, boolean ofTheRow) {
        return new int[0];
      }
    }, new int[]{0x6CD8}, true, COPIES);
  }
}
