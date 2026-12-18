package com.fpetrola.oozx.speccy.tools.map;

import com.fpetrola.z80.method.Timeline;
import com.fpetrola.z80.method.techniques.PlayerPosition;
import org.junit.jupiter.api.Test;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Zynaps: a ship that scrolls, never seen stepping from a place to the next. Where the player got to is then
 * nothing -WaysOut's columns from Integer.MAX_VALUE down to Integer.MIN_VALUE- and the map must still be cut
 * from the screen, not from a column past its edge.
 */
class AGameWithNoStepsIsCutFromTheScreenTest {
  private static final int X = 0x9000, Y = 0x9001, ROOM = 0x9100;

  @Test
  void theMapIsCutFromTheScreenWhenThePlayerNeverSteps() {
    LeapMap map = new LeapMap(still(), new Kept(), ROOM);
    while (map.advance()) {
    }
    int[] from = map.cutFrom();
    assertTrue(from[0] >= 0 && from[0] < 256 && from[1] >= 0 && from[1] < 192, "cut from " + from[0] + "," + from[1]);
    BufferedImage drawn = assertDoesNotThrow(map::drawn);
    assertTrue(drawn.getWidth() > 0 && drawn.getHeight() > 0);
    BufferedImage canvas = new BufferedImage(512, 512, BufferedImage.TYPE_INT_RGB);
    Graphics2D pen = canvas.createGraphics();
    assertDoesNotThrow(() -> map.paint(pen));
    pen.dispose();
  }

  private static Timeline still() {
    int[] memory = new int[0x10000];
    for (int address = 0x5800; address < 0x5B00; address++)
      memory[address] = 0x38;
    memory[X] = 15;
    memory[Y] = 100;
    memory[ROOM] = 1;
    Timeline.Builder builder = new Timeline.Builder("by hand", address -> memory[address]);
    for (int frame = 0; frame < 40; frame++) {
      for (int address = 0x4000; address < 0x5800; address++)
        memory[address] = (address + frame) & 0xFF;
      if (frame % 10 == 9)
        memory[ROOM]++;
      builder.sample(0, frame, address -> memory[address]);
    }
    return builder.build();
  }

  private static final class Kept implements PlayerPosition.Kept {
    public int xCell() {
      return X;
    }

    public int yCell() {
      return Y;
    }

    public int[] box(int x, int y) {
      return new int[]{x, 1, y, 8};
    }

    public int[] trail(Timeline timeline, boolean ofTheRow) {
      return timeline.trail(ofTheRow ? Y : X);
    }
  }
}
