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
package com.fpetrola.z80.method.techniques;

import com.fpetrola.z80.method.Blackboard;
import com.fpetrola.z80.method.Capture;
import com.fpetrola.z80.method.Decl;
import com.fpetrola.z80.method.Fact;
import com.fpetrola.z80.method.Knob;
import com.fpetrola.z80.method.Proof;
import com.fpetrola.z80.method.Technique;
import com.fpetrola.z80.method.Timeline;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * WHERE THE ROOM IS KEPT: the cell that says which room the player is in. Once it is known when a
 * room is left, hundreds of cells change only then -the room's own data, what moves in it-. The one
 * that says the room is told by what it holds: whenever it holds a value again the screen shows the
 * same room again as the first time or the last time it held it -Bruce Lee's lanterns go as they are
 * taken, so a room is not as it was at first-. Of the cells that do -any of them tells the rooms apart- the one whose values fill
 * their range best: rooms are counted, the rest is scattered over the byte. That is no condition,
 * since a game half walked has only seen some of its rooms. Rooms that look the same have different
 * values in the cell, which their pictures cannot tell.
 *
 * <p>A recording that comes back to few rooms cannot tell, unless the game knew which room it went
 * into before leaving: see {@link #toldBeforeLeaving}. Otherwise nothing is proven from it, and
 * nothing is refuted either.
 */
public final class RoomCell implements Technique {
  private static final Decl DECL = Decl.phase(8)
      .name("room cell")
      .says("of the cells that change only when a room is left, the one that shows the same room whenever it holds the same value, and whose values fill their range")
      .witness("jsw", "8420: the same room 61 of 62 times it holds a value again, 59 values in 0..60; the next cell 59 of 70 and 85%."
          + " Dynamite Dan CFCA 44 of 44 and 83% against 27 of 46 and 13%; Dynamite Dan II 5BD9 153 of 153; Equinox 9EC1 279 of 297 and 98% against 234 of 323 and 39%")
      .knob(Knob.of("near.a.way.out", 8, "ticks either side of a change of room the cell may change in: games"
          + " write the room before or after they move the player, measured up to a few ticks"))
      .knob(Knob.of("changes.elsewhere.most", 0.05, "the share of the cell's changes that may fall away from"
          + " every change of room: the known cells have one stray change in eighty or more"))
      .knob(Knob.of("ways.out.it.changes.at", 0.5, "the share of the ways out walked a cell has to change at to be"
          + " looked at: the room cells do at 80% and more, and some leaps found are no way out"))
      .knob(Knob.of("same.value.same.room", 0.9, "how often the screen has to show the same room when the cell"
          + " holds a value again: the room cells of the games walked well give 94% to 100%"))
      .knob(Knob.of("times.come.back", 10, "times a room has to be come back to in the recording for the cell"
          + " to be proven: a short recording walks through a few rooms once and tells nothing either way"))
      .knob(Knob.of("ways.out.told", 10, "ways out whose new room the game knew before leaving that prove the cell"
          + " in a recording that comes back to few rooms: Wanted: Monty Mole tells 26 of 26 and comes back 7 times"))
      .knob(Knob.of("rooms.one.door.leads.to", 3, "rooms one door of a number has to lead to for the number to be several"
          + " rooms: two may be one of the game's doors that lead elsewhere now and then"))
      .frozenIn("CoordinatesTest");

  public Decl decl() {
    return DECL;
  }

  /**
   * The cells the board says the room is kept in, when that is proven: the one that numbers the rooms
   * and, where the game uses a number for several rooms, the one that tells those apart. None while
   * nothing is proven.
   */
  public static int[] on(Blackboard board) {
    return java.util.stream.Stream.of("room_cell", "room_apart").flatMap(type -> board.ofType(type).stream()).filter(fact -> fact.proof().holds()).mapToInt(Fact::lo).toArray();
  }

  /** what a cell held in the middle of each stay. */
  private static int[] heldIn(Timeline timeline, List<Stays.Stay> stays, int cell) {
    int[] trail = timeline.trail(cell), held = new int[stays.size()];
    for (int at = 0; at < held.length; at++)
      held[at] = trail[Math.min(timeline.ticks() - 1, (stays.get(at).from() + stays.get(at).to()) / 2)];
    return held;
  }

  /** for each door -a room walked out of by a side- the rooms it was seen to lead to, with the room left and the room come into told by what they are given as. */
  private static Map<Long, TreeSet<Long>> doors(List<Stays.Stay> stays, long[] left, long[] cameInto) {
    Map<Long, TreeSet<Long>> leadsTo = new HashMap<>();
    for (int at = 1; at < left.length; at++)
      if (stays.get(at).side() >= 0 && cameInto[at] != left[at - 1])
        leadsTo.computeIfAbsent(left[at - 1] << 2 | stays.get(at).side(), door -> new TreeSet<>()).add(cameInto[at]);
    return leadsTo;
  }

  /**
   * A NUMBER THAT IS SEVERAL ROOMS: a room one door of which leads to three rooms or more is not one
   * room -the game uses the number again: the room the player is carried in from one level to the
   * next-. The cell that tells those apart changes only while the player is in such a room, never
   * anywhere else, and with what it holds when the room is left every door of the number leads to one
   * room. Of the cells that do, the one with the fewest values, and the lowest; -1 when no number is
   * several rooms or no cell tells them apart.
   */
  private int tellingApart(Timeline timeline, List<Stays.Stay> stays, int roomCell, StringBuilder report) {
    int ticks = timeline.ticks();
    int[] room = heldIn(timeline, stays, roomCell), roomAt = timeline.trail(roomCell);
    long[] alone = java.util.Arrays.stream(room).asLongStream().toArray();
    TreeSet<Integer> several = new TreeSet<>();
    doors(stays, alone, alone).forEach((door, rooms) -> {
      if (rooms.size() >= DECL.knob("rooms.one.door.leads.to").value())
        several.add((int) (door >> 2));
    });
    if (several.isEmpty())
      return -1;
    int best = -1, fewest = Integer.MAX_VALUE;
    for (int cell = Screen.END; cell < 0x10000; cell++) {
      int[] changes = timeline.changesOf(cell);
      if (cell == roomCell || changes.length < 2 || changes.length > stays.size())
        continue;
      boolean onlyInThem = true;
      TreeSet<Integer> values = new TreeSet<>();
      for (int change : changes) {
        int at = Math.min(ticks - 1, change >>> 8);
        values.add(change & 0xff);
        // what happens before the first room is left is the game starting, not the player being carried
        onlyInThem &= at <= stays.get(0).to() || several.contains(roomAt[at]) && several.contains(roomAt[Math.max(0, at - 1)]);
      }
      if (!onlyInThem || values.size() >= fewest)
        continue;
      int[] trail = timeline.trail(cell);
      long[] left = new long[room.length], cameInto = new long[room.length];
      for (int at = 0; at < room.length; at++) {
        left[at] = (long) trail[Math.min(ticks - 1, stays.get(at).to() - 1)] << 8 | room[at];
        cameInto[at] = (long) trail[stays.get(at).from()] << 8 | room[at];
      }
      if (doors(stays, left, cameInto).entrySet().stream().allMatch(door -> door.getValue().size() == 1 || !several.contains((int) (door.getKey() >> 2 & 0xff)))) {
        best = cell;
        fewest = values.size();
      }
    }
    report.append(String.format("  the numbers %s are several rooms each -one door of theirs leads to three rooms or more-; %s%n", several,
        best < 0 ? "no cell tells them apart" : String.format("%04X tells them apart, with %d values", best, fewest)));
    return best;
  }

  /**
   * THE GAME KNEW THE NEXT ROOM: leaving by a side, the cell takes a value it could be told before
   * leaving. Either it was waiting in a cell of that side's own -a table of neighbours: Jet Set Willy
   * 80E9..80EC, Wanted: Monty Mole C520..C523, Rex- or it is the room left plus a step of that side's
   * own that the opposite side undoes -what is only turned on and off is no step, so some side has to take it from more than
   * one room: which half of the pyramid King's Valley is in-, along every way the player left by -a grid: Dynamite Dan ±1 and
   * ±8, Abu Simbel ±1 and ±5, Preliminary Monty its column and its row in two cells-. A count of visits
   * steps the same way out of every side, and no copy of the room waits in a cell per side. The tables
   * are looked for only when a cell is given, all but which is searched: the whole memory. How many ways out the sides that tell
   * told; 0 when no two sides tell.
   */
  private static int toldBeforeLeaving(Timeline timeline, List<Stays.Stay> stays, int[] values, int mask, int tablesBut, int near, double share) {
    return toldBeforeLeaving(timeline, stays, values, mask, tablesBut, near, share, false);
  }

  /**
   * the same; strictly, a side that always leads to the same room tells no table: some cell always holds any one value -a
   * grid's side walked out of one room only, Draconus's down from 3 to 23-. Asked so only when a finer cell is weighed
   * against the best: a table of neighbours one side of which was walked out of one room only still proves the room cell.
   */
  private static int toldBeforeLeaving(Timeline timeline, List<Stays.Stay> stays, int[] values, int mask, int tablesBut, int near, double share, boolean strictly) {
    int ticks = timeline.ticks(), byTable = 0, told = 0;
    boolean fromSeveral = false;
    int[] step = new int[4], exits = new int[4];
    for (int side = 0; side < 4; side++) {
      Map<Integer, Integer> steps = new HashMap<>();
      Map<Integer, TreeSet<Integer>> takenFrom = new HashMap<>();
      java.util.BitSet waiting = null;
      TreeSet<Integer> cameInto = new TreeSet<>();
      int changed = 0;
      for (int at = 1; at < stays.size(); at++) {
        if (stays.get(at).side() != side)
          continue;
        exits[side]++;
        int before = Math.max(0, stays.get(at - 1).to() - 1 - near), was = values[before];
        int now = values[Math.min(ticks - 1, (stays.get(at).from() + stays.get(at).to()) / 2)];
        if (was == now)
          continue;
        changed++;
        cameInto.add(now);
        steps.merge((now - was) & mask, 1, Integer::sum);
        takenFrom.computeIfAbsent((now - was) & mask, taken -> new TreeSet<>()).add(was);
        if (tablesBut < 0)
          continue;
        if (waiting == null) {
          waiting = new java.util.BitSet();
          for (int other = Screen.END; other < 0x10000; other++)
            if (other != tablesBut && timeline.heldAt(other, before) == now)
              waiting.set(other);
        } else
          for (int other = waiting.nextSetBit(0); other >= 0; other = waiting.nextSetBit(other + 1))
            if (timeline.heldAt(other, before) != now)
              waiting.clear(other);
      }
      Map.Entry<Integer, Integer> most = steps.entrySet().stream().max(Map.Entry.comparingByValue()).orElse(null);
      if (waiting != null && !waiting.isEmpty() && (!strictly || cameInto.size() >= 2)) {
        byTable++;
        told += changed;
      } else if (most != null && most.getKey() != 0 && most.getValue() >= share * changed) {
        step[side] = most.getKey();
        fromSeveral |= takenFrom.get(most.getKey()).size() > 1;
        told += most.getValue();
      }
    }
    boolean grid = fromSeveral && exits[0] + exits[1] + exits[2] + exits[3] > 0;
    for (int side = 0; side < 4; side += 2)
      grid &= exits[side] + exits[side + 1] == 0 || step[side] != step[side + 1] && (step[side] + step[side + 1] & mask) == 0;
    return byTable >= 2 || grid ? told : 0;
  }

  /** a cell, or two -the low byte and the high one of an address, as Saboteur keeps the address of its room's data-, as one number. */
  private record Candidate(int cell, boolean word, double changesAtWaysOut, int values, int least, int greatest, int cameBack, int sameRoom) {
    String said() {
      return word ? String.format("%04X con %04X", cell, cell + 1) : String.format("%04X", cell);
    }

    double fills() {
      return (double) values / (greatest - least + 1);
    }

    double sameRoomShare() {
      return cameBack == 0 ? 0.5 : (double) sameRoom / cameBack;
    }

    int[] trail(Timeline timeline) {
      int[] low = timeline.trail(cell);
      if (!word)
        return low;
      int[] high = timeline.trail(cell + 1), both = new int[low.length];
      for (int at = 0; at < both.length; at++)
        both[at] = low[at] | high[at] << 8;
      return both;
    }

    double worth() {
      return sameRoomShare() * fills() * changesAtWaysOut;
    }
  }

  /** the cell, or the two together, as a room cell: null when it changes away from the ways out or not at enough of them. */
  private static Candidate candidate(Timeline timeline, Stays stays, List<Stays.Stay> all, boolean[] byAChange, int walked, Map<Long, Boolean> alike,
                                     int cell, boolean word, int[] trail, int[] changes) {
    int ticks = timeline.ticks();
    if (changes.length < 3 || changes.length > 4 * all.size() + 10)
      return null;
    int elsewhere = 0;
    for (int change : changes)
      elsewhere += byAChange[change >>> 8] ? 0 : 1;
    if (elsewhere > DECL.knob("changes.elsewhere.most").value() * changes.length)
      return null;
    int[] held = new int[all.size()];
    int changedAt = 0;
    TreeSet<Integer> values = new TreeSet<>();
    for (int at = 0; at < held.length; at++) {
      held[at] = trail[Math.min(ticks - 1, (all.get(at).from() + all.get(at).to()) / 2)];
      values.add(held[at]);
      changedAt += at > 0 && all.get(at).side() >= 0 && held[at] != held[at - 1] ? 1 : 0;
    }
    if (changedAt < DECL.knob("ways.out.it.changes.at").value() * walked)
      return null;
    int cameBack = 0, sameRoom = 0;
    Map<Integer, Integer> firstStayOf = new HashMap<>(), lastStayOf = new HashMap<>();
    for (int at = 0; at < held.length; at++) {
      if (all.get(at).picture() == null)
        continue;
      Integer first = firstStayOf.putIfAbsent(held[at], at), last = lastStayOf.put(held[at], at);
      if (first != null) {
        cameBack++;
        sameRoom += alike(stays, all, alike, first, at) || alike(stays, all, alike, last, at) ? 1 : 0;
      }
    }
    return new Candidate(cell, word, (double) changedAt / walked, values.size(), values.first(), values.last(), cameBack, sameRoom);
  }

  /**
   * A ROOM HAS ONE DRAWING, A DRAWING IS SEVERAL ROOMS: Draconus keeps the room at ED59 and which drawing it has at ED46,
   * and the drawings, numbered in order, fill their range better. Both show the same room whenever they hold a value again:
   * rooms drawn alike look alike, so the pictures cannot tell the two apart. Of the cells that do, one whose value in every
   * stay tells what the best holds, with more values, tells rooms the best does not, if the game knew what it would hold
   * before leaving -a grid, a table of neighbours: ED59 steps ±1 and ±20-, which a byte of a drawing does not. Not a word:
   * its two bytes always tell more than either.
   */
  private static Candidate finest(Timeline timeline, List<Stays.Stay> all, List<Candidate> candidates, Candidate best, double sameRoomAtLeast, double comeBackAtLeast, int near) {
    java.util.function.Predicate<Candidate> holds = one -> !one.word && one.sameRoomShare() >= sameRoomAtLeast && one.cameBack >= comeBackAtLeast;
    for (boolean finer = holds.test(best); finer; ) {
      finer = false;
      int[] coarse = heldIn(timeline, all, best.cell);
      for (Candidate one : candidates)
        if (one.values > best.values && holds.test(one) && tells(heldIn(timeline, all, one.cell), coarse)
            && toldBeforeLeaving(timeline, all, timeline.trail(one.cell), 0xff, one.cell, near, sameRoomAtLeast, true) >= DECL.knob("ways.out.told").value()) {
          best = one;
          finer = true;
          break;
        }
    }
    return best;
  }

  /** whether what one cell holds in each stay always goes with the same value of the other. */
  private static boolean tells(int[] one, int[] other) {
    Map<Integer, Integer> with = new HashMap<>();
    for (int at = 0; at < one.length; at++)
      if (with.getOrDefault(one[at], other[at]) != other[at])
        return false;
      else
        with.put(one[at], other[at]);
    return true;
  }

  /** whether two stays show one room, each pair compared once. */
  private static boolean alike(Stays stays, List<Stays.Stay> all, Map<Long, Boolean> alike, int one, int other) {
    return alike.computeIfAbsent((long) one << 32 | other, pair -> stays.alike(all.get(one).picture(), all.get(other).picture()));
  }

  public Result run(Capture capture, Blackboard board) {
    Timeline timeline = capture.timeline();
    PlayerPosition.Kept kept = timeline == null ? null : PlayerPosition.keptOn(board);
    if (kept == null)
      return Result.of(List.of(), Map.of(), "===== ROOM CELL =====\n  nothing says where the player is, so nothing says when a room is left\n");
    int ticks = timeline.ticks(), near = (int) DECL.knob("near.a.way.out").value();
    WaysOut out = new WaysOut(timeline, kept);
    Stays stays = new Stays(timeline, out, out::left);
    List<Stays.Stay> all = stays.all();
    boolean[] byAChange = new boolean[ticks + 1];
    int walked = 0;
    for (Stays.Stay stay : all) {
      walked += stay.side() >= 0 ? 1 : 0;
      for (int around = Math.max(0, stay.from() - near); around <= Math.min(ticks, stay.from() + near); around++)
        byAChange[around] = true;
    }
    Map<Long, Boolean> alike = new HashMap<>();
    List<Candidate> candidates = new ArrayList<>();
    java.util.BitSet unseen = unseen(timeline);
    for (int cell = 0x4000; cell < 0x10000 && walked > 0; cell++) {
      if (cell < Screen.END && !unseen.get(cell))
        continue;
      int[] trail = timeline.trail(cell);
      Candidate one = candidate(timeline, stays, all, byAChange, walked, alike, cell, false, trail, timeline.changesOf(cell));
      if (one != null)
        candidates.add(one);
      if (cell + 1 < 0x10000 && timeline.changesOf(cell + 1).length > 0 && timeline.changesOf(cell).length > 0) {
        int[] word = new Candidate(cell, true, 0, 0, 0, 0, 0, 0).trail(timeline);
        int[] changes = java.util.stream.IntStream.concat(java.util.Arrays.stream(timeline.changesOf(cell)), java.util.Arrays.stream(timeline.changesOf(cell + 1))).toArray();
        Candidate both = candidate(timeline, stays, all, byAChange, walked, alike, cell, true, word, changes);
        if (both != null)
          candidates.add(both);
      }
    }
    double sameRoomAtLeast = DECL.knob("same.value.same.room").value(), comeBackAtLeast = DECL.knob("times.come.back").value();
    // those that show the same room whenever they hold a value again come first: any of them tells the rooms apart, and the best of them is the one that fills its range;
    // one that showed another room comes after one the recording came back to too few times to tell
    candidates.sort(Comparator.comparing((Candidate one) -> one.sameRoomShare() < sameRoomAtLeast).thenComparing(one -> one.cameBack < comeBackAtLeast)
        .thenComparing(Comparator.comparingDouble(Candidate::worth).reversed()).thenComparingInt(Candidate::cell));
    StringBuilder report = new StringBuilder(String.format("===== ROOM CELL =====%n  %d stays, %d of them walked into; %d cells change only when a room is left%n", all.size(), walked, candidates.size()));
    for (Candidate one : candidates.subList(0, Math.min(5, candidates.size())))
      report.append(String.format("  %s the same room %d of the %d times it holds a value again, %d values in %d..%d (%.0f%%), changes at %.0f%% of the ways out%n",
          one.said(), one.sameRoom, one.cameBack, one.values, one.least, one.greatest, one.fills() * 100, one.changesAtWaysOut * 100));
    if (candidates.isEmpty())
      return Result.of(List.of(), Map.of(), report.append("  no cell changes only when a room is left\n").toString());
    Candidate best = finest(timeline, all, candidates, candidates.get(0), sameRoomAtLeast, comeBackAtLeast, near);
    if (best != candidates.get(0))
      report.append(String.format("  %s tells what %s holds in every stay, with %d values against %d, and the game knew it before leaving: a room has one drawing, a drawing is several rooms%n",
          best.said(), candidates.get(0).said(), best.values, candidates.get(0).values));
    int told = 0;
    if (!best.word && best.cameBack < comeBackAtLeast && best.sameRoomShare() >= sameRoomAtLeast)
      told = toldBeforeLeaving(timeline, all, timeline.trail(best.cell), 0xff, best.cell, near, sameRoomAtLeast);
    else if (best.cameBack < comeBackAtLeast || best.sameRoomShare() < sameRoomAtLeast)
      for (Candidate one : candidates) {
        int byGrid = toldBeforeLeaving(timeline, all, one.trail(timeline), one.word ? 0xffff : 0xff, -1, near, sameRoomAtLeast);
        if (byGrid >= DECL.knob("ways.out.told").value()) {
          best = one;
          told = byGrid;
          break;
        }
      }
    String how = String.format("the same room %d of the %d times it holds a value again, %d values in %d..%d, changes at %.0f%% of %d ways out",
        best.sameRoom, best.cameBack, best.values, best.least, best.greatest, best.changesAtWaysOut * 100, walked);
    Proof proof = told >= DECL.knob("ways.out.told").value() ? Proof.proven("the game knew the room it went into before leaving, in " + told + " ways out; " + how)
        : best.cameBack < comeBackAtLeast ? Proof.ambiguous("the recording comes back to too few rooms to tell; " + how)
        : best.sameRoomShare() < sameRoomAtLeast ? Proof.ambiguous("the same value does not always show the same room; " + how)
        : Proof.proven("it changes only when a room is left and the same value shows the same room; " + how);
    int level = -1;
    if (!proof.holds() && !best.word && best.cameBack >= comeBackAtLeast && best.sameRoomShare() < sameRoomAtLeast) {
      level = level(timeline, stays, all, byAChange, walked, alike, best, near, sameRoomAtLeast, comeBackAtLeast);
      if (level >= 0)
        proof = Proof.proven(String.format("with the level kept at %04X the same values show the same room; %s", level, how));
    }
    report.append(String.format("  %s: %s (%s)%n", best.said(), proof.verdict(), proof.reason()));
    Fact fact = Fact.of(8, DECL.name(), "room_cell", String.format("%04X", best.cell), best.cell, best.cell,
        proof.with("came_back", best.cameBack).with("same_room", best.sameRoomShare()).with("fills", best.fills()).with("changes_at", best.changesAtWaysOut));
    if (level >= 0)
      return Result.of(List.of(fact, Fact.of(8, DECL.name(), "room_apart", String.format("%04X", level), level, level,
          Proof.proven("the level the room cell is a room of: it changes only when the player is carried, never when a room is walked out of").with("room_cell", best.cell))),
          Map.of("cell", best.cell, "apart", level), report.toString());
    if (best.word)
      return Result.of(proof.holds() ? List.of(fact, Fact.of(8, DECL.name(), "room_apart", String.format("%04X", best.cell + 1), best.cell + 1, best.cell + 1,
          Proof.proven("the high byte of the address the room is kept as").with("room_cell", best.cell))) : List.of(fact), Map.of("cell", best.cell), report.toString());
    int apart = proof.holds() ? tellingApart(timeline, all, best.cell, report) : -1;
    if (apart < 0)
      return Result.of(List.of(fact), Map.of("cell", best.cell), report.toString());
    return Result.of(List.of(fact, Fact.of(8, DECL.name(), "room_apart", String.format("%04X", apart), apart, apart,
        Proof.proven("a number of the room cell is several rooms; this cell changes only while the player is in one of them, and with it each of its doors leads to one room").with("room_cell", best.cell))), Map.of("cell", best.cell, "apart", apart), report.toString());
  }

  /**
   * THE LEVEL: King's Valley keeps only which half of the pyramid the player is in; the pyramid is kept
   * apart, in a cell that changes only while the player is carried -between pyramids-, never in a room the
   * player walked into or out of. Of the cells that change only then, the one with which the room cell
   * shows the same room whenever the two hold the same values again; the one with the fewest values, and
   * the lowest. -1 when none does.
   */
  private static int level(Timeline timeline, Stays stays, List<Stays.Stay> all, boolean[] byAChange, int walked, Map<Long, Boolean> alike,
                           Candidate best, int near, double sameRoomAtLeast, double comeBackAtLeast) {
    int ticks = timeline.ticks();
    boolean[] carried = new boolean[ticks + 1];
    for (int at = 0; at < all.size(); at++) {
      Stays.Stay stay = all.get(at);
      boolean walkedIn = stay.side() >= 0, walkedOut = at + 1 < all.size() && all.get(at + 1).side() >= 0;
      // what happens before the first room is left is the game starting; a stay not walked out of ends with the player carried
      if (at == 0 || !walkedOut)
        for (int tick = Math.max(0, stay.from() - near); tick <= Math.min(ticks, stay.to() + near); tick++)
          carried[tick] = true;
      else if (!walkedIn)
        for (int tick = Math.max(0, stay.from() - near); tick <= Math.min(ticks, stay.from() + near); tick++)
          carried[tick] = true;
    }
    for (int at = 0; at < all.size(); at++)
      if (all.get(at).side() >= 0)
        for (int tick = Math.max(0, all.get(at).from() - near); tick <= Math.min(ticks, all.get(at).from() + near); tick++)
          carried[tick] = false;
    // the screens between levels are no rooms: only the stays walked into or out of are
    List<Stays.Stay> rooms = new ArrayList<>();
    for (int at = 0; at < all.size(); at++)
      if (all.get(at).side() >= 0 || at + 1 < all.size() && all.get(at + 1).side() >= 0)
        rooms.add(all.get(at));
    int[] room = timeline.trail(best.cell());
    java.util.BitSet unseen = unseen(timeline);
    int found = -1, fewest = Integer.MAX_VALUE;
    for (int cell = 0x4000; cell < 0x10000; cell++) {
      if (cell == best.cell() || cell < Screen.END && !unseen.get(cell))
        continue;
      int[] changes = timeline.changesOf(cell);
      if (changes.length == 0)
        continue;
      boolean onlyCarried = true;
      for (int change : changes)
        onlyCarried &= carried[Math.min(ticks, change >>> 8)];
      if (!onlyCarried)
        continue;
      int[] its = timeline.trail(cell), both = new int[ticks];
      TreeSet<Integer> values = new TreeSet<>();
      for (Stays.Stay stay : all)
        values.add(its[Math.min(ticks - 1, (stay.from() + stay.to()) / 2)]);
      if (values.size() < 2 || values.size() >= fewest)
        continue;
      for (int tick = 0; tick < ticks; tick++)
        both[tick] = room[tick] | its[tick] << 8;
      Candidate together = candidate(timeline, stays, rooms, byAChange, walked, new HashMap<>(), best.cell(), false, both, timeline.changesOf(best.cell()));
      if (together != null && together.cameBack >= comeBackAtLeast && together.sameRoomShare() >= sameRoomAtLeast) {
        found = cell;
        fewest = values.size();
      }
    }
    return found;
  }

  /**
   * THE SCREEN NEVER SEEN: Jet Set Willy II keeps the player's X and Y and the room in screen bytes
   * whose attribute has the ink the colour of the paper all the game long, so they are never seen. Those
   * bytes are cells like any other; the rest of the screen is the drawing.
   */
  static java.util.BitSet unseen(Timeline timeline) {
    java.util.BitSet unseen = new java.util.BitSet();
    for (int square = 0; square < 768; square++) {
      int attribute = Screen.ATTRIBUTES + square;
      boolean hidden = hides(timeline.initial(attribute));
      for (int change : timeline.changesOf(attribute))
        hidden &= hides(change & 0xff);
      if (hidden)
        for (int line = 0; line < 8; line++)
          unseen.set(0x4000 | (square / 256) << 11 | line << 8 | square % 256);
    }
    return unseen;
  }

  private static boolean hides(int attribute) {
    return (attribute & 7) == (attribute >> 3 & 7);
  }

}
