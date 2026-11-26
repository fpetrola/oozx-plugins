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
 * same room again, and its values fill their range -rooms are counted, the rest is scattered over the
 * byte-. Rooms that look the same have different values in it, which their pictures cannot tell.
 *
 * <p>A recording that comes back to few rooms cannot tell: nothing is proven from it, and nothing
 * is refuted either.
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
      .knob(Knob.of("values.fill.their.range", 0.5, "the share of the range between its least and greatest value"
          + " the cell's values fill: the room cells give 65% to 100%, the other cells 20% and less"))
      .knob(Knob.of("times.come.back", 10, "times a room has to be come back to in the recording for the cell"
          + " to be proven: a short recording walks through a few rooms once and tells nothing either way"))
      .frozenIn("CoordinatesTest");

  public Decl decl() {
    return DECL;
  }

  /** The cell the board says the room is kept in, when it is proven; -1 while it is not. */
  public static int on(Blackboard board) {
    return board.ofType("room_cell").stream().filter(fact -> fact.proof().holds()).mapToInt(Fact::lo).findFirst().orElse(-1);
  }

  private record Candidate(int cell, double changesAtWaysOut, int values, int least, int greatest, int cameBack, int sameRoom) {
    double fills() {
      return (double) values / (greatest - least + 1);
    }

    double sameRoomShare() {
      return cameBack == 0 ? 0.5 : (double) sameRoom / cameBack;
    }

    double worth() {
      return sameRoomShare() * fills() * changesAtWaysOut;
    }
  }

  public Result run(Capture capture, Blackboard board) {
    Timeline timeline = capture.timeline();
    PlayerPosition.Kept kept = timeline == null ? null : PlayerPosition.keptOn(board);
    if (kept == null)
      return Result.of(List.of(), Map.of(), "===== ROOM CELL =====\n  nothing says where the player is, so nothing says when a room is left\n");
    int ticks = timeline.ticks(), near = (int) DECL.knob("near.a.way.out").value();
    Stays stays = new Stays(timeline, new WaysOut(timeline, kept));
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
    for (int cell = Screen.END; cell < 0x10000 && walked > 0; cell++) {
      int[] changes = timeline.changesOf(cell);
      if (changes.length < 3 || changes.length > 4 * all.size() + 10)
        continue;
      int elsewhere = 0;
      for (int change : changes)
        elsewhere += byAChange[change >>> 8] ? 0 : 1;
      if (elsewhere > DECL.knob("changes.elsewhere.most").value() * changes.length)
        continue;
      int[] trail = timeline.trail(cell), held = new int[all.size()];
      int changedAt = 0;
      TreeSet<Integer> values = new TreeSet<>();
      for (int at = 0; at < held.length; at++) {
        held[at] = trail[Math.min(ticks - 1, (all.get(at).from() + all.get(at).to()) / 2)];
        values.add(held[at]);
        changedAt += at > 0 && all.get(at).side() >= 0 && held[at] != held[at - 1] ? 1 : 0;
      }
      if (changedAt < DECL.knob("ways.out.it.changes.at").value() * walked)
        continue;
      int cameBack = 0, sameRoom = 0;
      Map<Integer, Integer> firstStayOf = new HashMap<>();
      for (int at = 0; at < held.length; at++) {
        if (all.get(at).picture() == null)
          continue;
        Integer first = firstStayOf.putIfAbsent(held[at], at);
        if (first != null) {
          int now = at;
          cameBack++;
          sameRoom += alike.computeIfAbsent((long) first << 32 | at, pair -> stays.alike(all.get(first).picture(), all.get(now).picture())) ? 1 : 0;
        }
      }
      candidates.add(new Candidate(cell, (double) changedAt / walked, values.size(), values.first(), values.last(), cameBack, sameRoom));
    }
    candidates.sort(Comparator.comparingDouble(Candidate::worth).reversed().thenComparingInt(Candidate::cell));
    StringBuilder report = new StringBuilder(String.format("===== ROOM CELL =====%n  %d stays, %d of them walked into; %d cells change only when a room is left%n", all.size(), walked, candidates.size()));
    for (Candidate one : candidates.subList(0, Math.min(5, candidates.size())))
      report.append(String.format("  %04X the same room %d of the %d times it holds a value again, %d values in %d..%d (%.0f%%), changes at %.0f%% of the ways out%n",
          one.cell, one.sameRoom, one.cameBack, one.values, one.least, one.greatest, one.fills() * 100, one.changesAtWaysOut * 100));
    if (candidates.isEmpty())
      return Result.of(List.of(), Map.of(), report.append("  no cell changes only when a room is left\n").toString());
    Candidate best = candidates.get(0);
    String how = String.format("the same room %d of the %d times it holds a value again, %d values in %d..%d, changes at %.0f%% of %d ways out",
        best.sameRoom, best.cameBack, best.values, best.least, best.greatest, best.changesAtWaysOut * 100, walked);
    Proof proof = best.cameBack < DECL.knob("times.come.back").value() ? Proof.ambiguous("the recording comes back to too few rooms to tell; " + how)
        : best.sameRoomShare() < DECL.knob("same.value.same.room").value() ? Proof.ambiguous("the same value does not always show the same room; " + how)
        : best.fills() < DECL.knob("values.fill.their.range").value() ? Proof.ambiguous("its values are scattered over their range; " + how)
        : Proof.proven("it changes only when a room is left, the same value shows the same room, and its values fill their range; " + how);
    report.append(String.format("  %04X: %s (%s)%n", best.cell, proof.verdict(), proof.reason()));
    Fact fact = Fact.of(8, DECL.name(), "room_cell", String.format("%04X", best.cell), best.cell, best.cell,
        proof.with("came_back", best.cameBack).with("same_room", best.sameRoomShare()).with("fills", best.fills()).with("changes_at", best.changesAtWaysOut));
    return Result.of(List.of(fact), Map.of("cell", best.cell), report.toString());
  }
}
