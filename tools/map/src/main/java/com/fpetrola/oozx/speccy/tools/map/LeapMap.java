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
import com.fpetrola.z80.method.techniques.Stays;
import com.fpetrola.z80.method.techniques.WaysOut;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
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
 * <p>It goes a tick at a time, so the map can be watched being made.
 */
public final class LeapMap {
  /** A room: what stood still in it, how it looked last, and the room each door walked through leads to -right, left, down, up-. */
  private static final class Room {
    int[] picture;
    byte[] screen;
    final Room[] beyond = new Room[4];
    /** What the room cell held while the room was stayed in, when the game is known to keep one; -1 otherwise. */
    int number = -1;
    /** Whether the picture kept is of a stay walked into, and how long the longest stay it was taken from lasted. */
    boolean walkedInto;
    int longest;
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

  private static final int[] ACROSS = WaysOut.ACROSS, DOWN = WaysOut.DOWN;


  private final Timeline timeline;
  private final PlayerPosition.Kept kept;
  private final int ticks;
  private final WaysOut out;
  private final Stays stays;
  private final int[] roomCells;
  private final int[] roomTrail;
  private final Map<Integer, Room> numbered = new HashMap<>();
  private final int[] area;
  /** the 96 letters the ROM keeps at 3D00, eight bytes each; none when the emulator's ROM is not at hand */
  private static final byte[] ROM_LETTERS = romLetters();
  private final List<Room> rooms = new ArrayList<>();
  private final byte[] display = new byte[Screens.SCREEN];
  /** The screen as it was the last tick the game held the number it then left, and that number: the room's picture, when the game draws the next room before the player is seen to leave. */
  private byte[] lastHeld;
  private int lastHeldNumber = -1, lastHeldAt;
  private Room now = new Room(), cameFrom = now;

  {
    rooms.add(now);
  }

  /** The side the room in play was come into by, as a door of the one before; -1 when it was not walked into. */
  private int way = -1;
  private int tick = 1, staying, changes;
  private int bySides, wentRound, backToKnown, confirmed, onlyAlike;
  /** Whether the room in play, and the one before, are known only by their looks: come into without walking, and taken for a room that looks the same. */
  private boolean byLooks, cameByLooks;
  /** Where each room lies -block, column and row of squares, the blocks one under another-, worked out from the doors; and for which {@link #changes}. */
  private Map<Room, int[]> places;
  private int placesOf = -1, blocks, wide, high, unfitting, fitted;
  /** The share of the doors walked along an axis that have to change the room's number by the same amount for the numbers to be a grid. */
  private static final double GRID = 0.9;
  /** Doors walked along an axis the grid needs to be told from: fewer, and any numbers look like one. */
  private static final int GRID_DOORS = 5;
  /** By the screen itself: a room's picture is painted once, and a room seen again has another screen. */
  private final Map<byte[], BufferedImage> painted = new java.util.IdentityHashMap<>();

  /** With the cells the game keeps the room in, when they are known -a room is then what they hold-, or none: a room is then what its picture looks like. */
  public LeapMap(Timeline timeline, PlayerPosition.Kept kept, int... roomCells) {
    this.timeline = timeline;
    this.kept = kept;
    this.roomCells = roomCells;
    roomTrail = roomCells.length == 0 ? null : new int[timeline.ticks()];
    for (int cell = 0; cell < roomCells.length; cell++) {
      int[] trail = timeline.trail(roomCells[cell]);
      for (int at = 0; at < roomTrail.length; at++)
        roomTrail[at] |= trail[at] << 8 * cell;
    }
    ticks = timeline.ticks();
    out = new WaysOut(timeline, kept);
    stays = new Stays(timeline, out, this::left);
    // where the game is played by what a room walked out of draws again: what the player gets to falls short when they are big
    // and a row written in the ROM's letters is none of it: a room's name, a score
    area = onTheScreen(com.fpetrola.z80.method.techniques.RedrawnArea.of(timeline, out, ROM_LETTERS));
    for (int address = Timeline.FROM; address < Timeline.FROM + Screens.SCREEN; address++)
      display[address - Timeline.FROM] = (byte) timeline.initial(address);
    // the first tick holds all that was drawn before the game's clock began to run: a menu gone, the first room drawn
    if (ticks > 0)
      draw(0);
  }

