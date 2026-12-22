package com.fpetrola.z80.analysis;

import com.fpetrola.z80.method.colour.Box;
import com.fpetrola.z80.method.colour.ZoneTag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Phase 3 of the player's full drawing, on hand-built frames: the call that read the colour zone and drew in the player's box,
 * climbed while it still looks like one thing, and every read under it as the drawing's parts.
 */
class ThePlayersCallGathersItsPartsTest {
  private static final ZoneTag ZONE = ZoneTag.parse("B000-B010");
  private final PlayerDrawingSearch search = new PlayerDrawingSearch(new ThingShape(), 0);
  private final FrameAccesses frame = new FrameAccesses();
  private final Invocation root = new Invocation(0, null, -1, 0xFF00, 0);
  private int ordinal = 1;

  private Invocation call(Invocation parent, int routine) {
    return parent.call(routine, routine - 3, 0xFE00, ordinal++);
  }

  private void reads(Invocation by, int from, int count) {
    for (int a = from; a < from + count; a++)
      frame.read(a, by);
  }

  /** every byte of columns [col, col+cols) and rows [row, row+rows), written by the given call. */
  private void draws(Invocation by, int col, int cols, int row, int rows) {
    for (int y = row; y < row + rows; y++)
      for (int c = col; c < col + cols; c++)
        frame.write(screen(c, y), by);
  }

  private static int screen(int col, int y) {
    return 0x4000 | ((y & 0xC0) << 5) | ((y & 7) << 8) | ((y & 0x38) << 2) | col;
  }

  private static Box cells(int col, int cols, int row, int rows) {
    return new Box(col * 8, row, (col + cols) * 8 - 1, row + rows - 1);
  }

  /** draw_obj: its mask, then its graphic, each read and laid on the screen. */
  private Invocation object(Invocation drawAll, int mask, int graphic, int col) {
    Invocation obj = call(drawAll, 0x8100);
    Invocation m = call(obj, 0x8200);
    reads(m, mask, 16);
    draws(m, col, 2, 10, 8);
    Invocation g = call(obj, 0x8300);
    reads(g, graphic, 16);
    draws(g, col, 2, 10, 8);
    return obj;
  }

  @Test
  void thePlayerIsSeparatedFromAnEnemyDrawnByTheSameRoutineAndKeepsItsMask() {
    Invocation drawAll = call(root, 0x8000);
    Invocation player = object(drawAll, 0xA000, 0xB000, 2);
    object(drawAll, 0xA100, 0xB100, 4); // right beside it: together they would still look like one thing

    PlayerDrawing found = search.in(frame, ZONE, cells(2, 2, 10, 8));

    assertSame(player.children().get(1), found.reader());
    assertSame(player, found.object());
    assertEquals(Climb.Stop.SAME_ROUTINE_TWICE, found.stop());
    assertEquals(List.of(new MemoryPart(0xA000, 0xA010, 16, false), new MemoryPart(0xB000, 0xB010, 16, false)), found.parts());
  }

  @Test
  void theClimbStopsBelowACallThatAlsoPaintsTheRoom() {
    Invocation scene = call(root, 0x7000);
    draws(scene, 0, 32, 0, 96);
    Invocation sprite = call(scene, 0x8100);
    reads(sprite, 0xB000, 16);
    draws(sprite, 3, 2, 20, 8);

    PlayerDrawing found = search.in(frame, ZONE, cells(3, 2, 20, 8));

    assertSame(sprite, found.object());
    assertEquals(Climb.Stop.TOO_BIG_OR_SPARSE, found.stop());
  }

  @Test
  void theClimbGoesUpThroughADifferentRoutineAndStopsBelowTheOneThatIsTooBig() {
    Invocation scene = call(root, 0x7000);
    draws(scene, 0, 32, 0, 96);
    Invocation player = call(scene, 0x7800); // the player's routine: one call, its mask and graphic below
    Invocation mask = call(player, 0x8200);
    reads(mask, 0xA000, 16);
    draws(mask, 3, 2, 120, 8);
    Invocation graphic = call(player, 0x8300);
    reads(graphic, 0xB000, 16);
    draws(graphic, 3, 2, 120, 8);

    PlayerDrawing found = search.in(frame, ZONE, cells(3, 2, 120, 8));

    assertSame(graphic, found.reader());
    assertSame(player, found.object());
    assertEquals(Climb.Stop.TOO_BIG_OR_SPARSE, found.stop());
    assertEquals(List.of(new MemoryPart(0xA000, 0xA010, 16, false), new MemoryPart(0xB000, 0xB010, 16, false)), found.parts());
  }

