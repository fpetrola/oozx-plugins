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

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Settled by the screen, the keys are followed only to tell a cell of the player from its copy, and once: when they
 * say nothing -Draconus- the recording is not replayed again, each time twice as much was played, for nothing.
 */
class TheKeysAreFollowedOnceWhenSettledTest {
  @Test
  void keysThatSayNothingAreMarkedSo() {
    KeysFollowed keys = new KeysFollowed(null);
    assertFalse(keys.saidNothing());
    keys.answered(null);
    assertTrue(keys.saidNothing());
  }

  @Test
  void keysThatSaySomethingDidNotSayNothing() {
    KeysFollowed keys = new KeysFollowed(null);
    keys.answered(new KeysFollowed.Player(1, 2));
    assertFalse(keys.saidNothing());
  }

  @Test
  void settledWithACopyTheKeysAreAskedUntilTheyAnswer() {
    assertTrue(LiveMap.asksTheKeys(true, true, new KeysFollowed(null)));
  }

  @Test
  void settledWithACopyKeysThatSaidNothingAreNotAskedAgain() {
    KeysFollowed keys = new KeysFollowed(null);
    keys.answered(null);
    assertFalse(LiveMap.asksTheKeys(true, true, keys));
  }

  @Test
  void settledWithNoCopyTheKeysAreNotAsked() {
    assertFalse(LiveMap.asksTheKeys(true, false, new KeysFollowed(null)));
  }

  @Test
  void settledKeysThatAnsweredAreNotAskedAgain() {
    KeysFollowed keys = new KeysFollowed(null);
    keys.answered(new KeysFollowed.Player(1, 2));
    assertFalse(LiveMap.asksTheKeys(true, true, keys));
  }

  @Test
  void notSettledTheKeysAreAskedAsAlwaysEvenIfTheySaidNothing() {
    KeysFollowed keys = new KeysFollowed(null);
    keys.answered(null);
    assertTrue(LiveMap.asksTheKeys(false, false, keys));
  }
}
