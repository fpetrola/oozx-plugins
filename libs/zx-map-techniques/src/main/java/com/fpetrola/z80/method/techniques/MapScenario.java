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

import com.fpetrola.z80.method.Scenario;
import com.fpetrola.z80.method.Setup;
import com.fpetrola.z80.method.Store;

import java.util.Set;

/**
 * What a map of the game asks of the trace: the cell that says which room is built, the cells
 * that dispatch to three or more places, and the bytes compared with the keyboard. The same
 * techniques, in the same phases, as in the chain's scenario, and nothing else.
 */
public final class MapScenario implements Scenario {
  /** the tables of the trace these techniques read: a trace that keeps only these is enough. */
  public static final Set<String> TABLES = Set.of("sites", "site_stats", "bulk_stats", "edges", "cfg", "flags",
      "compares");

  private final Store results;

  public MapScenario(Store results) {
    this.results = results;
  }

  @Override
  public String name() {
    return "mapa";
  }

  @Override
  public void declare(Setup setup) {
    setup.phase(4, "selectores y reconstrucciones").with(new Rebuilds()).and()
        .phase(5, "modos del programa").with(new DispatchCascade()).and()
        .phase(7, "nombres").with(new KeyData()).and()
        .fixedPoint(2, "none of the three reads the blackboard: one round says it all, the second confirms it")
        .results(results)
        .intermediates(results);
  }
}
