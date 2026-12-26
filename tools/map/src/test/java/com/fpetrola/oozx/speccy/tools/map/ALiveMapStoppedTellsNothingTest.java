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

import com.fpetrola.oozx.rzx.RzxSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/** A map clipped on starts with nothing of a game before, and once unclipped tells nothing more: no map, no player seen. */
class ALiveMapStoppedTellsNothingTest {
  @AfterEach
  void forget() {
    System.clearProperty(KeysFollowed.OLD);
    Sighting.lost();
  }

  private static LiveMap clippedOn(RzxSession session) {
    return new LiveMap(session.getSpeccy(), new LiveMap.Twins() {
    });
  }

  @Test
  @Timeout(value = 5, unit = TimeUnit.MINUTES)
  void aNewMapForgetsWhatWasSeenOfTheGameBefore() {
    Sighting.at(1, 40, 40, 8, 16, 7);
    long before = Sighting.generation();
    RzxSession session = Mapping.open(DizzyIsMappedTest.RECORDING);
    LiveMap live = clippedOn(session);
    try {
      assertTrue(Sighting.all().isEmpty());
      assertTrue(Sighting.heat().isEmpty());
      assertNotEquals(before, Sighting.generation());
    } finally {
      live.stop();
      session.release();
    }
  }

  @Test
  @Timeout(value = 10, unit = TimeUnit.MINUTES)
  void stoppedNeitherTheMapNorThePlayerIsTold() {
    RzxSession session = Mapping.open(DizzyIsMappedTest.RECORDING);
    System.setProperty(KeysFollowed.OLD, "old");
    LiveMap live = clippedOn(session);
    try {
      for (int frame = 0; frame < 4000 && session.playFrame(); frame++) {
      }
      live.leapAgain();
      assumeTrue(Sighting.map() != null, "the player is found in what was played: " + live.leapsTold());
      for (int frame = 0; frame < 50 && session.playFrame(); frame++) {
      }
      assertFalse(Sighting.all().isEmpty(), "the player is seen while the map is clipped on");
      live.stop();
      assertNull(Sighting.map());
      // a map made after it was stopped -the thread that makes it was already at it- is not told
      live.leapAgain();
      assertNull(Sighting.map(), "a map made after the stop");
      for (int frame = 0; frame < 50 && session.playFrame(); frame++) {
      }
      assertTrue(Sighting.all().isEmpty(), "nothing is seen of a game no longer followed");
    } finally {
      live.stop();
      session.release();
    }
  }
}
