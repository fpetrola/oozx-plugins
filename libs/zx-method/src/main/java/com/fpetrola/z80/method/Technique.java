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

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A TECHNIQUE: it declares what it claims and knows how to run. Nothing else.
 *
 * <p>What it no longer has to write, and what the 24 detector classes still write today: its
 * {@code main()}, its argument parsing, the {@code report()} with its {@code printf}s, the
 * {@code data()} for the JSON, the idempotent {@code persist()} with its {@code ALTER TABLE},
 * and opening the database. The engine supplies all of that, the same way for every technique.
 *
 * <p>What it DOES have to return are the three things the method asks of any claim: the facts
 * with their proof (for the blackboard and the fixed point), the numbers (for the sheet and to
 * diff between runs) and the text (for whoever is watching the console). The text is the
 * technique's job and not the engine's on purpose: each technique knows how its own output
 * reads, and the exact format of a report is a free regression point.
 */
public interface Technique {
  Decl decl();

  /**
   * Runs over the capture. It may read the blackboard -what other techniques already deduced-
   * but not write it: accepting or retracting a fact is the engine's job, and doing it
   * otherwise is how two phases start knowing about each other.
   *
   * <p>If the capture has nothing to work with -a missing table, an old column- return
   * {@link Result#noData}: that is not an error, it is a fact about the capture, and the
   * engine reports it without killing the run.
   */
  Result run(Capture capture, Blackboard board);

  /** what a technique returns: facts with proof, numbers, and the text to read. */
  record Result(List<Fact> facts, Map<String, Object> data, String report, String noData) {
    public Result {
      facts = facts == null ? List.of() : List.copyOf(facts);
      // LinkedHashMap and not Map.copyOf: the ORDER of the keys is the technique's choice and
      // it is part of the product -it is the order of its section in the sheet, and two sheets
      // are diffed key by key-. Map.copyOf is unordered and was scrambling it silently.
      data = data == null ? Map.of()
          : Collections.unmodifiableMap(new LinkedHashMap<>(data));
    }

    public static Result of(List<Fact> facts, Map<String, Object> data, String report) {
      return new Result(facts, data, report, null);
    }

    /** the capture does not carry what this technique needs: report it and move on. */
    public static Result noData(String what) {
      return new Result(List.of(), Map.of(), "", what);
    }

    public boolean ran() {
      return noData == null;
    }

    /** it ran and found nothing. That is a result, not a failure: it gets reported too. */
    public boolean empty() {
      return ran() && facts.isEmpty();
    }
  }
}
