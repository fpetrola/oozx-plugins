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
import java.util.List;

/**
 * WHAT GETS CHECKED, and it is not what a technique claims but HOW it claims it. These are the
 * rules of the method placed where they can be violated: the engine runs them over each
 * round's blackboard and a violation is a failure of the run, not a warning.
 *
 * <p>The difference from a test is the one that matters: a test freezes a mechanism with known
 * data; an invariant watches the shape of ANY claim, about any game, including the ones nobody
 * has analysed yet.
 */
@FunctionalInterface
public interface Invariant {
  /** null when fine; the complaint, with name and key, when not. */
  String check(Blackboard board, List<Phase> phases);

  /**
   * Every claim brings its proof, and every proof its reason. This is what stops a finding
   * from entering the sheet as a range with no explanation - the format nobody can audit
   * later.
   */
  Invariant EVERY_FACT_HAS_A_REASON = (board, phases) -> {
    for (Fact f : board.standing())
      if (f.proof() == null || f.proof().reason().isBlank())
        return f.technique() + " left " + f.key() + " with no reason";
    return null;
  };

  /**
   * No threshold without its reason. {@link Knob} already prevents it at construction time;
   * this looks again over the assembled scenario, which is where the whole set is visible -
   * and it is also where someone who added a threshold with a three-word reason finds out.
   */
  Invariant EVERY_KNOB_HAS_A_REASON = (board, phases) -> {
    for (Phase p : phases)
      for (Technique t : p.techniques())
        for (Knob k : t.decl().knobs())
          if (k.reason().length() < 20)
            return t.decl().name() + ": the threshold " + k.id() + " has a "
                + k.reason().length() + " character reason, which explains nothing";
    return null;
  };

  /**
   * An ambiguous one does not resolve itself. If two standing facts of the same type overlap
   * and both are PROVEN, someone resolved by threshold what should have stayed ambiguous: two
   * claims about the same memory cannot both be true.
   */
  Invariant NO_PROVEN_CONTRADICTIONS = (board, phases) -> {
    // over MEMORY only: two routines sharing a frame span is the most normal thing in the
    // world -the whole game runs at the same time- and treating that as a contradiction made
    // this invariant fire on the very first temporal technique
    List<Fact> ok = new ArrayList<>(board.standing().stream()
        .filter(f -> f.proof().holds() && f.axis() == Fact.Axis.MEMORY).toList());
    for (int i = 0; i < ok.size(); i++)
      for (int j = i + 1; j < ok.size(); j++) {
        Fact a = ok.get(i), b = ok.get(j);
        if (a.type().equals(b.type()) && a.lo() == b.lo() && a.hi() == b.hi()
            && !a.key().equals(b.key()))
          return "two proven " + a.type() + " over [" + a.lo() + ".." + a.hi() + "]: "
              + a.key() + " and " + b.key() + " - one of them should be ambiguous";
      }
    return null;
  };
}
