/*
 *
 *  * Copyright (c) 2023-2026 Fernando Damian Petrola
 *  *
 *  * Licensed under the Apache License, Version 2.0 (the "License");
 *  * you may not use this file except in compliance with the License.
 *  * You may obtain a copy of the License at
 *  *
 *  *      http://www.apache.org/licenses/LICENSE-2.0
 *  *
 *  * Unless required by applicable law or agreed to in writing, software
 *  * distributed under the License is distributed on an "AS IS" BASIS,
 *  * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  * See the License for the specific language governing permissions and
 *  * limitations under the License.
 *
 */
package com.fpetrola.z80.scenario;

import com.fpetrola.z80.method.DrawnInAMap;
import com.fpetrola.z80.method.DrawnInAMap.Seen;
import com.fpetrola.z80.method.Timeline;
import com.fpetrola.z80.method.techniques.PlaceInAMap;
import com.fpetrola.z80.method.techniques.PlayerAndRoom;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

/** A place in a map of the game's own is read by the columns and the height of a row it was seen to have, and only where that agrees with the drawing. */
class APlaceKeptWholeInOneCellIsReadTest {
  private static final int CELL = 0x6E2B;

  /** What is seen of a player 16 by 24 in a map that begins there, at some places of it. */
  private static List<Seen> seen(boolean down, int base, int width, int height, int left, int top, int... places) {
    List<Seen> seen = new ArrayList<>();
    for (int place : places)
      seen.add(down ? new Seen(base + place, top + height * (place / width), 24) : new Seen(base + place, left + 8 * (place % width), 16));
    return seen;
  }

  private static PlaceInAMap read(int base, int width, int height, int left, int top) {
    int[] places = {3, width + 9, 2 * width + 1, 3 * width + width - 1, 2 * width + 14, 5};
    return PlaceInAMap.of(new DrawnInAMap(CELL, true, width, height, seen(false, base, width, height, left, top, places), seen(true, base, width, height, left, top, places)));
  }

  private static PlaceInAMap of(List<Seen> across, List<Seen> down) {
    return PlaceInAMap.of(new DrawnInAMap(CELL, true, 32, 24, across, down));
  }

  private static int[] boxOf(PlaceInAMap place, int held) {
    return place.boxIn(address -> address == CELL ? held & 0xff : address == CELL + 1 ? held >> 8 : 0);
  }

  @Test
  void itIsReadWhereItWasDrawnWhateverTheWidthAndTheHeightOfARow() {
    assertArrayEquals(new int[]{7, 2, 16 + 2 * 24, 24}, boxOf(read(0x4000, 32, 24, 0, 16), 0x4000 + 2 * 32 + 7));
    assertArrayEquals(new int[]{1 + 29, 2, 5 * 8, 24}, boxOf(read(0x7345, 30, 8, 8, 0), 0x7345 + 5 * 30 + 29));
    assertArrayEquals(new int[]{4, 2, 3 * 16, 24}, boxOf(read(5, 20, 16, 32, 0), 5 + 3 * 20));
  }

  /** The drawing goes another way than the place, as where the screen scrolls: nothing is read. */
  @Test
  void whatDoesNotAgreeIsNotRead() {
    List<Seen> across = seen(false, 0x4000, 32, 24, 0, 16, 1, 40, 70, 100), down = seen(true, 0x4000, 32, 24, 0, 16, 1, 40, 70, 100);
    List<Seen> still = across.stream().map(seen -> new Seen(seen.held(), 120, 16)).toList();
    assertNull(of(still, down));
    assertNull(of(across, down.stream().map(seen -> new Seen(seen.held(), 90, 24)).toList()));
    assertNull(of(across.subList(0, 2), down), "seen too little");
    assertEquals(0, of(across, down).left());
  }

  @Test
  void aMapIsMadeWithIt() {
    PlaceInAMap place = read(0x4000, 32, 24, 0, 16);
    int[] memory = new int[0x10000];
    Timeline.Builder builder = new Timeline.Builder("by hand", address -> memory[address]);
    for (int tick = 0; tick < 200; tick++) {
      int held = 0x4000 + 32 * (tick / 50) + Math.abs(tick % 60 - 30);
      memory[CELL] = held & 0xff;
      memory[CELL + 1] = held >> 8;
      builder.sample(0, tick, address -> memory[address]);
    }
    Timeline game = builder.build();
    PlayerAndRoom made = PlayerAndRoom.told(game, AKnownPlaceIsReadTest.QUIET, place);
    assertSame(place, made.kept());
    assertEquals(3, place.trail(game, true)[175]);
    assertEquals(25, place.trail(game, false)[175]);
    assertArrayEquals(new int[]{25, 2, 16 + 3 * 24, 24}, place.box(25, 3));
  }
}
