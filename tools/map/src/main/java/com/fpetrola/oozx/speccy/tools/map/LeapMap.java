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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * THE MAP BY THE PLAYER'S LEAPS, with no memory of the room. What is kept is rooms and the doors
 * walked through: when the column or the row goes from one end of its range to the other, having last
 * stepped towards that end and coming in where they went out -no further along that side than a step-,
 * a room was left by that side, and the room come into lies beside it. That
 * is the surest thing known, so where rooms lie is not kept at all: it is worked out from the doors
 * each time.
 *
 * <p>When the whole screen is drawn again with no such leap -a death, a lift, a teleport- nothing says
 * where the room lies: it is the room whose picture this one's is, or a new one that hangs loose, a
 * block of its own, until a door walked through ties it to the rest -and then it lies where the door
 * says, with all that hangs from it-. A door walked through before leads to the room it led to, even
 * if the room looks different now; one that leads back into the room just left is a world that goes
 * round inside one screen, and no door. The doors are taken in the order they were walked, and what
 * they have placed is not moved: a later door that would put a room on a square already taken is told
 * as one that does not fit, and its room hangs loose -the game's rooms do not lie on one grid there,
 * or it was a door of another kind, a cabin that takes the player elsewhere-.
 *
 * <p>A room come into without walking that looks like a known one is taken for it, but only by its
 * looks: when a door of it leads to another room than that one's does, it was another room that looks
 * the same. And a room that looks like one that cannot lie there is that one after all when what lies
 * beyond a door of it is what lies beyond that one's.
 *
 * <p>A room is known by what stood still while it was stayed in, inside where the game is played:
 * as far as the player ever gets, with what is drawn of them. The rest of the screen is a panel.
 *
 * <p>It goes a tick at a time, so the map can be watched being made.
 */
public final class LeapMap {
  /** A room: what stood still in it, how it looked last, and the room each door walked through leads to -right, left, down, up-. */
  private static final class Room {
    int[] picture;
    byte[] screen;
    final Room[] beyond = new Room[4];
    /** A room this one looks like but could not be, by where it lies: it is that room after all if what lies beyond a door of this one is what lies beyond that one's. */
    Room looksLike;
  }

  /** A door walked through, in the order they were: from a room, by a side, into another. */
  private static final class Door {
    Room from, to;
    final int side;

    Door(Room from, int side, Room to) {
      this.from = from;
      this.side = side;
      this.to = to;
    }
  }

  private final List<Door> doors = new ArrayList<>();

  private static final int[] ACROSS = {1, -1, 0, 0}, DOWN = {0, 0, 1, -1};

  /** Ticks a room has to be stayed in to be known by its picture: fewer, and it is still being drawn. */
  private static final int SETTLED = 5;
  /** Pixel bytes changed in a tick from which the whole screen was drawn again. */
  private static final int REDRAWN = 1024;
  /**
   * The share of what stood still in two stays that has to be the same for them to be one room.
   * Measured on sixteen games, at rooms come back into through a door walked before: the same room
   * gives 0.9 or more -nearly always 1-, and different rooms of one game go up to 0.8 and over.
   */
  private static final double ALIKE = 0.9;

  private final Timeline timeline;
  private final PlayerPosition.Kept kept;
  private final int ticks;
  private final int[] column, row, across, down;
  private final boolean[] left;
  private final int[] area;
  private final List<Room> rooms = new ArrayList<>();
  private final byte[] display = new byte[Screens.SCREEN];
  private final boolean[] moved = new boolean[Screens.BITMAP];
  private Room now = new Room(), cameFrom = now;

  {
    rooms.add(now);
  }

  /** The side the room in play was come into by, as a door of the one before; -1 when it was not walked into. */
  private int way = -1;
  private int tick = 1, entered, changes;
  private int bySides, wentRound, backToKnown, confirmed, onlyAlike;
  /** Whether the room in play, and the one before, are known only by their looks: come into without walking, and taken for a room that looks the same. */
  private boolean byLooks, cameByLooks;
  /** Where each room lies -block, column and row of squares, the blocks one under another-, worked out from the doors; and for which {@link #changes}. */
  private Map<Room, int[]> places;
  private int placesOf = -1, blocks, wide, high, unfitting;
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
    int[] least = {Integer.MAX_VALUE, Integer.MAX_VALUE}, most = {Integer.MIN_VALUE, Integer.MIN_VALUE};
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
    int goingAcross = 0, goingDown = 0;
    for (int at = 1; at < ticks; at++) {
      int sideways = leap(column[at - 1], column[at], least[0], most[0], 2), upOrDown = leap(row[at - 1], row[at], least[1], most[1], 15);
      // a way out is walked out by: the last step taken along it went towards the side left by
      if (sideways != 0 && sideways != goingAcross || upOrDown != 0 && upOrDown != goingDown)
        sideways = upOrDown = 0;
      // and the player comes in where they went out: along the side left by they are no further than a step away
      if (sideways != 0 && Math.abs(row[at] - row[at - 1]) >= 16 || upOrDown != 0 && Math.abs(column[at] - column[at - 1]) > 2)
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
    // the first tick holds all that was drawn before the game's clock began to run: a menu gone, the first room drawn
    if (ticks > 0)
      draw(0);
  }

