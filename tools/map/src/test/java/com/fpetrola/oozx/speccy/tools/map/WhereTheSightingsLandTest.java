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

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** Where the game's screen lands in the window, and what is kept of where the player was seen. */
class WhereTheSightingsLandTest {
  @AfterEach
  void forget() {
    Sighting.lost();
    Sighting.pictured(256, 192);
  }

  @Test
  void withOozxBorderTheScreenIsFourColumnsInAndThreeRowsDown() {
    Sighting.pictured(320, 236);
    double[] placing = Sighting.placing(960, 708);
    assertArrayEquals(new double[]{3, 3, 32, 24}, placing, 1e-9);
  }

  @Test
  void withNoBorderTheScreenIsTheWholePicture() {
    Sighting.pictured(256, 192);
    assertArrayEquals(new double[]{4, 4, 0, 0}, Sighting.placing(1024, 768), 1e-9);
  }

  @Test
  void anyOtherBorderIsTakenAsEven() {
    Sighting.pictured(352, 296);
    assertArrayEquals(new double[]{1, 1, 48, 52}, Sighting.placing(352, 296), 1e-9);
  }

  @Test
  void theLastFiveHundredFramesAreKeptOldestFirst() {
    for (int frame = 0; frame < Sighting.REMEMBERED + 20; frame++)
      Sighting.at(frame, 10, 10, 8, 16, 1);
    List<Sighting.Seen> all = Sighting.all();
    assertEquals(Sighting.REMEMBERED, all.size());
    assertEquals(20, all.get(0).frame());
    assertEquals(Sighting.REMEMBERED + 19, all.get(all.size() - 1).frame());
  }

  @Test
  void theHeatCountsFramesInEachSquareOfTheRoomByTheMiddle() {
    Sighting.at(0, 16, 32, 8, 16, 7);
    Sighting.at(1, 16, 32, 8, 16, 7);
    Sighting.at(2, 0, 0, 8, 8, -1);
    Sighting.at(3, 300, 0, 8, 8, 7);
    Map<Long, int[]> heat = Sighting.heat();
    assertEquals(1, heat.size());
    // middle (20, 40): column 2, row 5
    assertEquals(2, heat.get(7L)[5 * 32 + 2]);
    assertEquals(2, java.util.Arrays.stream(heat.get(7L)).sum());
    heat.get(7L)[0] = 99;
    assertEquals(0, Sighting.heat().get(7L)[0], "a copy is given");
  }

  @Test
  void lostForgetsAll() {
    Sighting.at(0, 16, 32, 8, 16, 7);
    Sighting.lost();
    assertTrue(Sighting.all().isEmpty());
    assertTrue(Sighting.heat().isEmpty());
    assertNull(Sighting.map());
  }
}
