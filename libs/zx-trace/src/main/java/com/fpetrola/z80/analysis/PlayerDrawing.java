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

import java.util.List;

/**
 * What one frame tells of the player's drawing: the call that read the colour zone and drew in the player's box (the reader),
 * the call above it that still is the player alone (the object, and why the climb stopped there), and the memory read under it.
 */
public final class PlayerDrawing {
  private final Invocation reader;
  private final Climb climb;
  private final List<MemoryPart> parts;

  PlayerDrawing(Invocation reader, Climb climb, List<MemoryPart> parts) {
    this.reader = reader;
    this.climb = climb;
    this.parts = List.copyOf(parts);
  }

  /** a frame where no call that read the zone drew in the box. */
  PlayerDrawing() {
    this(null, null, List.of());
  }

  public boolean found() {
    return reader != null;
  }

  public Invocation reader() {
    return reader;
  }

  public Invocation object() {
    return climb == null ? null : climb.object();
  }

  public Climb.Stop stop() {
    return climb == null ? null : climb.stop();
  }

  /** the memory read under the object, in runs of contiguous addresses, by address. */
  public List<MemoryPart> parts() {
    return parts;
  }

  @Override
  public String toString() {
    return found() ? reader + " -> " + climb.object() + " (" + climb.stop() + ") " + parts : "not found";
  }
}
