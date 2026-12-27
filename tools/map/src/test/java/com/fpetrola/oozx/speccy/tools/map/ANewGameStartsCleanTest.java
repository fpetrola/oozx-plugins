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

import static org.junit.jupiter.api.Assertions.*;

/** A game left and another taken up: nothing of the first is drawn over the second, even when nothing was drawn in between. */
class ANewGameStartsCleanTest {
  private final BufferedImage screen = new BufferedImage(256, 192, BufferedImage.TYPE_INT_RGB);
  private final ScreenContext context = new ScreenContext();

  @AfterEach
  void forget() {
    Sighting.lost();
    Sighting.pictured(256, 192);
  }

  @Test
  void lostForgetsWhatWasSeenTheHeatAndTheMapAndBeginsAnotherGeneration() {
    Sighting.at(1, 40, 40, 8, 16, 7);
    long first = Sighting.generation();
    Sighting.lost();
    assertTrue(Sighting.all().isEmpty());
    assertTrue(Sighting.heat().isEmpty());
    assertNull(Sighting.map());
    assertNotEquals(first, Sighting.generation());
  }

  @Test
  void theRoomSignNumbersTheRoomsOfTheNewGameFromOne() {
    RoomSign sign = new RoomSign();
    Sighting.known(Certainty.SURE, true);
    Sighting.at(1, 40, 40, 8, 16, 5);
    sign.apply(screen, context);
    Sighting.at(2, 40, 40, 8, 16, 6);
    sign.apply(screen, context);
    assertEquals(2, sign.number());
    // the emulator is closed and another game played: the sign is not drawn in between
    Sighting.lost();
    Sighting.known(Certainty.SURE, true);
    Sighting.at(1, 40, 40, 8, 16, 9);
    sign.apply(screen, context);
    assertEquals(1, sign.number(), "the first room of the new game");
    assertEquals(1, sign.visit(), "come into once in the new game");
  }

  @Test
  void thePlayerSightForgetsThePathsVisitsAndTimeOfTheGameBefore() {
    PlayerSight sight = new PlayerSight();
    for (int frame = 1; frame < 60; frame++) {
      Sighting.at(frame, 40 + frame, 40, 8, 16, frame < 30 ? 5 : 6);
      sight.apply(screen, context);
    }
    assertTrue(sight.roomsGoneInto() > 0);
    Sighting.lost();
    Sighting.at(1, 100, 100, 8, 16, 9);
    sight.apply(screen, context);
    assertEquals(1, sight.roomsGoneInto(), "only the room of the new game");
    assertTrue(sight.framesPlayed() <= 1, "the time played starts again: " + sight.framesPlayed());
  }

  @Test
  void theSlideKeepsNoScreenOfTheGameBefore() {
    RoomSlide slide = new RoomSlide();
    Sighting.known(Certainty.SURE, true);
    for (int frame = 1; frame < 10; frame++) {
      Sighting.at(frame, 240, 60, 8, 16, 1);
      slide.apply(screen, context);
    }
    Sighting.lost();
    Sighting.known(Certainty.SURE, true);
    // the new game begins at the other edge: not a way out of the old room
    Sighting.at(1, 0, 60, 8, 16, 2);
    assertSame(screen, slide.apply(screen, context), "nothing slides in from the game before");
  }
}
