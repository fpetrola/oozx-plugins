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
import java.util.Map;

/**
 * THE OUTPUT PORT: where what was deduced ends up. The scenario picks the store; the high
 * layer does not know whether on the other side there is a table, a file, or nothing.
 *
 * <p>The distinction between the first two methods is one the project already pays for when it
 * is missing: <b>intermediates are stored so they can be queried, the result so it can be
 * read</b>. The blackboard of round 2 is what explains why a row fell; without storing it, the
 * "3 fell" in the report cannot be audited afterwards.
 *
 * <p>And they go into the SAME database as the rest of the facts, not into a separate file nor
 * passed along the command line: that way whoever consumes them reads them like everything
 * else, and the two pipelines do not need to know about each other - one publishes a fact, the
 * other reads it.
 */
public interface Store {
  /** the intermediate state of one round: what stands and what was retracted, with reasons. */
  void intermediates(int round, Blackboard board);

  /** a technique's numbers, under its name: this is the game sheet's section. */
  void result(String technique, Map<String, Object> data);

  /** the text for whoever is watching: emitted exactly as the technique returned it. */
  void report(String text);

  /** the closing of the run: rounds, falls and checks, for whoever audits it. */
  default void closing(Run run) {
  }

  /** how it all ended, which is what the {@code main} turns into an exit code. */
  record Run(int rounds, List<String> falls, List<String> noData, List<String> brokenChecks,
             Blackboard board) {
    public boolean clean() {
      return falls.isEmpty() && brokenChecks.isEmpty();
    }
  }

  /**
   * SEVERAL STORES AS ONE. The same run can have more than one product -- a sheet to read, a
   * control file to disassemble with -- and they are not alternatives: each one is a different
   * projection of the same blackboard, and choosing between them at the command line would
   * make the two disagree about which run they describe.
   */
  static Store of(Store... stores) {
    List<Store> all = List.of(stores);
    return new Store() {
      public void intermediates(int round, Blackboard board) {
        all.forEach(s -> s.intermediates(round, board));
      }

      public void result(String technique, Map<String, Object> data) {
        all.forEach(s -> s.result(technique, data));
      }

      public void report(String text) {
        all.forEach(s -> s.report(text));
      }

      public void closing(Run run) {
        all.forEach(s -> s.closing(run));
      }
    };
  }

  /**
   * The neutral store: writes the report to the console and persists nothing. It is what makes
   * it possible to run a technique with no output database -to look at it, to compare it
   * against the old version- and it is the default for a scenario that declares no store.
   */
  Store CONSOLE = new Store() {
    public void intermediates(int round, Blackboard board) {
    }

    public void result(String technique, Map<String, Object> data) {
    }

    public void report(String text) {
      if (!text.isEmpty())
        System.out.print(text);
    }
  };
}
