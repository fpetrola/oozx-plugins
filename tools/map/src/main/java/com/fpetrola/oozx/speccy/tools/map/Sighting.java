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

/**
 * Where the player was seen on the screen, frame by frame, for whatever draws over the game: the map
 * that follows the game tells it, the sight on the screen reads it. The two never meet -an effect on the
 * screen is found, not given anything- so this is the one place they share.
 */
public final class Sighting {
  /** How many frames are remembered: ten seconds of play. */
  static final int REMEMBERED = 500;

  /** One sighting: the frame, and the player's box on the screen in pixels -left, top, width, height-, of the 256 by 192. */
  public record Seen(long frame, int left, int top, int width, int height) {
    public double middleX() {
      return left + width / 2.0;
    }

    public double middleY() {
      return top + height / 2.0;
    }
  }

  private static final Seen[] seen = new Seen[REMEMBERED];
  /** The map the game is followed with, the last one made; null while there is none. */
  private static volatile LeapMap map;
  private static int next, count;

  private Sighting() {
  }

  /** The player was seen there in this frame. */
  static synchronized void at(long frame, int left, int top, int width, int height) {
    seen[next] = new Seen(frame, left, top, width, height);
    next = (next + 1) % REMEMBERED;
    count = Math.min(REMEMBERED, count + 1);
  }

  /** Nothing says where the player is any more: what was seen is forgotten, and the map. */
  static synchronized void lost() {
    count = 0;
    map = null;
  }

  /** The map is now this one. */
  static void mapped(LeapMap made) {
    map = made;
  }

  /** The map the game is followed with; null while there is none. */
  public static LeapMap map() {
    return map;
  }

  /** What was seen, the oldest first. */
  public static synchronized java.util.List<Seen> all() {
    java.util.List<Seen> all = new java.util.ArrayList<>(count);
    for (int at = 0; at < count; at++)
      all.add(seen[Math.floorMod(next - count + at, REMEMBERED)]);
    return all;
  }
}
