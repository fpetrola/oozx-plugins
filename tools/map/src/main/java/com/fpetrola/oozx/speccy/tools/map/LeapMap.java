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
package com.fpetrola.oozx.speccy.tools.map;

import com.fpetrola.z80.method.Timeline;
import com.fpetrola.z80.method.techniques.PlayerPosition;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * THE MAP BY THE PLAYER'S LEAPS, with no memory of the room: when the column or the row goes from one
 * end of its range to the other, having last stepped towards that end, a room was left by that side,
 * and the next one is the square beside it -unless it is the room just left, which is a world that
 * goes round inside one screen-. When the whole screen is drawn again with no such leap -a death, a
 * door, a teleport- nothing says where the room lies: it is the square whose picture this one's is,
 * or the first of a new block. A room come into by a side that is a known room elsewhere is that
 * room, and when it was known in another block the two blocks are one space and are put together.
 * A side that leads onto a square holding another room starts a new block too: the game's rooms do
 * not lie on one grid there.
 *
 * <p>A room is known by what stood still while it was stayed in, inside where the game is played:
 * as far as the player ever gets, with what is drawn of them. The rest of the screen is a panel.
 *
 * <p>It goes a tick at a time, so the map can be watched being made, and beyond the recording it was
 * made from it follows the game as it is played.
 */
public final class LeapMap {
  /** A room's place: which block, and where in it. */
  public record Square(int block, int x, int y) {
  }

  /** Ticks a room has to be stayed in to be known by its picture: fewer, and it is still being drawn. */
  private static final int SETTLED = 5;
  /** Pixel bytes changed in a tick from which the whole screen was drawn again. */
  private static final int REDRAWN = 1024;
  /** The share of what stood still in two stays that has to be the same for them to be one room. */
  private static final double ALIKE = 0.7;

  private final Timeline timeline;
  private final PlayerPosition.Kept kept;
  private final int ticks;
  private final int[] column, row, across, down;
  private final boolean[] left;
  private final int[] area;
  private final Map<Square, int[]> known = new LinkedHashMap<>();
  private final Map<Square, byte[]> shown = new LinkedHashMap<>();
  private final byte[] display = new byte[Screens.SCREEN];
  private final boolean[] moved = new boolean[Screens.BITMAP];
  private Square now = new Square(0, 0, 0), cameFrom = now;
  private int tick = 1, blocks = 1, entered, changes;
  private boolean bySide = true;
  private int bySides, joined, clashes, wentRound, backToKnown;
  /** What following the game live goes on from: the ends of the player's range, where they were last and which way they last stepped. */
  private final int[] least, most;
  private int lastColumn, lastRow, goingAcross, goingDown;
  /** By the screen itself: a room's picture is painted once, and a room seen again has another screen. */
  private final Map<byte[], BufferedImage> painted = new java.util.IdentityHashMap<>();

