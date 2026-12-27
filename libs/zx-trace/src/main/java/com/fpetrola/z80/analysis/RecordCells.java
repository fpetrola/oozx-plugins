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

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntUnaryOperator;

/**
 * The bytes of the records that go from one row of a table to another, each told as one cell wherever its record is: by a number
 * over those of the memory, as far from each other as the bytes of the record are. The number of a byte stays when the table
 * turns out to begin elsewhere, to have more rows or to be labelled by another byte: see {@link #knownBetter}.
 */
public final class RecordCells {
  private static final int MEMORY = 0x10000, NOWHERE = -1;

  /**
   * A record that goes from one row to another of a table: the one labelled so.
   *
   * @param start  the first cell of the table
   * @param length the cells of a row
   */
  public record Labelled(int start, int length, int rows, int labelOffset, int label) {
    /** Where its row begins with memory as it is now; -1 when no row has the label, or several do. */
    public int row(IntUnaryOperator memory) {
      int found = NOWHERE;
      for (int row = start; row < start + rows * length; row += length)
        if ((memory.applyAsInt(row + labelOffset) & 0xff) == label) {
          if (found >= 0)
            return NOWHERE;
          found = row;
        }
      return found;
    }

    /** Whether the cell is of its table. */
    public boolean goesOver(int cell) {
      return cell >= start && cell < start + rows * length;
    }

    /** How far in its row a cell of the table is. */
    public int offsetOf(int cell) {
      return Math.floorMod(cell - start, length);
    }

    public String name(int offset) {
      return String.format("%04X+%d", start, offset);
    }
  }

  /** @param first where the table was first said to start: the numbers are of the row there */
  private record Known(int first, Labelled record) {
  }

  private final List<Known> known = new ArrayList<>();

  /** Whether the cell is one of these, and not one of the memory. */
  public static boolean isOne(int cell) {
    return cell >= MEMORY;
  }

  /** A byte of the record. */
  public synchronized int cellOf(Labelled record, int offset) {
    for (int k = 0; k < known.size(); k++)
      if (known.get(k).record.equals(record))
        return number(k, offset);
    known.add(new Known(record.start(), record));
    return number(known.size() - 1, offset);
  }

  private int number(int k, int offset) {
    Known its = known.get(k);
    return MEMORY * (k + 1) + its.first + Math.floorMod(its.record.start() + offset - its.first, its.record.length());
  }

  /** The records there are, as they are best known. */
  public synchronized List<Labelled> records() {
    return known.stream().map(Known::record).toList();
  }

  /** The record is the same as the other, told by more of the game. */
  public synchronized void knownBetter(Labelled before, Labelled now) {
    for (int k = 0; k < known.size(); k++)
      if (known.get(k).record.equals(before))
        known.set(k, new Known(known.get(k).first, now));
  }

  private Known knownOf(int cell) {
    return known.get(cell / MEMORY - 1);
  }

  /** The record the cell is a byte of. */
  public synchronized Labelled record(int cell) {
    return knownOf(cell).record;
  }

  public synchronized int offset(int cell) {
    return knownOf(cell).record.offsetOf(cell % MEMORY);
  }

  /** Where the cell is with memory as it is now; itself when it is one of the memory, -1 when the record is not to be found. */
  public synchronized int address(int cell, IntUnaryOperator memory) {
    if (!isOne(cell))
      return cell;
    int row = record(cell).row(memory);
    return row < 0 ? NOWHERE : row + offset(cell);
  }

  /** Everywhere the cell may be: one address for each row. */
  synchronized int[] addresses(int cell) {
    if (!isOne(cell))
      return new int[]{cell};
    Labelled record = record(cell);
    int[] addresses = new int[record.rows()];
    for (int row = 0; row < addresses.length; row++)
      addresses[row] = record.start() + row * record.length() + offset(cell);
    return addresses;
  }

  /** Whether that is a byte of its record that can be changed: not the label, or it would be another record. */
  synchronized boolean holds(int cell) {
    int k = cell / MEMORY - 1;
    if (k < 0 || k >= known.size())
      return false;
    int away = cell % MEMORY - known.get(k).first;
    return away >= 0 && away < known.get(k).record.length() && offset(cell) != known.get(k).record.labelOffset();
  }

  /** The address, or where the table is and how far in the record. */
  public String name(int cell) {
    return !isOne(cell) ? String.format("%04X", cell) : record(cell).name(offset(cell));
  }
}
