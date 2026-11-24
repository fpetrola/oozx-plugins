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
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Predicate;

/**
 * THE INTERMEDIATE STATE: what has been deduced so far, standing and retracted, which the
 * techniques of later phases consult. It is the only channel between techniques - none calls
 * another, none imports another.
 *
 * <p>It is immutable on purpose: every round of the fixed point produces a new blackboard. A
 * technique receives the previous round's and cannot write it, so the order within a phase
 * does not change the outcome - and that is what makes rounds comparable to each other and
 * makes the fixed point mean something.
 *
 * <p>What is retracted is kept with its reason. That a finding was deduced and later fell says
 * something about the mechanism, and it is what allows reporting "3 fell" instead of having
 * them disappear without a trace.
 *
 * <p>A board can be WATCHED: the same facts, telling whoever asked whenever anything is read from
 * it. That is how the engine knows a technique never consulted the board in a round, and so
 * would compute the same in the next.
 */
public final class Blackboard {
  private final List<Fact> standing;
  private final List<String> retracted;
  /** set when anything is read from this board; null on a board nobody watches */
  private final AtomicBoolean consulted;

  public static final Blackboard EMPTY = new Blackboard(List.of(), List.of());

  private Blackboard(List<Fact> standing, List<String> retracted) {
    this(List.copyOf(standing), List.copyOf(retracted), null);
  }

  private Blackboard(List<Fact> standing, List<String> retracted, AtomicBoolean consulted) {
    this.standing = standing;
    this.retracted = retracted;
    this.consulted = consulted;
  }

  /** the same board, setting {@code consulted} whenever anything is read from it. */
  Blackboard watchedBy(AtomicBoolean consulted) {
    return new Blackboard(standing, retracted, consulted);
  }

  private void read() {
    if (consulted != null)
      consulted.set(true);
  }

  public List<Fact> standing() {
    read();
    return standing;
  }

  public List<String> retracted() {
    read();
    return retracted;
  }

  /** what an earlier phase deduced: how one technique consults another without knowing it. */
  public List<Fact> ofType(String type) {
    read();
    return standing.stream().filter(f -> f.type().equals(type)).toList();
  }

  public List<Fact> ofPhase(int phase) {
    read();
    return standing.stream().filter(f -> f.phase() == phase).toList();
  }

  /** does anyone already explain this address with a fact of this type? */
  public boolean alreadyExplained(String type, int addr) {
    read();
    return standing.stream()
        .anyMatch(f -> f.type().equals(type) && addr >= f.lo() && addr <= f.hi());
  }

  public Blackboard plus(List<Fact> more) {
    read();
    List<Fact> all = new ArrayList<>(standing);
    all.addAll(more);
    return new Blackboard(all, retracted);
  }

  /**
   * Drops the facts matching the predicate, noting why. The engine's cross-constraint rule
   * comes in through here: on JSW it retracts three entity records that were aliases of the
   * guardian buffer read with a shifted base, and leaves the two the oracle names.
   */
  public Blackboard retracting(Predicate<Fact> falls, String why) {
    read();
    List<Fact> keep = new ArrayList<>();
    List<String> gone = new ArrayList<>(retracted);
    for (Fact f : standing)
      if (falls.test(f))
        gone.add(f.technique() + " " + f.key() + " [" + f.lo() + ".." + f.hi() + "]: " + why);
      else
        keep.add(f);
    return new Blackboard(keep, gone);
  }

  /** two blackboards are equal when the fixed point is reached: same facts, same retractions. */
  public boolean sameAs(Blackboard other) {
    read();
    other.read();
    return standing.equals(other.standing) && retracted.equals(other.retracted);
  }

  public static Blackboard of(List<Fact> facts) {
    return new Blackboard(facts, Collections.emptyList());
  }
}