  public LeapMap(Timeline timeline, PlayerPosition.Kept kept) {
    this.timeline = timeline;
    this.kept = kept;
    ticks = timeline.ticks();
    column = new int[ticks];
    row = new int[ticks];
    across = new int[ticks];
    down = new int[ticks];
    left = new boolean[ticks];
    int[] xs = timeline.trail(kept.xCell()), ys = timeline.trail(kept.yCell()), pixels = new int[ticks];
    least = new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE};
    most = new int[]{Integer.MIN_VALUE, Integer.MIN_VALUE};
    for (int at = 0; at < ticks; at++) {
      int[] box = kept.box(xs[at], ys[at]);
      column[at] = box[0];
      row[at] = box[2];
      for (int change = timeline.firstChange(at); change < timeline.firstChange(at + 1) && timeline.address(change) < 0x5800; change++)
        pixels[at]++;
      if (at > 0 && stepped(at)) {
        least[0] = Math.min(least[0], column[at]);
        most[0] = Math.max(most[0], column[at]);
        least[1] = Math.min(least[1], row[at]);
        most[1] = Math.max(most[1], row[at]);
      }
    }
    int[] size = kept.box(xs[0], ys[0]);
    area = new int[]{Math.max(0, least[0]), Math.min(31, most[0] + size[1] - 1), Math.max(0, least[1]) & ~7, Math.min(191, most[1] + size[3] - 1) | 7};
    for (int at = 1; at < ticks; at++) {
      int sideways = leap(column[at - 1], column[at], least[0], most[0]), upOrDown = leap(row[at - 1], row[at], least[1], most[1]);
      // a way out is walked out by: the last step taken along it went towards the side left by
      if (sideways != 0 && sideways != goingAcross || upOrDown != 0 && upOrDown != goingDown)
        sideways = upOrDown = 0;
      if (Math.abs(column[at] - column[at - 1]) <= 2 && column[at] != column[at - 1])
        goingAcross = Integer.signum(column[at] - column[at - 1]);
      if (Math.abs(row[at] - row[at - 1]) < 16 && row[at] != row[at - 1])
        goingDown = Integer.signum(row[at] - row[at - 1]);
      if (sideways != 0 ^ upOrDown != 0) {
        across[at] = sideways;
        down[at] = upOrDown;
        left[at] = true;
      }
    }
    for (int at = 1; at < ticks; at++) {
      boolean aLeapNear = false;
      for (int around = Math.max(0, at - 8); around <= Math.min(ticks - 1, at + 8); around++)
        aLeapNear |= across[around] != 0 || down[around] != 0;
      if (pixels[at] > REDRAWN && pixels[at - 1] <= REDRAWN && !aLeapNear)
        left[at] = true;
    }
    for (int address = Timeline.FROM; address < Timeline.FROM + Screens.SCREEN; address++)
      display[address - Timeline.FROM] = (byte) timeline.initial(address);
    lastColumn = ticks == 0 ? 0 : column[ticks - 1];
    lastRow = ticks == 0 ? 0 : row[ticks - 1];
  }

  /**
   * The game goes on beyond what was recorded when this was made: the player is at this column and
   * row and the screen is this one. A side left by puts the room beside on the map at once, with the
   * screen as it is; what only the whole recording tells -a room come back to, two blocks that are
   * one- waits for the map made again from it.
   */
  public synchronized void followed(int nowColumn, int nowRow, byte[] screen) {
    int sideways = leap(lastColumn, nowColumn, least[0], most[0]), upOrDown = leap(lastRow, nowRow, least[1], most[1]);
    if (sideways != 0 && sideways != goingAcross || upOrDown != 0 && upOrDown != goingDown)
      sideways = upOrDown = 0;
    if (Math.abs(nowColumn - lastColumn) <= 2 && nowColumn != lastColumn)
      goingAcross = Integer.signum(nowColumn - lastColumn);
    if (Math.abs(nowRow - lastRow) < 16 && nowRow != lastRow)
      goingDown = Integer.signum(nowRow - lastRow);
    if (sideways != 0 ^ upOrDown != 0) {
      shown.put(now, display.clone());
      now = new Square(now.block, now.x + sideways, now.y + upOrDown);
      bySides++;
      changes++;
    }
    lastColumn = nowColumn;
    lastRow = nowRow;
    System.arraycopy(screen, 0, display, 0, display.length);
  }


  private boolean stepped(int at) {
    return Math.abs(column[at] - column[at - 1]) <= 2 && Math.abs(row[at] - row[at - 1]) < 16 && (column[at] != column[at - 1] || row[at] != row[at - 1]);
  }

  /** +1 when the place goes from the far end of its range to the near one -left by the far side-, -1 the other way, 0 otherwise, and when the player never went that way at all. */
  private static int leap(int from, int to, int least, int most) {
    if (most <= least)
      return 0;
    int margin = (most - least) / 4;
    return from >= most - margin && to <= least + margin ? 1 : from <= least + margin && to >= most - margin ? -1 : 0;
  }

  /** One more tick of the game; false when there are none left. */
  public synchronized boolean advance() {
    if (tick > ticks)
      return false;
    if (tick == ticks || left[tick]) {
      settle();
      if (tick < ticks) {
        bySide = across[tick] != 0 || down[tick] != 0;
        bySides += bySide ? 1 : 0;
        cameFrom = now;
        now = new Square(now.block, now.x + across[tick], now.y + down[tick]);
        entered = tick;
      }
    }
    if (tick < ticks) {
      // the room is drawn in the first ticks of the stay; what changes after that is something moving in it
      if (tick - entered == SETTLED - 1)
        Arrays.fill(moved, false);
      for (int change = timeline.firstChange(tick); change < timeline.firstChange(tick + 1) && timeline.address(change) < Timeline.FROM + Screens.SCREEN; change++) {
        int offset = timeline.address(change) - Timeline.FROM;
        display[offset] = (byte) timeline.value(change);
        if (offset < Screens.BITMAP)
          moved[offset] = true;
      }
    }
    tick++;
    return true;
  }

  /** The stay that ends here is given its square, by the picture it leaves. */
  private void settle() {
    if (tick - entered < SETTLED) {
      if (bySide && !shown.containsKey(now))
        keep();
      return;
    }
    int[] picture = new int[Screens.BITMAP];
    for (int offset = 0; offset < picture.length; offset++)
      picture[offset] = moved[offset] ? -1 : display[offset] & 0xff;
    if (bySide && known.containsKey(cameFrom) && alike(known.get(cameFrom), picture)) {
      now = cameFrom;
      wentRound++;
    }
    Square here = now, same = known.containsKey(here) && alike(known.get(here), picture) ? here : null;
    for (Map.Entry<Square, int[]> square : known.entrySet())
      if (same == null && alike(square.getValue(), picture))
        same = square.getKey();
    if (same != null && bySide && same.block != here.block && fits(here.block, same.block, same.x - here.x, same.y - here.y)) {
      move(here.block, same.block, same.x - here.x, same.y - here.y);
      joined++;
    }
    if (same != null) {
      backToKnown += same.equals(here) ? 0 : 1;
      now = same;
    } else if (!bySide || known.containsKey(here)) {
      clashes += bySide ? 1 : 0;
      now = new Square(blocks++, 0, 0);
    }
    known.put(now, picture);
    keep();
    changes++;
  }

  private void keep() {
    shown.put(now, display.clone());
    changes++;
  }

  /** whether a block moved by so much fits another: no square of the one lands on a square of the other that holds another room. */
  private boolean fits(int moving, int onto, int byX, int byY) {
    for (Map.Entry<Square, int[]> square : known.entrySet()) {
      int[] there = square.getKey().block == moving ? known.get(new Square(onto, square.getKey().x + byX, square.getKey().y + byY)) : null;
      if (there != null && !alike(there, square.getValue()))
        return false;
    }
    return true;
  }

  private void move(int moving, int onto, int byX, int byY) {
    for (Map<Square, ?> rooms : new Map[]{known, shown}) {
      Map<Square, Object> placed = new LinkedHashMap<>();
      rooms.forEach((square, room) -> placed.put(square.block == moving ? new Square(onto, square.x + byX, square.y + byY) : square, room));
      ((Map<Square, Object>) rooms).clear();
      ((Map<Square, Object>) rooms).putAll(placed);
    }
  }

  /** whether two pictures are one room: of what stood still in both and either has something in, inside where the game is played. */
  private boolean alike(int[] one, int[] other) {
    int drawn = 0, same = 0;
    for (int line = area[2]; line <= area[3]; line++)
      for (int at = area[0]; at <= area[1]; at++) {
        int offset = (line & 0xC0) << 5 | (line & 7) << 8 | (line & 0x38) << 2 | at;
        if (one[offset] >= 0 && other[offset] >= 0 && (one[offset] != 0 || other[offset] != 0)) {
          drawn++;
          same += one[offset] == other[offset] ? 1 : 0;
        }
      }
    return drawn > 0 && same >= ALIKE * drawn;
  }

  public int tick() {
    return Math.min(tick, ticks);
  }

  public int ticks() {
    return ticks;
  }

  /** the video frame the game is at. */
  public int frame() {
    return timeline.frame(Math.min(tick, ticks) - 1);
  }

  /** the screen as it is now. */
  public byte[] display() {
    return display;
  }

  /** the player's box on the screen now: column, columns wide, row, rows high. */
  public synchronized int[] player() {
    int at = Math.min(tick, ticks) - 1;
    return kept.box(timeline.trail(kept.xCell())[at], timeline.trail(kept.yCell())[at]);
  }

  /** the square the player is taken to be in; until the stay ends it is where the way in said. */
  public synchronized Square now() {
    return now;
  }

  /** a number that goes up whenever the map changes, for whoever draws it. */
  public int changes() {
    return changes;
  }

  public int rooms() {
    return shown.size();
  }

  public int blocks() {
    return (int) shown.keySet().stream().map(Square::block).distinct().count();
  }

  public synchronized String told() {
    return String.format("%d salas en %d bloques; %d salidas por un lado, %d vueltas a una sala conocida, %d bloques enganchados, %d casillas ya ocupadas por otra sala, %d vueltas dentro de la misma pantalla",
        rooms(), blocks(), bySides, backToKnown, joined, clashes, wentRound);
  }

  /** Where each block's squares start, and how many squares the whole map is wide and high: the blocks go one under another. */
  private int[] laidOut(Map<Integer, int[]> placed) {
    int width = 1, height = 0;
    java.util.Set<Square> squares = new java.util.LinkedHashSet<>(shown.keySet());
    squares.add(now);
    for (int block : squares.stream().map(Square::block).distinct().sorted().toList()) {
      int minX = squares.stream().filter(s -> s.block == block).mapToInt(Square::x).min().orElse(0), maxX = squares.stream().filter(s -> s.block == block).mapToInt(Square::x).max().orElse(0);
      int minY = squares.stream().filter(s -> s.block == block).mapToInt(Square::y).min().orElse(0), maxY = squares.stream().filter(s -> s.block == block).mapToInt(Square::y).max().orElse(0);
      placed.put(block, new int[]{minX, height - minY});
      width = Math.max(width, maxX - minX + 1);
      height += maxY - minY + 2;
    }
    return new int[]{width, Math.max(1, height - 1)};
  }

  private int wide() {
    return (area[1] - area[0] + 1) * 8;
  }

  private int high() {
    return area[3] - area[2] + 1;
  }

  /** how wide and high the map is, in pixels of the game's screen. */
  public synchronized int[] size() {
    int[] squares = laidOut(new LinkedHashMap<>());
    return new int[]{squares[0] * wide(), squares[1] * high()};
  }

  /** where the room the player is in is drawn: left, top, width and height, in the map's own pixels. */
  public synchronized int[] nowAt() {
    Map<Integer, int[]> placed = new LinkedHashMap<>();
    laidOut(placed);
    return new int[]{(now.x - placed.get(now.block)[0]) * wide(), (now.y + placed.get(now.block)[1]) * high(), wide(), high()};
  }

  /**
   * The map as it is now, painted from its top left corner: the blocks one under another, each square
   * cut to where the game is played, the room the player is in framed and showing the screen as it is.
   */
  public synchronized void paint(Graphics2D pen) {
    Map<Integer, int[]> placed = new LinkedHashMap<>();
    laidOut(placed);
    Map<Square, byte[]> rooms = new LinkedHashMap<>(shown);
    rooms.remove(now);
    painted.keySet().removeIf(screen -> rooms.values().stream().noneMatch(kept -> kept == screen));
    rooms.forEach((square, screen) -> pen.drawImage(painted.computeIfAbsent(screen, this::cut), (square.x - placed.get(square.block)[0]) * wide(), (square.y + placed.get(square.block)[1]) * high(), null));
    int x = (now.x - placed.get(now.block)[0]) * wide(), y = (now.y + placed.get(now.block)[1]) * high();
    pen.drawImage(cut(display), x, y, null);
    pen.setColor(Color.RED);
    pen.drawRect(x, y, wide() - 1, high() - 1);
    pen.drawRect(x + 1, y + 1, wide() - 3, high() - 3);
  }

  private BufferedImage cut(byte[] screen) {
    return Screens.picture(screen, null).getSubimage(area[0] * 8, area[2], wide(), high());
  }

  public synchronized BufferedImage drawn() {
    int[] size = size();
    BufferedImage map = new BufferedImage(size[0], size[1], BufferedImage.TYPE_INT_RGB);
    Graphics2D pen = map.createGraphics();
    pen.setColor(Color.DARK_GRAY);
    pen.fillRect(0, 0, map.getWidth(), map.getHeight());
    paint(pen);
    pen.dispose();
    return map;
  }
}
