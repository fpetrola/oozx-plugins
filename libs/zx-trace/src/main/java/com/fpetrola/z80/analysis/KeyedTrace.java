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

package com.fpetrola.z80.analysis;

import com.fpetrola.z80.method.Trace.KeyWrite;
import com.fpetrola.z80.method.Trace.Landed;
import com.fpetrola.z80.method.Trace.ScreenReach;

import java.util.List;
import java.util.function.Function;

/** A trace that also followed the keys: what {@link AnalysisTrace} answers, plus the writes they reached. */
public final class KeyedTrace extends AnalysisTrace {
  private final List<KeyWrite> keyWrites;
  private final List<ScreenReach> screenReaches;
  private final Function<int[], List<int[]>> held;
  private final Function<int[], List<Played>> played;
  private final List<Landed> landed;

  public KeyedTrace(AnalysisDB db, List<KeyWrite> keyWrites, List<ScreenReach> screenReaches) {
    this(db, keyWrites, screenReaches, cells -> List.of());
  }

  /** {@code held} tells what some bytes held frame by frame, when someone asks: {@link KeyTrace#held}. */
  public KeyedTrace(AnalysisDB db, List<KeyWrite> keyWrites, List<ScreenReach> screenReaches, Function<int[], List<int[]>> held) {
    this(db, keyWrites, screenReaches, held, cells -> List.of());
  }

  /** {@code played} tells every frame with the keys the game was told were held: {@link KeyTrace#played}. */
  public KeyedTrace(AnalysisDB db, List<KeyWrite> keyWrites, List<ScreenReach> screenReaches, Function<int[], List<int[]>> held, Function<int[], List<Played>> played) {
    this(db, keyWrites, screenReaches, held, played, List.of());
  }

  /** {@code landed} tells where what came with no axis fell on the screen: {@link KeyTrace.Reached#landed}. */
  public KeyedTrace(AnalysisDB db, List<KeyWrite> keyWrites, List<ScreenReach> screenReaches, Function<int[], List<int[]>> held, Function<int[], List<Played>> played,
                    List<Landed> landed) {
    super(db);
    this.landed = landed;
    this.held = held;
    this.played = played;
    this.keyWrites = keyWrites;
    this.screenReaches = screenReaches;
  }

  @Override
  public List<ScreenReach> screenReaches() {
    return screenReaches;
  }

  @Override
  public List<int[]> heldBy(int... cells) {
    return held.apply(cells);
  }

  @Override
  public List<Played> playedWith(int... cells) {
    return played.apply(cells);
  }

  /** The keys of a recording, followed through all it plays. */
  public static KeyedTrace of(KeyTrace keys) {
    KeyTrace.Reached reached = keys.screenReaches();
    return new KeyedTrace(new AnalysisDB(), keys.writes(), reached.reaches(), keys::held, keys::played, reached.landed());
  }

  @Override
  public List<Landed> landed() {
    return landed;
  }

  @Override
  public List<KeyWrite> keyWrites() {
    return keyWrites;
  }
}
