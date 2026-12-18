package com.fpetrola.oozx.speccy.tools.map;

import java.awt.image.BufferedImage;
import java.util.Objects;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/**
 * The game's screen is drawn through the effects that show the map: one that fails leaves the screen as it is, and is
 * not tried again with the same map -the same game, the same map made- until another comes. Its trace is told once.
 */
final class MapGuard {
  private final Supplier<Object> now;
  private Object failedWith;
  private boolean failing;

  /** guarding against the map {@link Sighting} follows, in the game it follows. */
  MapGuard() {
    this(() -> java.util.Arrays.asList(Sighting.generation(), new Identity(Sighting.map())));
  }

  MapGuard(Supplier<Object> now) {
    this.now = now;
  }

  synchronized BufferedImage over(BufferedImage screen, UnaryOperator<BufferedImage> effect) {
    Object map = now.get();
    if (failing && Objects.equals(map, failedWith))
      return screen;
    failing = false;
    try {
      return effect.apply(screen);
    } catch (RuntimeException failed) {
      failing = true;
      failedWith = map;
      System.err.println("the map could not be shown over the game's screen, left out until another map comes:");
      failed.printStackTrace();
      return screen;
    }
  }

  /** a map told by itself, not by what it holds. */
  private record Identity(Object map) {
    @Override
    public boolean equals(Object other) {
      return other instanceof Identity that && that.map == map;
    }

    @Override
    public int hashCode() {
      return System.identityHashCode(map);
    }
  }
}
