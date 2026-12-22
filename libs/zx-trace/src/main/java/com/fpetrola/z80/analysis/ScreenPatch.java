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

import com.fpetrola.z80.method.colour.Box;

import java.util.BitSet;

/** The screen pixel bytes (4000-57FF, no attributes) a call wrote in a frame, each once. */
public final class ScreenPatch {
  private static final int PIXELS = 0x4000, PIXELS_END = 0x5800;
  private final BitSet bytes = new BitSet(PIXELS_END - PIXELS);
  private int minCol = 32, maxCol = -1, minRow = 192, maxRow = -1;

  /** adds a screen byte; attributes and anything outside the pixels are left out. */
  public void add(int address) {
    if (address < PIXELS || address >= PIXELS_END || bytes.get(address - PIXELS))
      return;
    bytes.set(address - PIXELS);
    int col = col(address), row = row(address);
    minCol = Math.min(minCol, col);
    maxCol = Math.max(maxCol, col);
    minRow = Math.min(minRow, row);
    maxRow = Math.max(maxRow, row);
  }

  public void addAll(ScreenPatch other) {
    for (int i = other.bytes.nextSetBit(0); i >= 0; i = other.bytes.nextSetBit(i + 1))
      add(PIXELS + i);
  }

  public boolean isEmpty() {
    return bytes.isEmpty();
  }

  public int size() {
    return bytes.cardinality();
  }

  public int cols() {
    return isEmpty() ? 0 : maxCol - minCol + 1;
  }

  public int rows() {
    return isEmpty() ? 0 : maxRow - minRow + 1;
  }

  /** how many of its bytes land in the box (pixels, edges included) grown by the tolerance on every side. */
  public int inside(Box box, int tolerance) {
    int n = 0;
    for (int i = bytes.nextSetBit(0); i >= 0; i = bytes.nextSetBit(i + 1)) {
      int a = PIXELS + i, x = col(a) * 8, y = row(a);
      if (x + 7 >= box.left() - tolerance && x <= box.right() + tolerance && y >= box.top() - tolerance && y <= box.bottom() + tolerance)
        n++;
    }
    return n;
  }

  /** the pixels it covers, edges included (a byte covers its 8 pixels); null when empty. */
  public Box box() {
    return isEmpty() ? null : new Box(minCol * 8, minRow, maxCol * 8 + 7, maxRow);
  }

  /** each screen byte, by address. */
  public void forEach(java.util.function.IntConsumer address) {
    for (int i = bytes.nextSetBit(0); i >= 0; i = bytes.nextSetBit(i + 1))
      address.accept(PIXELS + i);
  }

  private int col(int address) {
    return address & 31;
  }

  private int row(int address) {
    return (((address >> 11) & 3) << 6) | (((address >> 5) & 7) << 3) | ((address >> 8) & 7);
  }
}
