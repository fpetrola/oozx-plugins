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

package com.fpetrola.z80.method;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * HOW THE PHASES ARE PROCESSED. Runs what the scenario declared: the phases in order, each
 * technique over the capture and the previous round's blackboard, and starts again until what
 * has been deduced stops changing.
 *
 * <p><b>The fixed point.</b> A round that adds and retracts nothing is done. With a single
 * technique -one that reads only the capture- it measured TWO rounds on Emlyn. As soon as the
 * second technique came in, the one that CONSULTS the blackboard instead of recomputing, it
 * measured THREE. That is not a regression: it is the property the design predicted. In the
 * first round the blackboard is empty and phase 6 cannot refute anything; in the second the
 * geography exists and it refutes; in the third it repeats and stops. The loop did not change,
 * the graph did - which is exactly why the number of rounds is REPORTED instead of assumed.
 *
 * <p><b>What happens when something fails</b>, which is three different things the engine does
 * not conflate:
 * <ul>
 *   <li><b>the capture has no such data</b> ({@code Result.noData}): not an error. It is a
 *       fact about the capture, it gets reported and the run goes on. An old database without
 *       the {@code reads} column is exactly this;</li>
 *   <li><b>the technique ran and found nothing</b> ({@code Result.empty}): that is a result,
 *       and it gets reported like a finding. "On DD the charset finds nothing because the game
 *       decompresses itself entirely while loading" is information, not silence;</li>
 *   <li><b>the technique broke</b> (an exception): recorded with its cause, then continue or
 *       abort, according to what the phase declared. Never swallowed.</li>
 * </ul>
 *
 * <p><b>The cross-constraint is the engine's job, not the techniques'</b>: two findings of the
 * same type describing THE SAME MEMORY cannot both stand, and the one covering it whole wins.
 * That way no technique has to know about the others in order not to step on them. On JSW it
 * retracts three entity records that were aliases of the guardian buffer read with a shifted
 * base and leaves the two the oracle names.
 */
public final class Engine {
  private Engine() {
  }

  public static Store.Run run(Scenario scenario, Capture capture) {
    Setup setup = new Setup();
    scenario.declare(setup);
    List<Phase> phases = new ArrayList<>(setup.phases());
    phases.sort(Comparator.comparingInt(Phase::number));

    List<String> falls = new ArrayList<>(), noData = new ArrayList<>(), broken = new ArrayList<>();
    // the checks that talk about the DECLARATION run before the capture is opened: a
    // threshold with no reason is visible without reading a byte, and finding that out after
    // twenty minutes of run time is wasted time
    check(setup, Blackboard.EMPTY, phases, broken);

    Map<String, Technique.Result> latest = new LinkedHashMap<>();
    Map<Technique, Technique.Result> blind = new IdentityHashMap<>();
    Blackboard board = Blackboard.EMPTY;
    int round = 0;
    while (round < setup.maxRounds()) {
      round++;
      Blackboard previous = board;
      List<Fact> ofTheRound = new ArrayList<>();
      long roundStarted = System.currentTimeMillis(), slowestTook = -1;
      String slowest = "";
      int reused = 0;
      for (Phase p : phases)
        for (Technique t : p.techniques()) {
          String name = t.decl().name();
          long started = System.currentTimeMillis();
          reused += blind.containsKey(t) ? 1 : 0;
          try {
            Technique.Result r = blind.containsKey(t) ? blind.get(t) : runWatched(t, capture, previous, blind);
            latest.put(name, r);
            if (r.ran())
              ofTheRound.addAll(r.facts());
          } catch (RuntimeException e) {
            if (round == 1)
              falls.add(name + ": " + e);
            if (p.onFailure() == Phase.OnFailure.ABORT)
              return close(setup, round, falls, noData, broken, previous, latest);
          }
          long took = System.currentTimeMillis() - started;
          if (took > slowestTook) {
            slowestTook = took;
            slowest = name;
          }
        }
      board = constrain(Blackboard.of(ofTheRound));
      // one line per round, so a long run says where it is: Dynamite Dan's sheet takes about 15
      // minutes a round, and without this the only way to tell advancing from hung was a jstack
      System.err.printf("  [round %d] %d standing, %d retracted, %ds; slowest: %s %ds; %d reused%n",
          round, board.standing().size(), board.retracted().size(),
          (System.currentTimeMillis() - roundStarted) / 1000, slowest, slowestTook / 1000, reused);
      check(setup, board, phases, broken);
      setup.intermediates().intermediates(round, board);
      if (board.sameAs(previous))
        break;
    }
    return close(setup, round, falls, noData, broken, board, latest);
  }

  /**
   * A technique over the previous board, WATCHED: when it read nothing from it, its result is kept
   * in {@code blind} for the rounds to come. The board is the only input that changes between
   * rounds, so a technique that did not consult it cannot give anything else -- detected, not
   * declared, so it cannot go stale. Dynamite Dan's address equation never reads it and took 14
   * of every round's 15 minutes, seven rounds in a row, to say the same thing.
   */
  private static Technique.Result runWatched(Technique t, Capture capture, Blackboard previous,
      Map<Technique, Technique.Result> blind) {
    AtomicBoolean consulted = new AtomicBoolean();
    Technique.Result r = t.run(capture, previous.watchedBy(consulted));
    if (!consulted.get())
      blind.put(t, r);
    return r;
  }