  /**
   * Whether a room is left at a tick: by a way out, or because a cell that tells apart rooms of one
   * number changes -the player is carried to another room with nothing on the screen to show it-.
   */
  private boolean left(int tick) {
    return out.left(tick) || roomTrail != null && roomTrail[tick] >> 8 != roomTrail[tick - 1] >> 8;
  }

  /** One more tick of the game; false when there are none left. */
  public synchronized boolean advance() {
    if (tick > ticks)
      return false;
    if (roomTrail != null && tick < ticks && roomTrail[tick] != roomTrail[tick - 1]) {
      lastHeld = display.clone();
      lastHeldNumber = roomTrail[tick - 1];
      lastHeldAt = tick;
    }
    if (tick == ticks || left(tick)) {
      settle();
      if (tick < ticks) {
        cameFrom = now;
        cameByLooks = byLooks;
        byLooks = false;
        way = out.side(tick);
        bySides += way >= 0 ? 1 : 0;
        Room known = way >= 0 ? cameFrom.beyond[way] : null;
        now = known != null ? known : new Room();
        if (known == null)
          rooms.add(now);
        staying++;
        changes++;
      }
    }
    if (tick < ticks)
      draw(tick);
    tick++;
    return true;
  }

  /** What a tick did to the screen. */
  private void draw(int tick) {
    for (int change = timeline.firstChange(tick); change < timeline.firstChange(tick + 1) && timeline.address(change) < Timeline.FROM + Screens.SCREEN; change++)
      display[timeline.address(change) - Timeline.FROM] = (byte) timeline.value(change);
  }

