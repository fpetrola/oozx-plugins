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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * WHERE THE ROOM IS KEPT: the cell that says which room the player is in. Once it is known when the
 * player walks out of a room, such a cell is told by three things: it changes at nearly every way
 * out, it does not change while a room is stayed in, and it behaves as doors do -from one value, out
 * by one side, it always comes to the same value-. Rooms that look the same have different values in
 * it, which their pictures cannot tell.
 */
public final class RoomCell implements Technique {
  private static final Decl DECL = Decl.phase(8)
      .name("room cell")
      .says("the cell that changes when the player walks out of a room, keeps still while they stay, and leads from a value by a side always to the same value")
      .witness("jsw", "8420 changes at 100% of 119 ways out and the same door leads to the same room 95% of 21 times; Dynamite Dan CFCA 100% and 94%; Equinox 9EC1 100% and 98% of 184")
      .knob(Knob.of("near.a.way.out", 8, "ticks either side of the player's leap the cell may change in: games"
          + " write the room before or after they move the player, measured up to a few ticks"))
      .knob(Knob.of("changes.elsewhere.most", 0.05, "the share of the cell's changes that may fall away from"
          + " every change of room: the known cells have one stray change in eighty or more"))
      .knob(Knob.of("ways.out.it.changes.at", 0.9, "the share of the ways out the cell has to change at:"
          + " the known cells do at all of them, a few leaps are a room that goes round into itself"))
      .knob(Knob.of("same.door.same.room", 0.9, "how often a door walked again has to lead to the same value:"
          + " the known cells do 94% and more, the cells that only follow the screen 75% and less"))
      .knob(Knob.of("doors.walked.again", 3, "doors walked more than once the door test needs to say anything:"
          + " with one or two, any cell that changes at every way out passes it"))
      .frozenIn("CoordinatesTest");

  public Decl decl() {
    return DECL;
  }

  /** The cell the board says the room is kept in, when it is proven; -1 while it is not. */
  public static int on(Blackboard board) {
    return board.ofType("room_cell").stream().filter(fact -> fact.proof().holds()).mapToInt(Fact::lo).findFirst().orElse(-1);
  }

  private record Candidate(int cell, double changesAtWaysOut, int elsewhere, int changes, int values, int doorsAgain, int doorsAgreeing) {
    double sameDoor() {
      return doorsAgain == 0 ? 0.5 : (double) doorsAgreeing / doorsAgain;
    }

    double worth() {
      return changesAtWaysOut * sameDoor() * Math.min(values, 8);
    }
  }

  public Result run(Capture capture, Blackboard board) {
    Timeline timeline = capture.timeline();
    PlayerPosition.Kept kept = timeline == null ? null : PlayerPosition.keptOn(board);
    if (kept == null)
      return Result.of(List.of(), Map.of(), "===== ROOM CELL =====\n  nothing says where the player is, so nothing says when a room is left\n");
    int ticks = timeline.ticks(), near = (int) DECL.knob("near.a.way.out").value();
    WaysOut out = new WaysOut(timeline, kept);
    List<Integer> walked = new ArrayList<>();
    boolean[] byAWayOut = new boolean[ticks + 1];
    int left = 0;
    for (int at = 1; at < ticks; at++)
      if (out.left(at)) {
        left++;
        if (out.side(at) >= 0)
          walked.add(at);
        for (int around = Math.max(0, at - near); around <= Math.min(ticks, at + near); around++)
          byAWayOut[around] = true;
      }
    List<Candidate> candidates = new ArrayList<>();
    for (int cell = Screen.END; cell < 0x10000 && !walked.isEmpty(); cell++) {
      int[] changes = timeline.changesOf(cell);
      if (changes.length < 3 || changes.length > 4 * left + 10)
        continue;
      int elsewhere = 0;
      boolean[] changedAt = new boolean[ticks + 1];
      for (int change : changes) {
        changedAt[change >>> 8] = true;
        elsewhere += byAWayOut[change >>> 8] ? 0 : 1;
      }
      if (elsewhere > DECL.knob("changes.elsewhere.most").value() * changes.length)
        continue;
      int[] trail = timeline.trail(cell);
      int at = 0, again = 0, agreeing = 0;
      Map<Integer, Integer> leadsTo = new LinkedHashMap<>();
      TreeSet<Integer> values = new TreeSet<>();
      for (int wayOut : walked) {
        boolean changed = false;
        for (int around = Math.max(1, wayOut - near); around <= Math.min(ticks - 1, wayOut + near); around++)
          changed |= changedAt[around];
        at += changed ? 1 : 0;
        int from = trail[Math.max(0, wayOut - near - 1)], to = trail[Math.min(ticks - 1, wayOut + near)];
        values.add(to);
        Integer led = leadsTo.putIfAbsent(from << 2 | out.side(wayOut), to);
        if (led != null) {
          again++;
          agreeing += led == to ? 1 : 0;
        }
      }
      candidates.add(new Candidate(cell, (double) at / walked.size(), elsewhere, changes.length, values.size(), again, agreeing));
    }
    candidates.sort(Comparator.comparingDouble(Candidate::worth).reversed().thenComparingInt(Candidate::cell));
    StringBuilder report = new StringBuilder(String.format("===== ROOM CELL =====%n  %d ways out walked, %d changes of room, %d cells change only by them%n", walked.size(), left, candidates.size()));
    for (Candidate one : candidates.subList(0, Math.min(5, candidates.size())))
      report.append(String.format("  %04X changes at %.0f%% of the ways out, %d of its %d changes elsewhere, %d values, the same door the same room %d of %d times%n",
          one.cell, one.changesAtWaysOut * 100, one.elsewhere, one.changes, one.values, one.doorsAgreeing, one.doorsAgain));
    if (candidates.isEmpty())
      return Result.of(List.of(), Map.of(), report.append("  no cell changes only when a room is left\n").toString());
    Candidate best = candidates.get(0);
    String how = String.format("changes at %.0f%% of %d ways out, the same door leads to the same value %d of %d times", best.changesAtWaysOut * 100, walked.size(), best.doorsAgreeing, best.doorsAgain);
    Proof proof = best.changesAtWaysOut < DECL.knob("ways.out.it.changes.at").value() ? Proof.ambiguous("it does not change at every way out; " + how)
        : best.doorsAgain < DECL.knob("doors.walked.again").value() ? Proof.ambiguous("too few doors were walked twice to tell it from a cell that follows the screen; " + how)
        : best.sameDoor() < DECL.knob("same.door.same.room").value() ? Proof.ambiguous("the same door does not always lead to the same value; " + how)
        : Proof.proven("it changes when a room is walked out of, keeps still in between, and the same door leads to the same value; " + how);
    report.append(String.format("  %04X: %s (%s)%n", best.cell, proof.verdict(), proof.reason()));
    Fact fact = Fact.of(8, DECL.name(), "room_cell", String.format("%04X", best.cell), best.cell, best.cell,
        proof.with("ways_out", walked.size()).with("changes_at", best.changesAtWaysOut).with("same_door", best.sameDoor()).with("values", best.values));
    return Result.of(List.of(fact), Map.of("cell", best.cell), report.toString());
  }
}
