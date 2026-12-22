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
package com.fpetrola.z80.analysis;

import com.fpetrola.z80.method.colour.Box;
import com.fpetrola.z80.method.colour.ZoneTag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** Phase 4: each frame's drawing is folded in as the frame ends (its calls die then); the parts add up across frames. */
class TheFramesJoinIntoTheWholeDrawingTest {
  private static final ZoneTag ZONE = new ZoneTag(0xB000, 0xB100, ZoneTag.AT_THE_START, false);
  private final PlayerDrawingSearch search = new PlayerDrawingSearch(new ThingShape(), 0);
  private final WholeDrawing whole = new WholeDrawing(2);

  private static int screen(int col, int y) {
    return 0x4000 | ((y & 0xC0) << 5) | ((y & 7) << 8) | ((y & 0x38) << 2) | col;
  }

  private static Box cells(int col, int cols, int row, int rows) {
    return new Box(col * 8, row, (col + cols) * 8 - 1, row + rows - 1);
  }

  /** one frame: draw_all calls draw_obj twice (player with mask + graphic, an enemy); the player's graphic is the given one. */
  private PlayerDrawing frame(int graphic, int playerRows) {
    FrameAccesses frame = new FrameAccesses();
    Invocation root = new Invocation(0, null, -1, 0xFF00, 0);
    Invocation drawAll = root.call(0x8000, 0x7FFD, 0xFE00, 1);
    int ordinal = 2;
    for (int obj = 0; obj < 2; obj++) {
      Invocation o = drawAll.call(0x8100, 0x8003, 0xFD00, ordinal++);
      Invocation m = o.call(0x8200, 0x8103, 0xFC00, ordinal++);
      Invocation g = o.call(0x8300, 0x8106, 0xFC00, ordinal++);
      int mask = obj == 0 ? 0xA000 : 0xA100, gfx = obj == 0 ? graphic : 0xB080;
      for (int i = 0; i < 16; i++) {
        frame.read(mask + i, m);
        frame.read(gfx + i, g);
      }
      int col = obj == 0 ? 2 : 20, rows = obj == 0 ? playerRows : 8;
      for (int y = 10; y < 10 + rows; y++)
        for (int c = col; c < col + 2; c++) {
          frame.write(screen(c, y), m);
          frame.write(screen(c, y), g);
        }
    }
    return search.in(frame, ZONE, cells(2, 2, 10, 8));
  }

  @Test
  void thePartsOfEveryFrameAddUpWithTheFramesTheyWereSeenIn() {
    whole.add(1500, frame(0xB000, 8), cells(2, 2, 10, 8));
    whole.add(1501, frame(0xB000, 8), cells(2, 2, 10, 8));
    whole.add(1502, frame(0xB010, 8), cells(2, 2, 10, 8)); // another animation frame, right after the first

    assertEquals(List.of(
        new WholeDrawing.Part(0xA000, 0xA010, 48, 3, false, false), // frames: the most a byte of it was seen
        new WholeDrawing.Part(0xB000, 0xB020, 48, 2, false, false)), whole.parts());
  }

  @Test
  void aPartSeenInFewFramesIsDoubtfulNotDropped() {
    whole.add(1500, frame(0xB000, 8), cells(2, 2, 10, 8));
    whole.add(1501, frame(0xB000, 8), cells(2, 2, 10, 8));
    whole.add(1502, frame(0xB040, 8), cells(2, 2, 10, 8));

    assertEquals(new WholeDrawing.Part(0xB040, 0xB050, 16, 1, false, true), whole.parts().get(2));
  }

  @Test
  void eachFrameKeepsWhereTheClimbStoppedAndTheDrawingBesideTheColourBox() {
    whole.add(1500, frame(0xB000, 1), cells(2, 2, 10, 8)); // drew one row: much smaller than the colour box
    whole.add(1501, frame(0xB000, 8), cells(2, 2, 10, 8));

    WholeDrawing.Seen first = whole.frames().get(0);
    assertEquals(1500, first.frame());
    assertEquals(Climb.Stop.SAME_ROUTINE_TWICE, first.stop());
    assertEquals(new Box(16, 10, 31, 10), first.drawing());
    assertEquals(cells(2, 2, 10, 8), first.colourBox());
    assertEquals(1.0 / 8, first.coverage(), 1e-9);
    assertEquals(1.0, whole.frames().get(1).coverage(), 1e-9);
    assertEquals(Map.of(Climb.Stop.SAME_ROUTINE_TWICE, 2), whole.stops());
  }

  @Test
  void aFrameWithoutTheDrawingIsCountedButAddsNoParts() {
    whole.add(1500, new PlayerDrawing(), cells(2, 2, 10, 8));

    assertEquals(1, whole.frames().size());
    assertFalse(whole.frames().get(0).found());
    assertEquals(0, whole.found());
    assertEquals(List.of(), whole.parts());
  }

  @Test
  void aReadTheFrameWroteFirstStaysMarkedInTheWhole() {
    FrameAccesses frame = new FrameAccesses();
    Invocation root = new Invocation(0, null, -1, 0xFF00, 0);
    Invocation sprite = root.call(0x8100, 0x7FFD, 0xFE00, 1);
    frame.write(0x6000, root);
    frame.read(0x6000, sprite);
    for (int i = 0; i < 16; i++)
      frame.read(0xB000 + i, sprite);
    for (int y = 10; y < 18; y++)
      frame.write(screen(2, y), sprite);

    whole.add(1500, search.in(frame, ZONE, cells(2, 1, 10, 8)), cells(2, 1, 10, 8));

    assertEquals(new WholeDrawing.Part(0x6000, 0x6001, 1, 1, true, true), whole.parts().get(0));
  }
}