  private boolean stepped(int at) {
    return Math.abs(column[at] - column[at - 1]) <= 2 && Math.abs(row[at] - row[at - 1]) < 16 && (column[at] != column[at - 1] || row[at] != row[at - 1]);
  }

  /**
   * +1 when the place goes from the far end of its range to the near one -left by the far side-, -1 the
   * other way, 0 otherwise, and when the player never went that way at all. A room is left where the
   * screen ends, no further from the end than a step -a cabin that takes the player away stands inside
   * the room-; where the player comes in is looser, as games put them some way into the next room.
   */
  private static int leap(int from, int to, int least, int most, int step) {
    int into = (most - least) / 4;
    if (into <= step)
      return 0;
    return from >= most - step && to <= least + into ? 1 : from <= least + step && to >= most - into ? -1 : 0;
  }

  /** One more tick of the game; false when there are none left. */
  public synchronized boolean advance() {
    if (tick > ticks)
      return false;
    if (tick == ticks || left[tick]) {
      settle();
      if (tick < ticks) {
        cameFrom = now;
        cameByLooks = byLooks;
        byLooks = false;
        way = across[tick] > 0 ? 0 : across[tick] < 0 ? 1 : down[tick] > 0 ? 2 : down[tick] < 0 ? 3 : -1;
        bySides += way >= 0 ? 1 : 0;
        Room known = way >= 0 ? cameFrom.beyond[way] : null;
        now = known != null ? known : new Room();
        if (known == null)
          rooms.add(now);
        entered = tick;
        changes++;
      }
    }
    if (tick < ticks) {
      // the room is drawn in the first ticks of the stay; what changes after that is something moving in it
      if (tick - entered == SETTLED - 1)
        Arrays.fill(moved, false);
      draw(tick);
    }
    tick++;
    return true;
  }

  /** What a tick did to the screen. */
  private void draw(int tick) {
    for (int change = timeline.firstChange(tick); change < timeline.firstChange(tick + 1) && timeline.address(change) < Timeline.FROM + Screens.SCREEN; change++) {
      int offset = timeline.address(change) - Timeline.FROM;
      display[offset] = (byte) timeline.value(change);
      if (offset < Screens.BITMAP)
        moved[offset] = true;
    }
  }

