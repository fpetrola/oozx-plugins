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
import java.util.OptionalInt;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * The keys may say the player's X and no Y, when no row is drawn enough with it: the X is kept and used alone, and
 * that there is no Y is never taken for a cell.
 */
class TheKeysMaySayOnlyTheColumnTest {
  private static final int X = 0x9000, Y = 0x9001, OTHER_X = 0x9100, OTHER_Y = 0x9101;

  private static KeysFollowed keysThatSaid(Map<String, Object> chosen) {
    KeysFollowed keys = new KeysFollowed(null);
    keys.answered(KeysFollowed.said(chosen));
    return keys;
  }

  @Test
  void theXAloneIsKept() {
    KeysFollowed keys = keysThatSaid(Map.of("x", X, "y", -1));
    assertEquals(new KeysFollowed.Player(X), keys.player());
    assertEquals(OptionalInt.empty(), keys.player().y());
    assertFalse(keys.saidNothing(), "the X is an answer");
  }

  @Test
  void theXAloneIsWhatTheKeysWrite() {
    assertEquals(Set.of(X), LiveMap.keyWritten(keysThatSaid(Map.of("x", X, "y", -1))));
  }

  @Test
  void bothAreWhatTheKeysWrite() {
    assertEquals(Set.of(X, Y), LiveMap.keyWritten(keysThatSaid(Map.of("x", X, "y", Y))));
  }

  @Test
  void noAnswerIsNoPlayerAndNothingWritten() {
    KeysFollowed keys = keysThatSaid(Map.of());
    assertNull(keys.player());
    assertEquals(Set.of(), LiveMap.keyWritten(keys));
  }

  /** a longer recording has more to tell by: a Y it does not tell does not live on from the shorter one. */
  @Test
  void theSameXAloneLaterTakesTheYBack() {
    KeysFollowed keys = keysThatSaid(Map.of("x", X, "y", Y));
    keys.answered(new KeysFollowed.Player(X));
    assertEquals(new KeysFollowed.Player(X), keys.player());
  }

  @Test
  void noAnswerLaterKeepsTheOneBefore() {
    KeysFollowed keys = keysThatSaid(Map.of("x", X, "y", Y));
    keys.answered(null);
    assertEquals(new KeysFollowed.Player(X, Y), keys.player());
  }

  @Test
  void anotherXAloneIsNotGivenTheYOfTheOneBefore() {
    KeysFollowed keys = keysThatSaid(Map.of("x", X, "y", Y));
    keys.answered(new KeysFollowed.Player(OTHER_X));
    assertEquals(new KeysFollowed.Player(OTHER_X), keys.player());
  }

  @Test
  void aYFoundLaterIsTaken() {
    KeysFollowed keys = keysThatSaid(Map.of("x", X, "y", -1));
    keys.answered(new KeysFollowed.Player(X, Y));
    assertEquals(new KeysFollowed.Player(X, Y), keys.player());
  }

  @Test
  void notSettledTheKeysThatSaidOnlyTheXAreAskedAgain() {
    KeysFollowed keys = keysThatSaid(Map.of("x", X, "y", -1));
    assertTrue(LiveMap.asksTheKeys(false, false, keys));
  }

  @Test
  void settledWithACopyTheKeysThatSaidOnlyTheXAreNotAskedAgain() {
    boolean settled = true, copied = true;
    assertFalse(LiveMap.asksTheKeys(settled, copied, keysThatSaid(Map.of("x", X, "y", -1))));
  }

  @Test
  void theXAloneIsNoPlaceToMakeAMapFrom() {
    PlayerAndRoom byTheScreen = answer(OTHER_X, OTHER_Y);
    assertSame(byTheScreen, LiveMap.withTheKeys(byTheScreen, new KeysFollowed.Player(X), (x, y) -> fail("asked with " + x + " and " + y)));
    assertSame(byTheScreen, LiveMap.withTheKeys(byTheScreen, null, (x, y) -> fail("asked with nothing said")));
  }

  @Test
  void bothMakeAMapWhereTheScreenDoesNotSettleIt() {
    PlayerAndRoom byBoth = answer(X, Y);
    assertSame(byBoth, LiveMap.withTheKeys(answer(OTHER_X, OTHER_Y), new KeysFollowed.Player(X, Y), (x, y) -> x == X && y == Y ? byBoth : null));
  }

  /** the X lets the column go to its copy, and says nothing of the row, which stays. */
  @Test
  void theXAloneLetsOnlyTheColumnGoToItsCopy() {
    HeldAnswer held = new HeldAnswer();
    held.made(answer(X, Y));
    PlayerAndRoom chosen = held.choose(answer(OTHER_X, OTHER_Y), new KeysFollowed.Player(OTHER_X));
    assertEquals(OTHER_X, chosen.kept().xCell());
    assertEquals(Y, chosen.kept().yCell());
  }

  /** where the player is not proven, the other two cells only repeating the first. */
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
    }, new int[]{0x9200}, false, Map.of(OTHER_X, X, OTHER_Y, Y));
  }
}
