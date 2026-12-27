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

import com.fpetrola.oozx.speccy.screen.ScreenContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

/** The sign of a room comes when a player that will hardly turn out to be another goes into it, and only then. */
class TheRoomSignWaitsForASteadyPlayerTest {
  private final RoomSign sign = new RoomSign();
  private final ScreenContext context = new ScreenContext();
  private int frame;

  @AfterEach
  void forget() {
    Sighting.lost();
    Sighting.pictured(256, 192);
  }

  /** Whether the sign is seen while the player is some frames in a room: less than it stays. */
  private boolean seenIn(int room) {
    boolean seen = false;
    for (int still = 0; still < 20; still++) {
      Sighting.at(frame++, 100, 100, 8, 16, room);
      seen |= isDrawn();
    }
    return seen;
  }

  private boolean isDrawn() {
    BufferedImage screen = sign.apply(new BufferedImage(512, 384, BufferedImage.TYPE_INT_RGB), context);
    return Arrays.stream(screen.getRGB(0, 0, 512, 384, null, 0, 512)).anyMatch(rgb -> rgb != 0xff000000);
  }

  @Test
  void whileThePlayerIsLookedForThereIsNoSign() {
    Sighting.known(Certainty.SEARCHING, false);
    assertFalse(seenIn(1));
    assertFalse(seenIn(2));
  }

  @Test
  void anAnswerToCheckHasASignOnlyOnceItIsSteady() {
    Sighting.known(Certainty.TO_CHECK, false);
    assertFalse(seenIn(1));
    assertFalse(seenIn(2));
    Sighting.known(Certainty.TO_CHECK, true);
    assertFalse(seenIn(2));
    assertTrue(seenIn(3));
  }

  @Test
  void gettingSteadyBringsNoLateSignButTheNextRoomDoes() {
    Sighting.known(Certainty.SEARCHING, false);
    seenIn(1);
    Sighting.known(Certainty.SURE, true);
    assertFalse(seenIn(2), "it was in that room before it was sure");
    assertTrue(seenIn(3));
    assertEquals(2, sign.number(), "the one it was in counts");
  }

  @Test
  void theCellsBeingOthersBringsNoSign() {
    Sighting.known(Certainty.SURE, true);
    Sighting.cells(0x5B98, 0x5B99, 0x6000);
    seenIn(1);
    assertTrue(seenIn(2));
    Sighting.cells(0x5B98, 0x5B99, 0x7000);
    assertFalse(seenIn(9));
    assertTrue(seenIn(8));
    assertEquals(2, sign.number(), "numbered again from one");
  }

  @Test
  void theSignGoesAtOnceWhenItIsNoLongerSteady() {
    Sighting.known(Certainty.SURE, true);
    seenIn(1);
    assertTrue(seenIn(2));
    Sighting.known(Certainty.TO_CHECK, false);
    assertFalse(seenIn(2));
  }

  @Test
  void beingSureAgainOfTheSamePlayerGoesOnCounting() {
    Sighting.known(Certainty.TO_CHECK, true);
    seenIn(1);
    seenIn(2);
    Sighting.known(Certainty.SURE, true);
    assertFalse(seenIn(2));
    assertTrue(seenIn(1));
    assertEquals(1, sign.number());
    assertEquals(2, sign.visit());
  }
}
