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

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * ONE ROW OF THE SHEET, WITH ITS KEYS IN THE ORDER THEY WERE WRITTEN. It exists because
 * {@code Map.of(...)} does NOT keep that order, and the way it does not is worse than
 * unordered: {@code java.util.ImmutableCollections} seeds a per-JVM {@code SALT}, so the same
 * row comes out in a <b>different order on every run</b>.
 *
 * <p>Measured, not suspected. Running the engine twice over the same JSW capture, with the
 * same binary, and diffing every fact and every {@code data} map gave <b>5,070 differing
 * lines</b> — and every one of them was a permutation, never a value:
 *
 * <pre>
 *   {hops=3, values=2, cell=1, role=4}      run 1
 *   {role=4, hops=3, values=2, cell=1}      run 2
 *   {cell=1, values=2, hops=3, role=4}      run 3
 * </pre>
 *
 * <p>That breaks the one thing the method rests on: {@code Technique.Result} says the ORDER of
 * the keys "is the technique's choice and it is part of the product — it is the order of its
 * section in the sheet, and two sheets are diffed key by key". That lesson was already paid
 * for once and fixed for the TOP-LEVEL map (which is why {@code Result} builds a
 * {@link LinkedHashMap} instead of using {@code Map.copyOf}); the NESTED rows kept using
 * {@code Map.of} and stayed random. Seven call sites across five techniques, and with them
 * {@code analysis/<game>/deducido.json} was not reproducible from one run to the next.
 *
 * <p>So: no row of the sheet goes through {@code Map.of}. If a diff between two runs of the
 * same capture ever shows a permutation again, it came in through a {@code Map.of} that was
 * not routed here.
 */
public final class Row {
  private Row() {
  }

  /**
   * {@code Row.of("cell", 34255, "values", 86)} — the same ergonomics as {@code Map.of}, with
   * the order kept. Keys are strings; an odd number of arguments is a typo at the call site
   * and throws rather than dropping the last value.
   */
  public static Map<String, Object> of(Object... keyThenValue) {
    if (keyThenValue.length % 2 != 0)
      throw new IllegalArgumentException(
          "a row needs key/value pairs and got " + keyThenValue.length + " arguments");
    Map<String, Object> row = new LinkedHashMap<>();
    for (int i = 0; i < keyThenValue.length; i += 2)
      row.put(String.valueOf(keyThenValue[i]), keyThenValue[i + 1]);
    return row;
  }
}
