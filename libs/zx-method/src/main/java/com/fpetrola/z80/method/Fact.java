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

/**
 * ONE FINDING, with the memory it explains. The blackboard is the set of these, and the fixed
 * point is defined over them: a round that adds and retracts nothing is done.
 *
 * <p>The {@code [lo..hi]} pair is not decoration: it is what makes the cross-constraint rule
 * -"two findings describing THE SAME MEMORY cannot both stand"- possible without every
 * technique having to know about the others. On JSW that retracts three entity records that
 * were aliases of the guardian buffer read with a shifted base, and leaves the two the oracle
 * names.
 *
 * <p>The {@code proof} travels with the fact because a refuted finding is NOT deleted: it is
 * marked. "This was deduced and later fell" is information about the mechanism, and deleting
 * it loses that.
 */
public record Fact(int phase, String technique, String type, String key, Axis axis, int lo,
                   int hi, Proof proof) {

  /**
   * What the {@code [lo..hi]} pair measures, and it is not decoration either: <b>the
   * cross-constraint only makes sense over MEMORY</b>. Two findings describing the same
   * addresses cannot both stand -that is the alias rule- but two routines sharing a frame
   * range is the most normal thing in the world: the whole game runs at the same time.
   *
   * <p>This was found by measuring, not by thinking: the first non-memory technique (phase 1,
   * the temporal profile) came in and the engine retracted <b>574</b> of its facts and an
   * invariant complained about two routines with the same span. The rule was right; what was
   * missing was saying what it applies to.
   */
  public enum Axis {MEMORY, TIME}

  public int extent() {
    return hi - lo + 1;
  }

  /** does this finding describe memory another one already explains in full? */
  public boolean coveredBy(Fact other) {
    return other != this && axis == Axis.MEMORY && other.axis == Axis.MEMORY
        && other.lo <= lo && other.hi >= hi && !(other.lo == lo && other.hi == hi);
  }

  /** a finding about a memory range: the usual case. */
  public static Fact of(int phase, String technique, String type, String key, int lo, int hi,
                        Proof proof) {
    return new Fact(phase, technique, type, key, Axis.MEMORY, lo, hi, proof);
  }

  /** a finding whose range is a span of frames: nothing is constrained across it. */
  public static Fact inTime(int phase, String technique, String type, String key, int lo,
                            int hi, Proof proof) {
    return new Fact(phase, technique, type, key, Axis.TIME, lo, hi, proof);
  }
}