  /** The stay that ends here says which room it was, by the picture it leaves, and the door walked through to come into it is kept. */
  private void settle() {
    boolean stayed = tick - entered >= SETTLED, known = now.picture != null || now.screen != null;
    if (!stayed && way < 0 && !known && tick < ticks) {
      // drawn again and gone before it could be known: a flash between two rooms, not a room
      rooms.remove(now);
      now = cameFrom;
      byLooks = cameByLooks;
      return;
    }
    int[] picture = new int[Screens.BITMAP];
    for (int offset = 0; offset < picture.length; offset++)
      picture[offset] = moved[offset] ? -1 : display[offset] & 0xff;
    if (cameByLooks && way >= 0 && now != cameFrom && stayed && now.picture != null && !alike(now.picture, picture)) {
      // the room before was not walked into, it was taken for one that looks the same; this door of that one leads elsewhere, so it was another room, with doors of its own
      Room other = new Room();
      other.picture = cameFrom.picture;
      other.screen = cameFrom.screen;
      other.looksLike = cameFrom;
      rooms.add(other);
      cameFrom = other;
      now = new Room();
      rooms.add(now);
      known = false;
      onlyAlike++;
    }
    if (stayed) {
      if (way >= 0 && now != cameFrom && cameFrom.picture != null && alike(cameFrom.picture, picture)) {
        if (!known)
          rooms.remove(now);
        now = cameFrom;
        byLooks = cameByLooks;
        wentRound++;
      } else if (now.picture == null || !alike(now.picture, picture)) {
        Room coming = now, twin = way >= 0 && cameFrom.looksLike != null ? cameFrom.looksLike.beyond[way] : null;
        List<Room> alike = rooms.stream().filter(room -> room != coming && room.picture != null && alike(room.picture, picture)).toList();
        Room same = alike.contains(twin) ? twin : alike.stream().filter(this::mayLieBeside).findFirst().orElse(null);
        if (same == twin && twin != null) {
          // the room before looked like one that could not lie there, and this is what lies beyond that one: it was that one, by a door that does not fit
          become(cameFrom, cameFrom.looksLike);
          confirmed++;
        }
        if (same != null) {
          if (now.picture == null)
            become(now, same);
          now = same;
          byLooks = way < 0;
          backToKnown++;
        } else if (!alike.isEmpty())
          now.looksLike = alike.get(0);
      }
      now.picture = picture;
    }
    if (stayed || now.screen == null)
      now.screen = display.clone();
    for (int end = 0; end < 2 && way >= 0 && now != cameFrom; end++) {
      // One end of this door looks like a room that could not lie there, and beyond the same door of that room lies one that looks like
      // the other end: two rooms side by side twice over are the same two, and the world goes round -or the door is one that does not fit-.
      Room doubted = end == 0 ? cameFrom : now, other = end == 0 ? now : cameFrom, like = doubted.looksLike;
      Room beyond = like == null || like == other ? null : like.beyond[end == 0 ? way : way ^ 1];
      if (beyond != null && beyond != doubted && (beyond == other || beyond.picture != null && other.picture != null && alike(beyond.picture, other.picture))) {
        become(doubted, like);
        if (beyond != other)
          become(other, beyond);
        confirmed++;
      }
    }
    if (way >= 0 && now != cameFrom) {
      Room from = cameFrom, to = now;
      if (doors.stream().noneMatch(door -> door.from == from && door.side == way && door.to == to))
        doors.add(new Door(from, way, to));
      cameFrom.beyond[way] = now;
      if (now.beyond[way ^ 1] == null)
        now.beyond[way ^ 1] = cameFrom;
    }
    changes++;
  }

  /**
   * Whether a room that looks like the one in play may be it, by where it lies: walked into, the room
   * in play lies beside the one before, so a room that already lies elsewhere in the same block only
   * looks like it. One in another block may be it when that whole block fits beside this one with no
   * room of it landing on a room of this one, and so may any when the room was not walked into.
   */
  private boolean mayLieBeside(Room room) {
    if (way < 0)
      return true;
    Map<Room, int[]> placed = places();
    int[] before = placed.get(cameFrom), there = placed.get(room);
    if (before == null || there == null)
      return true;
    int byX = before[1] + ACROSS[way] - there[1], byY = before[2] + DOWN[way] - there[2];
    if (there[0] == before[0])
      return byX == 0 && byY == 0;
    // its whole block comes with it: no room of that block may land on a square of this one
    for (int[] moving : placed.values())
      if (moving[0] == there[0])
        for (int[] standing : placed.values())
          if (standing[0] == before[0] && standing[1] == moving[1] + byX && standing[2] == moving[2] + byY)
            return false;
    return true;
  }

  /** A room not yet known by its picture turns out to be one that is: its doors are that one's, where that one had none. */
  private void become(Room unknown, Room known) {
    rooms.remove(unknown);
    for (int side = 0; side < 4; side++)
      if (known.beyond[side] == null && unknown.beyond[side] != unknown)
        known.beyond[side] = unknown.beyond[side];
    for (Room room : rooms)
      for (int side = 0; side < 4; side++)
        if (room.beyond[side] == unknown)
          room.beyond[side] = known;
    for (Room room : rooms)
      if (room.looksLike == unknown)
        room.looksLike = room == known ? null : known;
    for (Door door : doors) {
      door.from = door.from == unknown ? known : door.from;
      door.to = door.to == unknown ? known : door.to;
    }
    doors.removeIf(door -> door.from == door.to);
    if (cameFrom == unknown)
      cameFrom = known;
    if (now == unknown)
      now = known;
  }

