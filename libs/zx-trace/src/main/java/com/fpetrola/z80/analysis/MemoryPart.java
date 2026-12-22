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

/**
 * A run of contiguous memory read under the player's call: [from, to), how many reads, and whether the frame wrote it before
 * reading (probably a variable rather than graphics: marked, not dropped).
 */
public record MemoryPart(int from, int to, int reads, boolean writtenThisFrame) {
  @Override
  public String toString() {
    return String.format("%04X-%04X x%d%s", from, to, reads, writtenThisFrame ? " (written)" : "");
  }
}
