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

import java.util.List;

/**
 * A PHASE: one certainty step of {@code doc/arquitectura/cadena/FASES-CERTEZA.md} with the techniques that live in
 * it and what to do when one of them falls over.
 *
 * <p>Techniques of the same phase are independent of each other -they read the previous
 * round's blackboard, not their siblings'- so the order they are declared in does not change
 * the outcome. Between phases there IS an order: phase 4 looks at what phase 2 deduced.
 */
public record Phase(int number, String name, List<Technique> techniques, OnFailure onFailure) {

  /**
   * What the engine does when a technique throws. It does not cover "found nothing" -that is a
   * result- nor "the capture has no such data" -that is {@code noData}-: it covers the case
   * where the technique's own code broke.
   */
  public enum OnFailure {
    /**
     * The fall is recorded with its cause and the run continues with the rest. This is the
     * default, and the reason is the project's own: an honest report of a blockage is worth
     * more than a silent workaround, but losing the other eleven techniques because one of
     * them has a bad index helps nobody. The run ends flagged as having falls.
     */
    REPORT_AND_CONTINUE,
    /**
     * Aborts the whole run. For the phases everything else depends on: if the memory geography
     * breaks, whatever phases 4 and 6 deduce on top of it is worthless, and publishing it is
     * worse than not publishing at all.
     */
    ABORT
  }

  public Phase {
    techniques = List.copyOf(techniques);
  }
}
