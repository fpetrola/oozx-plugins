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
 * A THRESHOLD WITH ITS REASON. There are 64 {@code private static final} constants scattered
 * across the detectors, and the reason for each one lives -when it lives at all- in a javadoc
 * that can be deleted without anything breaking. Here the reason is a field: a threshold
 * without a justification does not compile, and the engine checks it again before running.
 *
 * <p>The per-game value is not an exception but the normal shape of the method: the event core
 * is 0.8 on JSW and 0.45 on dirty-region engines because the event bundles erase and draw and
 * the entity taints about half the bytes. Value and reason travelling together is what stops
 * someone from "trying 0.6 to see if it improves" - anti-pattern number two.
 *
 * <p>{@code frozenIn} names the test that holds it. Nothing verifies it automatically yet; it
 * is there so whoever changes the number knows what breaks.
 */
public record Knob(String id, double value, String reason, String frozenIn,
                   Map<String, Double> perGame, Map<String, String> perGameReason) {
  public Knob {
    if (reason == null || reason.isBlank())
      throw new IllegalArgumentException("threshold with no reason: " + id);
    perGame = perGame == null ? Map.of() : Map.copyOf(perGame);
    perGameReason = perGameReason == null ? Map.of() : Map.copyOf(perGameReason);
  }

  public static Knob of(String id, double value, String reason) {
    return new Knob(id, value, reason, null, Map.of(), Map.of());
  }

  /** a game whose engine demands another value, with the measurement that forced it. */
  public Knob forGame(String game, double value, String reason) {
    Map<String, Double> v = new LinkedHashMap<>(perGame);
    Map<String, String> r = new LinkedHashMap<>(perGameReason);
    v.put(game, value);
    r.put(game, reason);
    return new Knob(id, this.value, this.reason, frozenIn, v, r);
  }

  public Knob frozenIn(String test) {
    return new Knob(id, value, reason, test, perGame, perGameReason);
  }

  /** the value this game gets: its own when it has one, the general one otherwise. */
  public double forGame(String game) {
    return perGame.getOrDefault(game, value);
  }
}
