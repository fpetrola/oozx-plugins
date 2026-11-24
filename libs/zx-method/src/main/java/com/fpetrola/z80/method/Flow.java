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

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.IntPredicate;

/**
 * THE DATAFLOW WALK, in the vocabulary of the method: a bounded BFS over the provenance edges
 * of a {@link Trace}, optionally restricted by ROLE on the first hop. Backward answers "where
 * did this come from", forward "what does this feed".
 *
 * <pre>
 *   Flow.back(trace).from(fontPc).firstHop("ADDR").depth(5).sites()
 * </pre>
 *
 * <p><b>Why the first hop and not every hop.</b> The roles are precise where the edge was
 * recorded and get mixed deeper down, because the aggregation loses the per-instance pairing:
 * asking for ADDR five levels away would filter on a role that no longer means what it says.
 *
 * <p>This is the same walk the trace pipeline's {@code query.Flow} does, written against the
 * port instead of the database. It exists because the alternative was measured: four techniques
 * already walk edges with their own {@code ArrayDeque}, and every one of them re-decides what
 * happens with the INIT root, with the dedup and with the depth of the first hop - three
 * decisions that have to be the same for two walks to be comparable.
 *
 * <p><b>Why it grew, and the measurement that forced it.</b> It did not win that argument: a
 * later count found ONE technique using this walker and SEVEN with their own
 * {@code ArrayDeque}, two of them carrying a byte-identical eighteen-line copy of the same
 * walk. The cause was not the idea, it was that this class was CLOSED: the walk those seven
 * needed asks for four things it could not say - collect the sites matching a predicate
 * (there was "all" or a boolean), a per-hop guard ("without leaving the routine"), a role on
 * EVERY hop rather than only the first, and the control flow graph instead of the provenance
 * edges. With one of the four missing it was already cheaper to write the loop by hand.
 * See {@code doc/epicas/cadena/EXPRESION-TECNICAS.md} §2.
 */
public final class Flow {
  private final Trace trace;
  private final boolean backward;
  /** walk {@link Trace#cfgOut} - where control can GO - instead of the provenance edges. */
  private final boolean controlFlow;
  private final List<Integer> roots = new ArrayList<>();
  private String firstHopRole;
  private String everyHopRole;
  private boolean withinRoutine;
  private int depth = 4;

  private Flow(Trace trace, boolean backward, boolean controlFlow) {
    this.trace = trace;
    this.backward = backward;
    this.controlFlow = controlFlow;
  }

  /** where what arrives at these sites came FROM. */
  public static Flow back(Trace trace) {
    return new Flow(trace, true, false);
  }

  /** where what these sites computed WENT. */
  public static Flow forward(Trace trace) {
    return new Flow(trace, false, false);
  }

  /**
   * Where control can GO from here: the same bounded walk over {@link Trace#cfgOut} instead of
   * the provenance edges. It is a different question from {@link #forward} and conflating them
   * is what the roles exist to prevent - the value a branch computed and the code a branch
   * reaches are not the same graph.
   */
  public static Flow cfg(Trace trace) {
    return new Flow(trace, false, true);
  }

  public Flow from(int pc) {
    roots.add(pc);
    return this;
  }

  /** only follow first-hop edges whose role contains this tag (ADDR / VAL / COND). */
  public Flow firstHop(String role) {
    this.firstHopRole = role;
    return this;
  }

  /**
   * Only follow edges whose role contains this tag, on EVERY hop - not just the first.
   *
   * <p>Read the note above before reaching for it: the roles are precise where the edge was
   * recorded and get mixed deeper down, so a deep {@code via("ADDR")} filters on a role that no
   * longer means what it says. It is right where the walk is SHORT and the chain is one kind of
   * thing all the way: the dispatch cascade follows {@code read --VAL--> compare} at depth 2,
   * because on a Z80 the datum reaches the flags through the accumulator and nothing else.
   * Past a couple of hops, prefer {@link #firstHop}.
   */
  public Flow via(String role) {
    this.everyHopRole = role;
    return this;
  }

  /**
   * Never leave the routine the walk started in. A dataflow chain that crosses into another
   * routine is a different question - the value was passed, not computed here - and a walk that
   * follows it answers about the callee.
   *
   * <p>Single root only, and it throws rather than picking one: with two roots in two routines
   * "the routine" has no answer, and guessing it silently is how a walk starts reporting about
   * code it never meant to look at.
   */
  public Flow withinRoutine() {
    this.withinRoutine = true;
    return this;
  }

  public Flow depth(int d) {
    this.depth = d;
    return this;
  }