  /**
   * The cross-constraint: a finding whose memory another one of the same type already covers
   * whole is retracted. It is not "the biggest one wins" in general - it is that describing the
   * same memory twice with a different base is the measured symptom of an alias, not of two
   * things.
   */
  private static Blackboard constrain(Blackboard b) {
    List<Fact> all = b.standing();
    Blackboard covered = b.retracting(f -> all.stream()
            .anyMatch(other -> other.type().equals(f.type()) && f.coveredBy(other)
                && !composes(f, other)),
        "another finding of the same type already explains that memory in full");
    // the ladder ACROSS emitters: two proven names over exactly the same memory cannot both
    // stand, and when one out-RANKS the other it is not a contradiction - it is a hedge
    // dying to the truth, which is what the ladder is for. Same-round on purpose: doing
    // this in a technique leaves the transient round's board holding both, and the broken
    // check fires on a collision that was already resolved. EQUAL ranks stay untouched and
    // visible - that one really is two claims, and the invariant exists to say so.
    List<Fact> still = covered.standing();
    return covered.retracting(f -> still.stream().anyMatch(other -> outRanks(other, f)),
        "a higher rung names that memory: the guess is kept as the record of the ladder");
  }

  /** does {@code high} name exactly {@code low}'s memory from a higher rung? */
  private static boolean outRanks(Fact high, Fact low) {
    if (high == low || !"name".equals(high.type()) || !"name".equals(low.type())
        || high.lo() != low.lo() || high.hi() != low.hi() || high.key().equals(low.key())
        || !high.proof().holds() || !low.proof().holds())
      return false;
    return high.proof().evidence().get("rank") instanceof Integer h
        && low.proof().evidence().get("rank") instanceof Integer l && h > l;
  }

  /**
   * A NAME of a part inside a NAME of its whole is COMPOSITION, not aliasing: a cell or
   * field name inside a structure or zone name describes a different granularity of the same
   * truth, and both stand — the ladder ranks WITHIN one granularity, never across. The alias
   * rule's measured origin (574 retractions, same-shape entity records over one memory) is
   * untouched: equal granularity still cannot describe the same memory twice.
   *
   * <p>Paid for twice before it was written: the enemy_$8100 structure name silently took
   * the eight field names down with it, and the EnemyFields rung could not land at all.
   */
  private static boolean composes(Fact part, Fact whole) {
    // an oop_class strictly inside another oop_class is CONTAINMENT, and containment is
    // composition (E0-E3 doctrine): Room contains its tile table, the surface contains its
    // buffers - the nested class is a different granularity of the same truth, exactly the
    // zone-inside-zone case below. Same for the standard classes: the first sheet with
    // both retracted Font_15616 because the ROM covers it - and the ROM CONTAINING its
    // font is the very fact, not an alias. Equal extents still collide: two classes
    // claiming the same origin really are two claims, and the invariant must see them.
    // ...and a ground_owner inside another is composition BY CONSTRUCTION, which is the whole
    // point of the type: the share-out lays the claims finest first, so the field's piece always
    // falls inside its class's and the cell's inside its zone's. Reading that as an alias cost
    // half the map -- measured 2026-09-20 on JSW, 252 owners emitted and 125 standing, and the
    // `owns` column published 13.449 of the 45.470 bytes shared out
    // ...and the same for a contract_zone, for the plainest reason of all: the contract IS a
    // nesting. Pixels lives inside the surface and a row inside its table, and reading that as an
    // alias deleted the machine's own map -- measured 2026-09-20, Pixels, Attributes and
    // PrinterBuffer vanished because Surface covers them, and so did AttributesSource39424
    if (("oop_class".equals(part.type()) || "oop_standard".equals(part.type())
        || "bulk_source".equals(part.type()) || "ground_owner".equals(part.type())
        || "contract_zone".equals(part.type()))
        && part.type().equals(whole.type()))
      return part.extent() < whole.extent();
    if (!"name".equals(part.type()))
      return false;
    Object p = part.proof().evidence().get("type");
    Object w = whole.proof().evidence().get("type");
    boolean partIsPoint = "cell".equals(p) || "field".equals(p);
    boolean wholeIsRange = "structure".equals(w) || "zone".equals(w);
    if (partIsPoint && wholeIsRange)
      return true;
    // a ZONE strictly inside another zone is composition too, and for the same reason:
    // the clock's digit cascade [34178..34179] lives inside the printed text
    // [34175..34180], and both are true at their own granularity. Measured before
    // widening: DigitCascade emitted its fact, the technique reported it, and the sheet
    // still held the old count because this returned false. STRICTLY smaller is the
    // guard - equal extents really are two claims about one memory, which is the alias
    // rule's measured origin and stays untouched.
    return "zone".equals(p) && wholeIsRange && part.extent() < whole.extent();
  }

  private static void check(Setup setup, Blackboard board, List<Phase> phases,
                            List<String> broken) {
    for (Invariant i : setup.invariants()) {
      String complaint = i.check(board, phases);
      if (complaint != null && !broken.contains(complaint))
        broken.add(complaint);
    }
  }

  private static Store.Run close(Setup setup, int rounds, List<String> falls,
                                 List<String> noData, List<String> broken, Blackboard board,
                                 Map<String, Technique.Result> latest) {
    Store out = setup.results();
    // "no data" is read off the LAST result and not off the first round: a technique that
    // consumes the blackboard -phase 3 takes its nodes from phase 2- has nothing to work with
    // on round one and every reason to run on round two. Reporting the first round's answer
    // said "no data" about a technique that had just printed its report two lines above.
    for (Map.Entry<String, Technique.Result> e : latest.entrySet()) {
      Technique.Result r = e.getValue();
      if (!r.ran()) {
        noData.add(e.getKey() + ": " + r.noData());
        continue;
      }
      out.report(r.report());
      out.result(e.getKey(), r.data());
    }
    Store.Run run = new Store.Run(rounds, List.copyOf(falls), List.copyOf(noData),
        List.copyOf(broken), board);
    out.closing(run);
    return run;
  }
}
