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
import com.fpetrola.z80.method.Trace.Placed;

import java.util.List;
import java.util.Map;

/** A trace that also followed the keys: what {@link AnalysisTrace} answers, plus the writes they reached. */
public final class KeyedTrace extends AnalysisTrace {
  private final List<KeyWrite> keyWrites;
  private final List<Placed> placements;
  private final Map<Integer, int[]> madeOf;

  public KeyedTrace(AnalysisDB db, List<KeyWrite> keyWrites) {
    this(db, keyWrites, List.of(), Map.of());
  }

  public KeyedTrace(AnalysisDB db, List<KeyWrite> keyWrites, PlaceFlow places) {
    this(db, keyWrites, places.placements(), places.madeOf());
  }

  private KeyedTrace(AnalysisDB db, List<KeyWrite> keyWrites, List<Placed> placements, Map<Integer, int[]> madeOf) {
    super(db);
    this.keyWrites = keyWrites;
    this.placements = placements;
    this.madeOf = madeOf;
  }

  @Override
  public Map<Integer, int[]> madeOf() {
    return madeOf;
  }

  @Override
  public List<Placed> placements() {
    return placements;
  }

  @Override
  public List<KeyWrite> keyWrites() {
    return keyWrites;
  }
}
