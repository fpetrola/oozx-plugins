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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * THE API A SCENARIO IS ASSEMBLED WITH. It is the only thing the module above
 * ({@code zx-scenario}) sees: declare phases, put techniques in them, say how many rounds to
 * iterate, what gets checked and where the deductions end up.
 *
 * <p>Everything declared here is DATA, not execution: {@link Engine} reads it afterwards. That
 * is why a scenario can be printed, compared between runs and reviewed without running
 * anything - and why a badly assembled scenario (a phase with no techniques, a threshold with
 * no reason) is caught before the capture is even opened.
 */
public final class Setup {
  private final List<Phase> phases = new ArrayList<>();
  private final List<Invariant> invariants = new ArrayList<>();
  private final Map<String, Store> stores = new LinkedHashMap<>();
  private int maxRounds = 8;
  private String whyThatMax = "any more rounds and something is not converging: better to stop"
      + " and say so than to spin";
  private String game = "";

  /** the game being analysed: it is what resolves each threshold's per-game value. */
  public Setup game(String name) {
    this.game = name;
    return this;
  }

  public String game() {
    return game;
  }

  public Builder phase(int number, String name) {
    return new Builder(number, name);
  }

  /**
   * How many rounds of the fixed point at most. Today the dependency graph between phases is a
   * DAG and it converges in two or three; the cap is there for the day a phase consumes what
   * another one deduced and the loop stops being trivial.
   */
  public Setup fixedPoint(int rounds, String why) {
    this.maxRounds = rounds;
    this.whyThatMax = why;
    return this;
  }

  public Setup checks(Invariant... which) {
    invariants.addAll(List.of(which));
    return this;
  }

  /** where each round's intermediate state goes: the blackboard, so it can be audited. */
  public Setup intermediates(Store where) {
    stores.put("intermediates", where);
    return this;
  }

  /** where the final numbers and text go. */
  public Setup results(Store where) {
    stores.put("results", where);
    return this;
  }

  public List<Phase> phases() {
    return List.copyOf(phases);
  }

  public List<Invariant> invariants() {
    return List.copyOf(invariants);
  }

  public int maxRounds() {
    return maxRounds;
  }

  public String whyThatMax() {
    return whyThatMax;
  }

  public Store intermediates() {
    return stores.getOrDefault("intermediates", Store.CONSOLE);
  }

  public Store results() {
    return stores.getOrDefault("results", Store.CONSOLE);
  }

  /** builds one phase; it closes itself when the next phase is declared or the run starts. */
  public final class Builder {
    private final int number;
    private final String name;
    private final List<Technique> techniques = new ArrayList<>();
    private Phase.OnFailure onFailure = Phase.OnFailure.REPORT_AND_CONTINUE;

    private Builder(int number, String name) {
      this.number = number;
      this.name = name;
      phases.add(new Phase(number, name, List.of(), onFailure));
    }

    public Builder with(Technique t) {
      if (t.decl().phase() != number)
        throw new IllegalArgumentException(t.decl().name() + " declares itself as phase "
            + t.decl().phase() + " and was placed in phase " + number);
      techniques.add(t);
      return refresh();
    }

    public Builder onFailure(Phase.OnFailure policy) {
      this.onFailure = policy;
      return refresh();
    }

    private Builder refresh() {
      phases.set(phases.size() - 1, new Phase(number, name, techniques, onFailure));
      return this;
    }

    /** back to the scenario, to declare the next phase. */
    public Setup and() {
      return Setup.this;
    }
  }
}