  /**
   * Where each room lies, from the doors alone, taken in the order they were walked: every room starts
   * as a block of its own, and a door puts the block of the room it leads to beside the room it leaves,
   * whole. What walking has already placed is not moved: a door that would put a room on a square taken
   * by another, or a room that already lies elsewhere in the same block, is one that does not fit, and
   * leaves both where they were. The blocks go one under another.
   */
  private Map<Room, int[]> places() {
    if (placesOf == changes)
      return places;
    Map<Room, int[]> placed = new LinkedHashMap<>();
    for (Room room : rooms)
      placed.put(room, new int[]{placed.size(), 0, 0});
    unfitting = 0;
    for (Door door : doors) {
      int[] from = placed.get(door.from), to = placed.get(door.to);
      if (from == null || to == null)
        continue;
      int byX = from[1] + ACROSS[door.side] - to[1], byY = from[2] + DOWN[door.side] - to[2], standing = from[0], moving = to[0];
      boolean fits = standing == moving ? byX == 0 && byY == 0
          : placed.values().stream().filter(at -> at[0] == moving).noneMatch(one -> placed.values().stream().anyMatch(at -> at[0] == standing && at[1] == one[1] + byX && at[2] == one[2] + byY));
      if (!fits)
        unfitting++;
      else if (standing != moving)
        for (int[] at : placed.values())
          if (at[0] == moving) {
            at[0] = standing;
            at[1] += byX;
            at[2] += byY;
          }
    }
    Map<Integer, Integer> numbered = new LinkedHashMap<>();
    List<int[]> bounds = new ArrayList<>();
    for (int[] at : placed.values()) {
      at[0] = numbered.computeIfAbsent(at[0], block -> numbered.size());
      if (at[0] == bounds.size())
        bounds.add(new int[]{at[1], at[1], at[2], at[2]});
      int[] bound = bounds.get(at[0]);
      bound[0] = Math.min(bound[0], at[1]);
      bound[1] = Math.max(bound[1], at[1]);
      bound[2] = Math.min(bound[2], at[2]);
      bound[3] = Math.max(bound[3], at[2]);
    }
    wide = 1;
    high = 0;
    int[] top = new int[bounds.size()];
    for (int block = 0; block < top.length; block++) {
      top[block] = high - bounds.get(block)[2];
      wide = Math.max(wide, bounds.get(block)[1] - bounds.get(block)[0] + 1);
      high += bounds.get(block)[3] - bounds.get(block)[2] + 2;
    }
    high = Math.max(1, high - 1);
    placed.values().forEach(at -> {
      at[1] -= bounds.get(at[0])[0];
      at[2] += top[at[0]];
    });
    blocks = bounds.size();
    places = placed;
    placesOf = changes;
    return placed;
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

  /** a number that goes up whenever the map changes, for whoever draws it. */
  public int changes() {
    return changes;
  }

  public synchronized int rooms() {
    return rooms.size();
  }

  public synchronized int blocks() {
    places();
    return blocks;
  }

  public synchronized String told() {
    places();
    return String.format("%d salas en %d bloques; %d salidas por un lado, %d vueltas a una sala conocida, %d puertas que no cierran, %d salas reconocidas por sus vecinas, %d salas iguales que eran otra, %d vueltas dentro de la misma pantalla",
        rooms.size(), blocks, bySides, backToKnown, unfitting, confirmed, onlyAlike, wentRound);
  }

  private int wide() {
    return (area[1] - area[0] + 1) * 8;
  }

  private int high() {
    return area[3] - area[2] + 1;
  }

  /** how wide and high the map is, in pixels of the game's screen. */
  public synchronized int[] size() {
    places();
    return new int[]{wide * wide(), high * high()};
  }

  /** where the room the player is in is drawn: left, top, width and height, in the map's own pixels. */
  public synchronized int[] nowAt() {
    int[] at = places().get(now);
    return new int[]{at[1] * wide(), at[2] * high(), wide(), high()};
  }

  /**
   * The map as it is now, painted from its top left corner: the blocks one under another, each square
   * cut to where the game is played, the room the player is in framed and showing the screen as it is.
   */
  public synchronized void paint(Graphics2D pen) {
    Map<Room, int[]> placed = places();
    painted.keySet().removeIf(screen -> rooms.stream().noneMatch(room -> room.screen == screen));
    for (Room room : rooms)
      if (room != now && room.screen != null)
        pen.drawImage(painted.computeIfAbsent(room.screen, this::cut), placed.get(room)[1] * wide(), placed.get(room)[2] * high(), null);
    int[] at = nowAt();
    pen.drawImage(cut(display), at[0], at[1], null);
    pen.setColor(Color.RED);
    pen.drawRect(at[0], at[1], wide() - 1, high() - 1);
    pen.drawRect(at[0] + 1, at[1] + 1, wide() - 3, high() - 3);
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