  /** every site reached (roots excluded), in BFS order. {@code src == 0} is the INIT root and
   * is not a site: it is where the walk ends. */
  public List<Integer> sites() {
    List<Integer> out = new ArrayList<>();
    Set<Integer> seen = new HashSet<>(roots);
    ArrayDeque<int[]> queue = new ArrayDeque<>();
    for (int root : roots)
      for (Trace.Edge e : edgesOf(root)) {
        int next = backward ? e.src() : e.dst();
        if (next == 0 || seen.contains(next))
          continue;
        if (firstHopRole != null && !e.roleIs(firstHopRole))
          continue;
        seen.add(next);
        queue.add(new int[]{next, 1});
      }
    while (!queue.isEmpty()) {
      int[] cur = queue.poll();
      out.add(cur[0]);
      if (cur[1] >= depth)
        continue;
      for (Trace.Edge e : edgesOf(cur[0])) {
        int next = backward ? e.src() : e.dst();
        if (next != 0 && seen.add(next))
          queue.add(new int[]{next, cur[1] + 1});
      }
    }
    return out;
  }

  /**
   * The sites the walk reaches that satisfy {@code keep}, in BFS order, <b>roots included</b>.
   *
   * <p>Roots are included and {@link #sites} excludes them, and the difference is measured, not
   * cosmetic: there are compares that read memory in one go - {@code BIT 7,(IX+0)} - and there
   * the read IS the compare. A walk that dropped its root reported zero cascades on exactly
   * those. {@link #sites} keeps its own contract because its callers ask "what else does this
   * reach", which is the other question.
   *
   * <p>The predicate is tested on the site, not on the edge that arrived - that is
   * {@link #reachesVia}, and the two answer differently for a site reached by two edges of
   * different roles.
   */
  public List<Integer> collect(IntPredicate keep) {
    if (withinRoutine && roots.size() != 1)
      throw new IllegalStateException(
          "withinRoutine() needs exactly one root: with " + roots.size()
              + " there is no single routine to stay inside of");
    String routine = withinRoutine ? trace.routineOf(roots.get(0)) : null;
    List<Integer> out = new ArrayList<>();
    Set<Integer> seen = new HashSet<>(roots);
    ArrayDeque<int[]> queue = new ArrayDeque<>();
    for (int root : roots)
      queue.add(new int[]{root, 0});
    while (!queue.isEmpty()) {
      int[] cur = queue.poll();
      if (keep.test(cur[0]))
        out.add(cur[0]);
      if (cur[1] >= depth)
        continue;
      for (Trace.Edge e : edgesOf(cur[0])) {
        int next = backward ? e.src() : e.dst();
        if (next == 0)
          continue;
        if (everyHopRole != null && !e.roleIs(everyHopRole))
          continue;
        if (cur[1] == 0 && firstHopRole != null && !e.roleIs(firstHopRole))
          continue;
        // the dedup happens BEFORE the routine guard on purpose: a site outside the routine is
        // marked seen and never enqueued, which is what the hand-written copies did. Routine
        // membership is a property of the site and not of the path, so a site refused once
        // would be refused every time - marking it costs nothing and saves the re-lookup.
        if (!seen.add(next))
          continue;
        if (routine != null && !routine.equals(trace.routineOf(next)))
          continue;
        queue.add(new int[]{next, cur[1] + 1});
      }
    }
    return out;
  }

  /**
   * Does the walk reach a site matching {@code p} through an edge whose role contains
   * {@code role}? It distinguishes "the byte lands here as data (VAL)" from "the byte became
   * this site's address (ADDR)" - which is the whole difference between a glyph font and an
   * address table that both feed the same screen write.
   *
   * <p>Note it is NOT {@code sites().stream().anyMatch(p)}: what is being asked is about the
   * EDGE that arrives, so a site reached by two edges of different roles answers yes for one
   * and no for the other.
   */
  public boolean reachesVia(String role, IntPredicate p) {
    Set<Integer> seen = new HashSet<>(roots);
    ArrayDeque<int[]> queue = new ArrayDeque<>();
    for (int root : roots)
      queue.add(new int[]{root, 0});
    while (!queue.isEmpty()) {
      int[] cur = queue.poll();
      if (cur[1] >= depth)
        continue;
      for (Trace.Edge e : edgesOf(cur[0])) {
        int next = backward ? e.src() : e.dst();
        if (next == 0)
          continue;
        boolean firstHopBlocked = cur[1] == 0 && firstHopRole != null && !e.roleIs(firstHopRole);
        if (firstHopBlocked)
          continue;
        if (e.roleIs(role) && p.test(next))
          return true;
        if (seen.add(next))
          queue.add(new int[]{next, cur[1] + 1});
      }
    }
    return false;
  }

  private List<Trace.Edge> edgesOf(int pc) {
    if (controlFlow)
      return trace.cfgOut(pc);
    return backward ? trace.edgesIn(pc) : trace.edgesOut(pc);
  }
}
