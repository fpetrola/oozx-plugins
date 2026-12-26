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

/**
 * Where a thing was seen drawn while one cell held its place in a map of the game's own, row after row.
 *
 * @param word   whether the byte after the cell is the high one of the same number
 * @param width  how many columns of eight pixels a row has
 * @param height how many pixels high a row is
 */
public record DrawnInAMap(int cell, boolean word, int width, int height, List<Seen> across, List<Seen> down) {
  /** Drawn from that pixel, across or down, and of that size, while the cell held that. */
  public record Seen(int held, int from, int size) {
  }
}
