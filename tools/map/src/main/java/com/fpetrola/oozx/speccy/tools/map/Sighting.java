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
 * <p>
 * It is global: one game at a time. Two machines mapped at once would tread on each other, and a map
 * started on one forgets what was seen of the other.
 */
public final class Sighting {
  /** How many frames are remembered: ten seconds of play. */
  static final int REMEMBERED = 500;

  /** One sighting: the frame, the player's box on the screen in pixels -left, top, width, height-, of the 256 by 192, and the room: what its cells held, -1 when nothing tells it. */
  public record Seen(long frame, int left, int top, int width, int height, long room) {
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
  /** Which game -which following of one- what is seen belongs to: a new one each time it is lost, or followed by other cells, so what drew the last one lets it go. */
  private static volatile long generation;

  /** Which game what is seen now belongs to; another than before means everything kept of the last one goes. */
  public static long generation() {
    return generation;
  }

  private Sighting() {
  }

  /** The player was seen there in this frame. */
  static synchronized void at(long frame, int left, int top, int width, int height, long room) {
    seen[next] = new Seen(frame, left, top, width, height, room);
    if (room >= 0) {
      int column = (int) Math.floor((left + width / 2.0) / 8), row = (int) Math.floor((top + height / 2.0) / 8);
      if (column >= 0 && column < 32 && row >= 0 && row < 24)
        heat.computeIfAbsent(room, nothing -> new int[768])[row * 32 + column]++;
    }
    next = (next + 1) % REMEMBERED;
    count = Math.min(REMEMBERED, count + 1);
  }

  /** How many frames the player spent in each square of eight by eight of each room, by the room's number as the map has it. */
  private static final java.util.Map<Long, int[]> heat = new java.util.HashMap<>();

  /** How many frames the player spent in each square of eight by eight of each room: a copy, by the room's number. */
  public static synchronized java.util.Map<Long, int[]> heat() {
    java.util.Map<Long, int[]> copy = new java.util.HashMap<>();
    heat.forEach((room, squares) -> copy.put(room, squares.clone()));
    return copy;
  }

  /** Nothing says where the player is any more: what was seen is forgotten, and the map. */
  static synchronized void lost() {
    forget();
    cells = null;
    certainty = Certainty.SEARCHING;
    steady = false;
    map = null;
  }

  /** What was seen is let go, here and by whatever keeps something of it. */
  private static void forget() {
    generation++;
    count = 0;
    next = 0;
    heat.clear();
  }

  /** How big the picture the window shows is before it is scaled: the screen alone, 256 by 192, unless the border is shown. */
  private static volatile int pictureWide = 256, pictureHigh = 192;

  /** The picture the window shows is this big before it is scaled. */
  static void pictured(int wide, int high) {
    pictureWide = wide;
    pictureHigh = high;
  }

  /** The picture oozx shows with the border: 320 by 236, the screen four columns in and three rows down -the border below is thinner than above-. */
  static final int BORDERED_WIDE = 320, BORDERED_HIGH = 236, BORDERED_LEFT = 32, BORDERED_TOP = 24;

  /**
   * Where a pixel of the game's screen lands in a window this big: how many window pixels a screen pixel
   * is across and down, and where the screen's corner is in pixels of the picture: where oozx draws it in
   * its bordered picture, or in the middle of a picture of any other size.
   */
  public static double[] placing(int windowWide, int windowHigh) {
    int wide = pictureWide, high = pictureHigh;
    boolean oozx = wide == BORDERED_WIDE && high == BORDERED_HIGH;
    return new double[]{windowWide / (double) wide, windowHigh / (double) high, oozx ? BORDERED_LEFT : (wide - 256) / 2.0, oozx ? BORDERED_TOP : (high - 192) / 2.0};
  }

  /** The map is now this one. */
  static void mapped(LeapMap made) {
    map = made;
  }

  /** The map is followed by these cells: the player's, and those that tell the room. When they were others, what was seen by them is forgotten: it may be of anybody. */
  static synchronized void cells(int x, int y, int... room) {
    int[] now = java.util.stream.IntStream.concat(java.util.stream.IntStream.of(x, y), java.util.Arrays.stream(room)).toArray();
    if (cells != null && !java.util.Arrays.equals(cells, now))
      forget();
    cells = now;
  }

  /** The same cells of the player are told by other numbers: what was seen by them stays. */
  static synchronized void renamed(int x, int y) {
    if (cells != null) {
      cells = cells.clone();
      cells[0] = x;
      cells[1] = y;
    }
  }

  private static int[] cells;
  /** How sure who the player is, and whether it is enough for what they do -leaving a room- to be believed. */
  private static volatile Certainty certainty = Certainty.SEARCHING;
  private static volatile boolean steady;

  static synchronized void known(Certainty now, boolean holds) {
    certainty = now;
    steady = holds;
  }

  /** How sure it is that who is seen is the player. */
  public static Certainty certainty() {
    return certainty;
  }

  /** Whether the player will hardly turn out to be another: sure, or said twice with no doubt of who it is. */
  public static boolean isSteady() {
    return steady;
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
