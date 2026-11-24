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
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;

/**
 * THE QUESTIONS A TECHNIQUE ASKS OF A LIST OF SITES, with a name each. Thirty-six of the
 * forty-three techniques walk {@link Trace#reads} or {@link Trace#writes} with the filter
 * written inline, and the same handful of predicates comes back written two different ways:
 *
 * <ul>
 *   <li>"one address, not a range" appears <b>15</b> times as {@code site.single()} and
 *       <b>7</b> more spelled out as {@code s.addrMin() == s.addrMax()};</li>
 *   <li>"overlaps this range" appears <b>8</b> times hand-rolled as
 *       {@code w.addrMax() >= lo && w.addrMin() <= hi} and <b>6</b> times through
 *       {@link Ranges#intersect} - which exists for exactly that and which, measured, 3
 *       techniques use while 13 write their own.</li>
 * </ul>
 *
 * <p><b>This is a READABILITY tool and not a performance one, and the difference was
 * measured.</b> {@code doc/epicas/cadena/EXPRESION-TECNICAS.md} originally justified an INDEX here, on the
 * grounds that eight techniques nest one site scan inside another and pay O(sites²). The
 * traces say otherwise: the largest of the five (Emlyn) has <b>1,217</b> read sites and
 * <b>667</b> write sites, so the worst nest is about 1.4M iterations, and the whole run of
 * all 43 techniques over it takes <b>3 seconds wall including JVM and Maven startup</b>.
 * There is no cost to fix. So this filters the list that is already there, in one pass each,
 * with no precomputation and no lifecycle - an index would have bought a build step and an
 * ordering hazard in exchange for nothing.
 *
 * <p><b>Order is preserved, and that is the one thing that could break silently.</b>
 * {@link Trace#reads} documents that it hands sites back in the STORE's order and that
 * whoever needs PROGRAM order sorts by pc. Every filter here keeps the source order, so a
 * technique whose answer depends on which site came first - {@code DispatchCascade} reports
 * the routine of the FIRST site that saw a cell, and says so in a comment - keeps the answer
 * it had. Program order is {@link #inProgramOrder()}, always explicit, never a side effect.
 *
 * <p>Not to be confused with {@link Trace#sites()}, which is the set of pcs in program order.
 * This is about the read and write SITES with their address and value ranges.
 */
public final class Sites implements Iterable<Trace.Site> {
  private final Trace trace;
  private final List<Trace.Site> sites;

  private Sites(Trace trace, List<Trace.Site> sites) {
    this.trace = trace;
    this.sites = sites;
  }

  /** every site that READ memory, in the store's order. */
  public static Sites reads(Trace trace) {
    return new Sites(trace, trace.reads());
  }

  /** every site that WROTE memory, in the store's order. */
  public static Sites writes(Trace trace) {
    return new Sites(trace, trace.writes());
  }

  /** a list a technique already has in hand, so the rest of the vocabulary applies to it. */
  public static Sites of(Trace trace, List<Trace.Site> sites) {
    return new Sites(trace, sites);
  }

  /**
   * ONE ADDRESS, not a range: a variable as opposed to a table or a record field being walked.
   * The distinction is the one {@link Trace.Site} was built around - the guardian type of JSW
   * is read from {@code 33024 + k*8}, a different address per entity, so that read is a sweep
   * and not a cell.
   */
  public Sites single() {
    return where(Trace.Site::single);
  }

  /** the sites that are a SWEEP: more than one address. The complement of {@link #single}. */
  public Sites spanning() {
    return where(s -> !s.single());
  }

  /** single-address sites sitting exactly on this cell: "who reads this variable". */
  public Sites at(int cell) {
    return where(s -> s.single() && s.addrMin() == cell);
  }

  /**
   * Sites whose range CONTAINS this address. Not the same question as {@link #at}: a record
   * walker covers a cell without being about that cell, and a technique asking "who could
   * have written this byte" wants this one while one asking "who owns this variable" wants
   * the other.
   */
  public Sites covering(int addr) {
    return where(s -> s.addrMin() <= addr && addr <= s.addrMax());
  }

  /** sites whose range OVERLAPS {@code [lo..hi]} at all - {@link Ranges#intersect}, named. */
  public Sites touching(int lo, int hi) {
    return where(s -> Ranges.intersect(s.addrMin(), s.addrMax(), lo, hi));
  }

  /** sites whose range sits ENTIRELY inside {@code [lo..hi]}: the block owns them. */
  public Sites within(int lo, int hi) {
    return where(s -> s.addrMin() >= lo && s.addrMax() <= hi);
  }

  /** sites that touch at most this many bytes, the usual sweep cut-off. */
  public Sites spanAtMost(int bytes) {
    return where(s -> s.span() <= bytes);
  }

  /** the routine the trace attributes the site to, via {@link Trace#entryOf}. */
  public Sites inRoutine(int entry) {
    return where(s -> trace.entryOf(s.pc()) == entry);
  }

  /** anything this vocabulary does not name yet: the escape hatch, on purpose. */
  public Sites where(Predicate<Trace.Site> keep) {
    List<Trace.Site> out = new ArrayList<>();
    for (Trace.Site s : sites)
      if (keep.test(s))
        out.add(s);
    return new Sites(trace, out);
  }

  /**
   * Sorted by pc. It is a separate step and never a default because the source order is the
   * STORE's, and a technique that reports "the first site that saw it" means a different first
   * under each - which is why {@link Trace#reads} says so in its own contract.
   */
  public Sites inProgramOrder() {
    List<Trace.Site> out = new ArrayList<>(sites);
    out.sort(Comparator.comparingInt(Trace.Site::pc));
    return new Sites(trace, out);
  }

  public List<Trace.Site> list() {
    return List.copyOf(sites);
  }

  public Iterator<Trace.Site> iterator() {
    return sites.iterator();
  }

  public boolean isEmpty() {
    return sites.isEmpty();
  }

  public int size() {
    return sites.size();
  }

  /** the first one in the order the walk is in, or null: the usual "is there one" question. */
  public Trace.Site first() {
    return sites.isEmpty() ? null : sites.get(0);
  }
}
