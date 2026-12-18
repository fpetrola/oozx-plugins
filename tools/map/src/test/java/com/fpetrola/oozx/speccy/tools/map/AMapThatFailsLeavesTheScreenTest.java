package com.fpetrola.oozx.speccy.tools.map;

import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/** An effect over the game's screen that fails with a map leaves the screen as it is, and does not try that map again. */
class AMapThatFailsLeavesTheScreenTest {
  private final BufferedImage screen = new BufferedImage(256, 192, BufferedImage.TYPE_INT_RGB), over = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);

  @Test
  void aFailingMapLeavesTheScreenAndIsNotTriedAgainUntilAnotherComes() {
    AtomicReference<Object> map = new AtomicReference<>("first");
    AtomicInteger tried = new AtomicInteger();
    MapGuard guard = new MapGuard(map::get);
    java.util.function.UnaryOperator<BufferedImage> effect = picture -> {
      tried.incrementAndGet();
      if (map.get().equals("first"))
        throw new java.awt.image.RasterFormatException("x lies outside raster");
      return over;
    };
    assertSame(screen, guard.over(screen, effect), "the screen as it is");
    assertSame(screen, guard.over(screen, effect));
    assertEquals(1, tried.get(), "the failed map is not tried again");
    map.set("second");
    assertSame(over, guard.over(screen, effect), "another map is shown");
    assertEquals(2, tried.get());
  }

  @Test
  void theAreaIsKeptOnTheScreenAxisByAxis() {
    assertArrayEquals(new int[]{2, 20, 8, 151}, LeapMap.onTheScreen(new int[]{2, 20, 8, 151}), "a good area as it is");
    assertArrayEquals(new int[]{0, 31, 8, 191}, LeapMap.onTheScreen(new int[]{-3, 40, 8, 300}), "partly off");
    assertArrayEquals(new int[]{0, 31, 16, 95}, LeapMap.onTheScreen(new int[]{Integer.MAX_VALUE, Integer.MIN_VALUE, 16, 95}), "no columns: all of them, the lines kept");
    assertArrayEquals(new int[]{4, 9, 0, 191}, LeapMap.onTheScreen(new int[]{4, 9, 200, 100}), "no lines: all of them, the columns kept");
  }
}
