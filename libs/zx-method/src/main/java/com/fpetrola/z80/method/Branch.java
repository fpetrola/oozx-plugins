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

import java.util.Comparator;

/**
 * A BRANCH SITE AND WHERE IT GOES WHEN THE CONDITION HOLDS. Of the two exits the cfg records,
 * one is the FALL-THROUGH - "the condition did not hold", the code that simply comes next - and
 * the other is the handler. Without separating them, a value's destination is sometimes the next
 * {@code CP} of the same cascade, which reads as a dispatch entry and is not one.
 *
 * <p>It exists because the separation was written twice, identically, in
 * {@code DispatchCascade} and {@code MixingBranches}, and the REASON for it lived in a javadoc
 * on one of the two copies. A rule of the method with its argument in only one of its two homes
 * is a rule that will be changed in one of them.
 *
 * <p><b>There is a SECOND rule for the same question in this codebase, and it is not a
 * duplicate.</b> {@code TileContact} identifies the fall-through by PROGRAM PROXIMITY - the
 * exit that lands within six bytes after the branch - and its comment says why in as many
 * words: <i>"the fall-through is discarded by PROGRAM ORDER, never by frequency"</i>. This
 * class implements the other one: the fall-through is the next site in the trace's program
 * order, whatever the distance, and the count only breaks ties among the exits that remain.
 *
 * <p>The two disagree exactly where it matters - when the bytes immediately after the branch
 * were never executed, {@code sites().higher} skips forward to whatever ran next and this rule
 * calls it the fall-through, while the proximity rule refuses to claim. Neither has been
 * measured against the other. Until one is, they stay apart: folding a technique onto the other
 * rule would change what it reports with no measurement licensing the change, which is the
 * anti-pattern this layer was built to stop.
 */
public final class Branch {
  private final Trace trace;
  private final int pc;

  private Branch(Trace trace, int pc) {
    this.trace = trace;
    this.pc = pc;
  }

  public static Branch of(Trace trace, int pc) {
    return new Branch(trace, pc);
  }

  /**
   * Where it jumps when the condition holds, or null when the cfg records no such exit. The
   * fall-through - the site next in program order - is dropped first; of what is left, the
   * most travelled edge wins.
   */
  public Integer taken() {
    Integer fallThrough = trace.sites().higher(pc);
    return trace.cfgOut(pc).stream()
        .filter(e -> !Integer.valueOf(e.dst()).equals(fallThrough))
        .max(Comparator.comparingLong(Trace.Edge::count))
        .map(Trace.Edge::dst)
        .orElse(null);
  }
}
