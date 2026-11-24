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
import java.util.Map;

/**
 * THREE-VALUED, NEVER GUESSED - rule 4 of {@code doc/guias/GUIA-IMPLEMENTACION-FASES.md} turned into
 * a type. A predicate of the method does not return {@code boolean}: it returns proven,
 * refuted or ambiguous, with the reason written down and the numbers that back it.
 *
 * <p>Being a type rather than a convention is what blocks the shortcut. With {@code boolean}
 * ambiguity resolves itself -someone picks a side and the reason is lost-; here "there is
 * nothing to hold it up and nothing to knock it down" is a value you have to return on
 * purpose, and the reason is mandatory because without it the row says nothing to whoever
 * reads it six months later.
 *
 * <p>Evidence is kept apart from the reason, and in numbers: the reason is to be read, the
 * evidence is to be diffed between runs. Measured on Emlyn: the 43 refuted blocks add up to
 * ZERO writes and sit 1..4 bytes from each other - without that number the 43 reasons were
 * the same sentence, and there was no way to tell "a reasonable candidate that turned out to
 * be a table" from "43 loose bytes of a single read-only table".
 */
public record Proof(Verdict verdict, String reason, Map<String, Object> evidence) {
  public enum Verdict {PROVEN, AMBIGUOUS, REFUTED}

  public Proof {
    if (reason == null || reason.isBlank())
      throw new IllegalArgumentException("a proof without a reason is not a proof");
    // LinkedHashMap and not Map.copyOf, for the SAME measured reason Technique.Result already
    // records about its own map: Map.copyOf is unordered, and worse than unordered - it is
    // randomised per JVM run by ImmutableCollections.SALT. So {@link #with} built the evidence
    // in the order the technique wrote it and this line threw that order away, differently on
    // every run. Measured by running the engine twice over the same JSW capture: the same
    // proof came out "silhouette, windows, routine, times" and "routine, times, silhouette,
    // windows". The lesson was paid for once in Result and not applied here.
    evidence = evidence == null ? Map.of()
        : Collections.unmodifiableMap(new LinkedHashMap<>(evidence));
  }

  public static Proof proven(String reason) {
    return new Proof(Verdict.PROVEN, reason, Map.of());
  }

  public static Proof ambiguous(String reason) {
    return new Proof(Verdict.AMBIGUOUS, reason, Map.of());
  }

  public static Proof refuted(String reason) {
    return new Proof(Verdict.REFUTED, reason, Map.of());
  }

  /** the same verdict with one more number attached: {@code .with("writes", 0)}. */
  public Proof with(String key, Object value) {
    Map<String, Object> more = new LinkedHashMap<>(evidence);
    more.put(key, value);
    return new Proof(verdict, reason, more);
  }

  public boolean holds() {
    return verdict == Verdict.PROVEN;
  }
}