  /** The stay that ends here says which room it was, by the picture it leaves, and the door walked through to come into it is kept. */
  private void settle() {
    Stays.Stay stay = stays.all().get(staying);
    boolean stayed = stay.picture() != null, known = now.picture != null || now.screen != null;
    if (!stayed && way < 0 && !known && tick < ticks) {
      // drawn again and gone before it could be known: a flash between two rooms, not a room
      rooms.remove(now);
      now = cameFrom;
      byLooks = cameByLooks;
      return;
    }
    if (roomTrail != null)
      byItsNumber(stay);
    else
      byItsPicture(stay.picture(), known);
    // By its number a room is the same room whatever the screen shows, and what shows is not always the room: a terminal opened in it,
    // a death. Its picture is that of a stay walked into, when there was one; of the longest stay otherwise. And it is the screen of
    // the last tick its number was held: Monty on the Run changes the number and draws the next room a tick before the player leaps.
    int lasted = stay.to() - stay.from();
    boolean itsPicture = roomTrail == null || way >= 0 ? stayed || now.screen == null : !now.walkedInto && (now.screen == null || lasted >= now.longest);
    if (itsPicture) {
      now.screen = lastHeldNumber == now.number && lastHeldAt > stay.from() ? lastHeld : display.clone();
      now.walkedInto |= way >= 0 && stayed;
      now.longest = Math.max(now.longest, lasted);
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
   * Which room the stay was in, by the cell the game keeps it in: the value it held for most of the
   * stay. Rooms that look the same are different rooms, and one that looks different now is the same.
   */
  private void byItsNumber(Stays.Stay stay) {
    Map<Integer, Integer> held = new HashMap<>();
    for (int at = stay.from(); at < Math.min(stay.to() + 1, ticks); at++)
      held.merge(roomTrail[at], 1, Integer::sum);
    int value = held.entrySet().stream().max(Map.Entry.<Integer, Integer>comparingByValue().thenComparing(Map.Entry.comparingByKey())).orElseThrow().getKey();
    Room is = numbered.get(value);
    if (is == null) {
      is = now.number < 0 ? now : new Room();
      is.number = value;
      numbered.put(value, is);
      if (!rooms.contains(is))
        rooms.add(is);
    }
    if (is != now) {
      if (now.number < 0)
        rooms.remove(now);
      backToKnown += way < 0 || cameFrom.beyond[way] != is ? 1 : 0;
      now = is;
    }
    wentRound += way >= 0 && now == cameFrom ? 1 : 0;
  }

  /** Which room the stay was in, by the picture it leaves, when no cell is known to say it. */
  private void byItsPicture(int[] picture, boolean known) {
    boolean stayed = picture != null;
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
   * whole. What walking has already placed is not moved: a door through a side of a room that already
   * has another room beside it, one that would put a room on a square taken by another, or a room that
   * already lies elsewhere in the same block, is one that does not fit, and leaves both where they were. The blocks go one under another.
   */
  private Map<Room, int[]> places() {
    if (placesOf == changes)
      return places;
    Map<Room, int[]> placed = new LinkedHashMap<>();
    for (Room room : rooms)
      placed.put(room, new int[]{placed.size(), 0, 0});
    unfitting = 0;
    // a door walked both ways is surer than one walked one way only, which may be one of the game's that lead where nothing lies
    List<Door> surestFirst = new ArrayList<>(doors);
    surestFirst.sort(java.util.Comparator.comparing(door -> doors.stream().noneMatch(back -> back.from == door.to && back.to == door.from && back.side == (door.side ^ 1))));
    // A side of a room has one room beside it: the first door through it says which, and no other door through that side
    // -out of the room or into it- places anything. What was walked and placed is not moved by what is found later.
    Map<Room, Room[]> beside = new java.util.IdentityHashMap<>();
    for (Door door : surestFirst) {
      int[] from = placed.get(door.from), to = placed.get(door.to);
      if (from == null || to == null)
        continue;
      Room[] ofFrom = beside.computeIfAbsent(door.from, room -> new Room[4]), ofTo = beside.computeIfAbsent(door.to, room -> new Room[4]);
      int byX = from[1] + ACROSS[door.side] - to[1], byY = from[2] + DOWN[door.side] - to[2], standing = from[0], moving = to[0], back = door.side ^ 1;
      boolean fits = (ofFrom[door.side] == null || ofFrom[door.side] == door.to) && (ofTo[back] == null || ofTo[back] == door.from) && (standing == moving ? byX == 0 && byY == 0
          : placed.values().stream().filter(at -> at[0] == moving).noneMatch(one -> placed.values().stream().anyMatch(at -> at[0] == standing && at[1] == one[1] + byX && at[2] == one[2] + byY)));
      if (!fits) {
        unfitting++;
        continue;
      }
      ofFrom[door.side] = door.to;
      ofTo[back] = door.from;
      if (standing != moving)
        for (int[] at : placed.values())
          if (at[0] == moving) {
            at[0] = standing;
            at[1] += byX;
            at[2] += byY;
          }
    }
    fitted = roomTrail == null ? 0 : fitByNumber(placed);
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

  /** the change of the room's number most of some doors along an axis make -across or down-, when nine in ten make it and enough were walked; 0 otherwise. */
  private int stepAlong(boolean down, java.util.function.Predicate<Door> among) {
    Map<Integer, Integer> steps = new HashMap<>();
    for (Door door : doors)
      if (door.side >= 2 == down && among.test(door))
        steps.merge((door.to.number - door.from.number) * ((door.side & 1) == 0 ? 1 : -1), 1, Integer::sum);
    int walked = steps.values().stream().mapToInt(Integer::intValue).sum();
    var most = steps.entrySet().stream().max(Map.Entry.comparingByValue()).orElse(null);
    return most == null || walked < GRID_DOORS || most.getValue() < GRID * walked ? 0 : most.getKey();
  }

  /**
   * BLOCKS THAT THE ROOMS' NUMBERS PUT TOGETHER: where the game numbers its rooms as a grid -a room to
   * the right is one more or one less, a room below is a row's width more or less, as the doors walked
   * say- a room's number says where it lies, and a block no door ties to another -come into by a secret
   * passage, a fall, a teleport- lies where its numbers say. The grid is that of the two blocks, told by
   * their own doors: a game may number each of its levels with a width of its own. Only when everything
   * agrees: the numbers of one block fall among the other's -levels take ranges of their own-, every
   * room of both lies by its number, none lands on a room already placed, and there is one way only of
   * laying the two within the grid's width -or, of several, the one where the two take the whole width
   * and their lowest number begins a row-. How many blocks were joined.
   */
  private int fitByNumber(Map<Room, int[]> placed) {
    int across = stepAlong(false, door -> true);
    if (Math.abs(across) != 1)
      return 0;
    int joined = 0;
    for (boolean again = true; again; ) {
      again = false;
      List<Integer> bySize = placed.values().stream().collect(java.util.stream.Collectors.groupingBy(at -> at[0], LinkedHashMap::new, java.util.stream.Collectors.counting()))
          .entrySet().stream().sorted(Map.Entry.<Integer, Long>comparingByValue().reversed()).map(Map.Entry::getKey).toList();
      for (int standing : bySize)
        for (int moving : bySize) {
          int[] by = again || moving == standing ? null : whereItFits(placed, standing, moving, across);
          if (by == null)
            continue;
          for (int[] at : placed.values())
            if (at[0] == moving) {
              at[0] = standing;
              at[1] += by[0];
              at[2] += by[1];
            }
          joined++;
          again = true;
        }
    }
    return joined;
  }

  /** By how much a block has to be moved to lie where the rooms' numbers say, beside another; null when they do not say, or not in one way only. */
  private int[] whereItFits(Map<Room, int[]> placed, int standing, int moving, int across) {
    List<Room> onto = rooms.stream().filter(room -> placed.get(room)[0] == standing).toList(), block = rooms.stream().filter(room -> placed.get(room)[0] == moving).toList();
    if (onto.size() < block.size() || block.isEmpty() || onto.get(0).number >> 8 != block.get(0).number >> 8)
      return null;
    java.util.IntSummaryStatistics there = onto.stream().mapToInt(room -> room.number).summaryStatistics(), here = block.stream().mapToInt(room -> room.number).summaryStatistics();
    if (here.getMax() < there.getMin() || here.getMin() > there.getMax())
      return null;
    int down = stepAlong(true, door -> placed.get(door.from)[0] == standing || placed.get(door.from)[0] == moving), width = Math.abs(down);
    int ofItsOwn = stepAlong(true, door -> placed.get(door.from)[0] == moving && placed.get(door.to)[0] == moving);
    if (width < 2 || ofItsOwn != 0 && ofItsOwn != down)
      return null;
    int least = onto.stream().mapToInt(room -> placed.get(room)[1]).min().orElse(0), most = onto.stream().mapToInt(room -> placed.get(room)[1]).max().orElse(0);
    Room anchor = onto.get(0), first = block.get(0);
    Room lowest = java.util.stream.Stream.concat(onto.stream(), block.stream()).min(java.util.Comparator.comparingInt(room -> room.number)).orElseThrow();
    int[] found = null, startsARow = null;
    int ways = 0;
    // the grid's first column may be any that leaves the block it joins inside the grid's width: each is tried, and one only may do
    for (int firstColumn = most - width + 1; firstColumn <= least; firstColumn++) {
      int from = firstColumn;
      java.util.function.Function<Room, int[]> byNumber = room -> {
        int column = from + Math.floorMod(placed.get(anchor)[1] - from + (room.number - anchor.number) * across, width);
        int rest = room.number - anchor.number - (column - placed.get(anchor)[1]) * across;
        return rest % down != 0 ? null : new int[]{column, placed.get(anchor)[2] + rest / down};
      };
      int[] lies = byNumber.apply(first);
      if (lies == null || !onto.stream().allMatch(room -> Arrays.equals(byNumber.apply(room), new int[]{placed.get(room)[1], placed.get(room)[2]})))
        continue;
      int byX = lies[0] - placed.get(first)[1], byY = lies[1] - placed.get(first)[2];
      if (!block.stream().allMatch(room -> Arrays.equals(byNumber.apply(room), new int[]{placed.get(room)[1] + byX, placed.get(room)[2] + byY}))
          || block.stream().anyMatch(room -> onto.stream().anyMatch(at -> placed.get(at)[1] == placed.get(room)[1] + byX && placed.get(at)[2] == placed.get(room)[2] + byY)))
        continue;
      if (found == null || found[0] != byX || found[1] != byY)
        ways++;
      found = new int[]{byX, byY};
      // the lowest number of the two blocks begins a row, when the two together take the grid's whole width
      int[] columns = java.util.stream.IntStream.concat(onto.stream().mapToInt(room -> placed.get(room)[1]), block.stream().mapToInt(room -> placed.get(room)[1] + byX)).distinct().toArray();
      if (columns.length == width && byNumber.apply(lowest)[0] == from)
        startsARow = found;
    }
    return ways == 1 ? found : startsARow;
  }

  private boolean alike(int[] one, int[] other) {
    return stays.alike(one, other);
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
    return kept.box(kept.trail(timeline, false)[at], kept.trail(timeline, true)[at]);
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

  /** how many ways out by a side were told: what the doors of the map are made from. */
  public synchronized int exits() {
    places();
    return bySides;
  }

  /** where the game is played: left and right column, top and bottom line. */
  public int[] playArea() {
    return area.clone();
  }

  public synchronized String told() {
    places();
    return (roomCells.length == 0 ? "salas por parecido; " : "salas por la celda " + java.util.Arrays.stream(roomCells).mapToObj(cell -> String.format("%04X", cell)).collect(java.util.stream.Collectors.joining(" con ")) + "; ") + String.format("%d salas en %d bloques (%d encajados por su número); %d salidas por un lado, %d vueltas a una sala conocida, %d puertas que no cierran, %d salas reconocidas por sus vecinas, %d salas iguales que eran otra, %d vueltas dentro de la misma pantalla",
        rooms.size(), blocks, fitted, bySides, backToKnown, unfitting, confirmed, onlyAlike, wentRound);
  }

  /**
   * where the game is played, kept on the screen: a game the player is never seen stepping in -Zynaps' ship, scrolling-
   * reaches nothing, and WaysOut tells columns and lines from Integer.MAX_VALUE to Integer.MIN_VALUE. What is off the
   * screen is cut away; an axis with nothing left is the whole screen along it.
   */
  static int[] onTheScreen(int[] area) {
    int left = Math.max(0, area[0]), right = Math.min(31, area[1]), top = Math.max(0, area[2]), bottom = Math.min(191, area[3]);
    return left > right && top > bottom ? new int[]{0, 31, 0, 191}
        : left > right ? new int[]{0, 31, top, bottom} : top > bottom ? new int[]{left, right, 0, 191} : new int[]{left, right, top, bottom};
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
   * THE FOG: the squares beside rooms found where nothing has been found yet, but where a side of the room
   * is open -a gap the player fits through, along its edge, with nothing drawn in it-: what is likely to lie
   * beyond, not walked yet. Left, top, width and height of each, in the map's own pixels; they may lie out
   * of the map's bounds.
   */
  public synchronized List<int[]> unexplored() {
    Map<Room, int[]> placed = places();
    java.util.Set<Long> taken = new java.util.HashSet<>();
    for (int[] at : placed.values())
      taken.add((long) at[1] << 32 | at[2] & 0xffffffffL);
    int[] player = player();
    java.util.Set<Long> fog = new java.util.LinkedHashSet<>();
    for (Map.Entry<Room, int[]> one : placed.entrySet())
      for (int side = 0; side < 4; side++) {
        long beside = (long) (one.getValue()[1] + ACROSS[side]) << 32 | one.getValue()[2] + DOWN[side] & 0xffffffffL;
        if (!taken.contains(beside) && one.getKey().screen != null && open(one.getKey().screen, side, player))
          fog.add(beside);
      }
    List<int[]> squares = new ArrayList<>();
    for (long at : fog)
      squares.add(new int[]{(int) (at >> 32) * wide(), (int) at * high(), wide(), high()});
    return squares;
  }

  /**
   * whether a side of the room is open: along its edge, squares of eight by eight that are the room's
   * background -the square it has most of, its eight bytes and its colours: nothing at all in Jet Set Willy,
   * a pattern of dots in Saboteur- in a row at least as long as the player is high, or wide for the top and
   * the bottom.
   */
  private boolean open(byte[] screen, int side, int[] player) {
    int firstRow = area[2] / 8, lastRow = area[3] / 8;
    Map<String, Integer> squares = new HashMap<>();
    for (int row = firstRow; row <= lastRow; row++)
      for (int column = area[0]; column <= area[1]; column++)
        squares.merge(square(screen, column, row), 1, Integer::sum);
    String background = squares.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse("");
    boolean across = side >= 2;
    int edge = side == 0 ? area[1] : side == 1 ? area[0] : side == 2 ? lastRow : firstRow;
    int from = across ? area[0] : firstRow, to = across ? area[1] : lastRow;
    int needed = Math.max(1, across ? player[1] : (player[3] + 7) / 8), run = 0;
    for (int along = from; along <= to; along++) {
      run = square(screen, across ? along : edge, across ? edge : along).equals(background) ? run + 1 : 0;
      if (run >= needed)
        return true;
    }
    return false;
  }

  /** a square of eight by eight of the screen as it is drawn: its eight bytes and its colours. */
  private static String square(byte[] screen, int column, int row) {
    StringBuilder said = new StringBuilder(18);
    for (int line = row * 8; line < row * 8 + 8; line++)
      said.append((char) (screen[(line & 0xC0) << 5 | (line & 7) << 8 | (line & 0x38) << 2 | column] & 0xff));
    return said.append((char) (screen[6144 + row * 32 + column] & 0xff)).toString();
  }

  /** where each room the game numbers is drawn, by its number: left, top, width and height in the map's own pixels; the first room of a number. */
  public synchronized Map<Long, int[]> numbered() {
    Map<Long, int[]> squares = new HashMap<>();
    places().forEach((room, at) -> {
      if (room.number >= 0)
        squares.putIfAbsent((long) room.number, new int[]{at[1] * wide(), at[2] * high(), wide(), high()});
    });
    return squares;
  }

  /** where each room's square starts on the game's screen: the column's pixel and the line its picture is cut from. */
  public synchronized int[] cutFrom() {
    return new int[]{area[0] * 8, area[2]};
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
        square(pen, painted.computeIfAbsent(room.screen, this::cut), placed.get(room)[1] * wide(), placed.get(room)[2] * high());
    int[] at = nowAt();
    square(pen, cut(display), at[0], at[1]);
    pen.setColor(Color.RED);
    pen.drawRect(at[0], at[1], wide() - 1, high() - 1);
    pen.drawRect(at[0] + 1, at[1] + 1, wide() - 3, high() - 3);
  }

  /**
   * A room's picture on its square, edge to edge with its neighbours at any zoom: the square's corners
   * are worked out in the screen's own pixels, so where one room ends is exactly where the next begins.
   * Left to the pen, each picture is rounded on its own and a line of the background shows between two.
   */
  private void square(Graphics2D pen, BufferedImage picture, int x, int y) {
    java.awt.geom.AffineTransform zoomed = pen.getTransform();
    java.awt.geom.Point2D from = zoomed.transform(new java.awt.geom.Point2D.Double(x, y), null), to = zoomed.transform(new java.awt.geom.Point2D.Double(x + wide(), y + high()), null);
    pen.setTransform(new java.awt.geom.AffineTransform());
    pen.drawImage(picture, (int) Math.round(from.getX()), (int) Math.round(from.getY()), (int) Math.round(to.getX()), (int) Math.round(to.getY()), 0, 0, picture.getWidth(), picture.getHeight(), null);
    pen.setTransform(zoomed);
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

  private static byte[] romLetters() {
    try (java.io.InputStream rom = LeapMap.class.getResourceAsStream("/roms/48.rom")) {
      return rom == null ? null : java.util.Arrays.copyOfRange(rom.readAllBytes(), 0x3D00, 0x4000);
    } catch (java.io.IOException cannot) {
      return null;
    }
  }
}