  @Test
  void theClimbStopsBelowACallWhoseDrawingIsTooSparse() {
    Invocation scattered = call(root, 0x7000);
    for (int y = 0; y < 48; y += 16)
      draws(scattered, 0, 1, y, 1); // a few bytes over 8 columns x 48 rows: not one thing
    draws(scattered, 7, 1, 47, 1);
    Invocation sprite = call(scattered, 0x8100);
    reads(sprite, 0xB000, 16);
    draws(sprite, 3, 2, 20, 8);

    PlayerDrawing found = search.in(frame, ZONE, cells(3, 2, 20, 8));

    assertSame(sprite, found.object());
    assertEquals(Climb.Stop.TOO_BIG_OR_SPARSE, found.stop());
  }

  @Test
  void aDrawingLaidInABufferAndCopiedToTheScreenIsFoundByWhoFilledTheBuffer() {
    draws(root, 0, 32, 100, 50); // the room
    Invocation sprite = call(root, 0x8100);
    for (int i = 0; i < 16; i++) {
      frame.read(0xB000 + i, sprite);
      frame.write(0xC000 + i, sprite);
    }
    Invocation blit = call(root, 0x9000);
    for (int i = 0; i < 16; i++) {
      frame.read(0xC000 + i, blit);
      frame.write(screen(2 + i % 2, 10 + i / 2), blit);
    }

    PlayerDrawing found = search.in(frame, ZONE, cells(2, 2, 10, 8));

    assertSame(sprite, found.reader());
    assertEquals(List.of(new MemoryPart(0xB000, 0xB010, 16, false)), found.parts());
  }

  @Test
  void aReadOfWhatTheFrameWroteIsMarkedNotDropped() {
    Invocation drawAll = call(root, 0x8000);
    frame.write(0x6000, drawAll); // the player's position, updated before drawing
    Invocation player = object(drawAll, 0xA000, 0xB000, 2);
    frame.read(0x6000, player);
    frame.read(0x6000, player);
    object(drawAll, 0xA100, 0xB100, 20);

    PlayerDrawing found = search.in(frame, ZONE, cells(2, 2, 10, 8));

    assertEquals(new MemoryPart(0x6000, 0x6001, 2, true), found.parts().get(0));
    assertEquals(3, found.parts().size());
  }

  @Test
  void aSingleCallDrawingEveryoneHasNoCut() {
    Invocation drawAll = call(root, 0x8000);
    reads(drawAll, 0xB000, 16);
    draws(drawAll, 2, 2, 10, 8);
    reads(drawAll, 0xB100, 16);
    draws(drawAll, 20, 2, 100, 8);

    PlayerDrawing found = search.in(frame, ZONE, cells(2, 2, 10, 8));

    assertSame(drawAll, found.object());
    assertEquals(Climb.Stop.NO_CUT, found.stop());
  }

  @Test
  void aReaderThatDrewElsewhereIsNotThePlayer() {
    Invocation sprite = call(root, 0x8100);
    reads(sprite, 0xB000, 16);
    draws(sprite, 20, 2, 100, 8);

    PlayerDrawing found = search.in(frame, ZONE, cells(2, 2, 10, 8));

    assertFalse(found.found());
    assertEquals(List.of(), found.parts());
  }

  @Test
  void theToleranceLetsADrawingJustOutsideTheBoxCount() {
    Invocation sprite = call(root, 0x8100);
    reads(sprite, 0xB000, 16);
    draws(sprite, 2, 2, 20, 8);

    assertFalse(search.in(frame, ZONE, cells(2, 2, 10, 8)).found());
    assertTrue(new PlayerDrawingSearch(new ThingShape(), 4).in(frame, ZONE, cells(2, 2, 12, 5)).found());
  }
}
