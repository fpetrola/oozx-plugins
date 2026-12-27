/*
 * Copyright (c) 2023-2026 Fernando Damian Petrola
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.fpetrola.oozx.speccy.tools.map;

import com.fpetrola.z80.analysis.RecordCells;
import com.fpetrola.z80.analysis.RecordCells.Labelled;
import com.fpetrola.z80.method.Timeline;

import java.util.Arrays;
import java.util.function.IntUnaryOperator;
import java.util.stream.IntStream;

/**
 * The game as the player's cells tell it when they are bytes of a record that goes from row to row of a table: the bytes of the
 * record, wherever it is, are read as if they were some cells that never change, one after another. For cells of the memory it is
 * the game as it is.
 */
final class CellsFollowed {
  /** cells around the record's that are to hold one value too: those beside a cell are looked at when it is read as a place. */
  private static final int AROUND = 8;
  /** of the ticks in which two records are both found, those in which they have to be the same place to be one; and a record in one row so much of the time is in it always. */
  private static final double SAME = 0.9;
  private final Timeline timeline;
  /** the record followed, null with none, and the number of each byte of it. */
  private final Labelled record;
  private final int[] numbers;
  private final int at;

  private CellsFollowed(Timeline timeline, Labelled record, int[] numbers, int at) {
    this.timeline = timeline;
    this.record = record;
    this.numbers = numbers;
    this.at = at;
  }

  static CellsFollowed asTheyAre(Timeline played) {
    return new CellsFollowed(played, null, new int[0], 0);
  }

  /** Null when there is no room in the memory for what the record holds. */
  static CellsFollowed of(Timeline played, KeysFollowed.Player player, RecordCells records) {
    int cell = RecordCells.isOne(player.x()) ? player.x() : player.y().orElse(-1);
    if (!RecordCells.isOne(cell))
      return asTheyAre(played);
    Labelled record = records.record(cell);
    int[] numbers = IntStream.range(0, record.length()).map(offset -> records.cellOf(record, offset)).toArray();
    int at = room(played, record.length());
    return at < 0 ? null : new CellsFollowed(played.holding(at, held(played, record)), record, numbers, at);
  }

  /** Where that many cells hold one value all along, the last there are. */
  private static int room(Timeline played, int length) {
    int still = 0;
    for (int cell = 0xffff; cell >= Timeline.FROM + Screens.SCREEN; cell--) {
      still = played.changesOf(cell).length == 0 ? still + 1 : 0;
      if (still == length + 2 * AROUND)
        return cell + AROUND;
    }
    return -1;
  }

  /** Told at the end of each tick, where the row of the record begins, -1 while it is not to be found, and what the table holds. */
  private interface Seen {
    void at(int tick, int row, int[] table);
  }

  private static void follow(Timeline played, Labelled record, Seen seen) {
    int start = record.start();
    int[] table = new int[record.rows() * record.length()];
    for (int k = 0; k < table.length && start + k <= 0xffff; k++)
      table[k] = played.initial(start + k);
    int row = record.row(address -> table[address - start]);
    for (int tick = 0; tick < played.ticks(); tick++) {
      boolean labelled = false;
      for (int change = played.firstChange(tick); change < played.firstChange(tick + 1); change++) {
        int k = played.address(change) - start;
        if (k >= 0 && k < table.length) {
          table[k] = played.value(change);
          labelled |= k % record.length() == record.labelOffset();
        }
      }
      if (labelled)
        row = record.row(address -> table[address - start]);
      seen.at(tick, row, table);
    }
  }

  /** What the bytes of the record hold at the end of each tick, wherever it is; while it is not to be found, what they held. */
  private static int[][] held(Timeline played, Labelled record) {
    int[][] held = new int[record.length()][played.ticks()];
    boolean[] found = {false};
    follow(played, record, (tick, row, table) -> {
      for (int k = 0; k < held.length; k++)
        if (row >= 0) {
          held[k][tick] = table[row - record.start() + k];
          if (!found[0])
            Arrays.fill(held[k], 0, tick, held[k][tick]);
        } else if (tick > 0)
          held[k][tick] = held[k][tick - 1];
      found[0] |= row >= 0;
    });
    return held;
  }

  private static int[] rows(Timeline played, Labelled record) {
    int[] rows = new int[played.ticks()];
    follow(played, record, (tick, row, table) -> rows[tick] = row);
    return rows;
  }

  /** In how many ticks the record was in the row of that cell. */
  static int ticksIn(Timeline played, Labelled record, int cell) {
    int its = cell - record.offsetOf(cell);
    return (int) Arrays.stream(rows(played, record)).filter(row -> row == its).count();
  }

  /**
   * Whether the record was also, for a while, in other rows than that of the cell. If not there is nothing to follow: the cell
   * tells the same, and goes on telling it while the label is nowhere, as in a table that is none -Dan Dare's-.
   */
  static boolean leavesTheRowOf(Timeline played, Labelled record, int cell) {
    int its = cell - record.offsetOf(cell), rows[] = rows(played, record);
    long found = Arrays.stream(rows).filter(row -> row >= 0).count(), elsewhere = Arrays.stream(rows).filter(row -> row >= 0 && row != its).count();
    return elsewhere > (1 - SAME) * found;
  }

  /** Whether both were nearly always the same place, though the table is said to begin elsewhere or the label to be another byte. */
  static boolean isTheSame(Timeline played, Labelled one, Labelled other) {
    if (one.length() != other.length() || one.start() >= other.start() + other.rows() * other.length() || other.start() >= one.start() + one.rows() * one.length())
      return false;
    int[] its = rows(played, one), others = rows(played, other);
    int both = 0, same = 0;
    for (int tick = 0; tick < its.length; tick++)
      if (its[tick] >= 0 && others[tick] >= 0) {
        both++;
        same += Math.abs(its[tick] - others[tick]) < one.length() ? 1 : 0;
      }
    return both > 0 && same >= SAME * both;
  }

  Timeline timeline() {
    return timeline;
  }

  /** The cell of the timeline where that one of the player's is. */
  int cell(int one) {
    for (int offset = 0; offset < numbers.length; offset++)
      if (numbers[offset] == one)
        return at + offset;
    return one;
  }

  /** The other way round: what a cell of the timeline is. */
  int told(int cell) {
    return isOfTheRecord(cell) ? numbers[cell - at] : cell;
  }

  private boolean isOfTheRecord(int cell) {
    return cell >= at && cell < at + numbers.length;
  }

  String name(int cell) {
    return isOfTheRecord(cell) ? record.name(cell - at) : String.format("%04X", cell);
  }

  /** Where a cell of the timeline is in the memory now; -1 when the record is not to be found. */
  int address(int cell, IntUnaryOperator memory) {
    if (!isOfTheRecord(cell))
      return cell;
    int row = record.row(memory);
    return row < 0 ? -1 : row + cell - at;
  }

  /** The memory with what the record holds now in those cells; null when the record is not to be found. */
  IntUnaryOperator in(IntUnaryOperator memory) {
    if (record == null)
      return memory;
    int row = record.row(memory);
    return row < 0 ? null : address -> memory.applyAsInt(isOfTheRecord(address) ? row + address - at : address);
  }
}
