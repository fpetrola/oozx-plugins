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
package com.fpetrola.z80.method.techniques;

/**
 * A row and a column in one cell, a step of the row being a leap of so many columns: the leap is taken again and again, from
 * several columns and through several rows, and hardly any other step is between the two.
 */
abstract class RowAndColumn implements Reading {
  private static final int SMALLEST = 8, TIMES_THE_COLUMN = 4, AGAIN = 10, SHARE = 50, COLUMNS = 3, ROWS = 3, MANY_ROWS = 512;
  private static final double BETWEEN = 0.2;

  /** the part of a step this reading is of. */
  abstract int part(int step, int rows, int row);

  public Steps of(Changes cell, Changes before) {
    int row = row(cell);
    if (row == 0)
      return Steps.NONE;
    Steps steps = new Steps(cell.count());
    for (int i = 1; i <= cell.count(); i++) {
      int part = part(cell.step(i), rows(cell.step(i), row), row);
      if (part != 0)
        steps.add(cell.tick(i), part);
    }
    return steps;
  }

  /** how many rows a step goes, to the nearest. */
  private static int rows(int step, int row) {
    return Integer.signum(step) * ((2 * Math.abs(step) + row) / (2 * row));
  }

  /** how many columns a row has, 0 when the cell is no such two. */
  private static int row(Changes cell) {
    int[] times = new int[129];
    for (int i = 1; i <= cell.count(); i++)
      times[Math.abs(cell.step(i))]++;
    int column = 1;
    while (column < times.length && !often(times[column], cell))
      column++;
    int row = 0;
    for (int size = Math.max(SMALLEST, TIMES_THE_COLUMN * column); size < times.length; size++)
      if (often(times[size], cell) && times[size] > (row == 0 ? 0 : times[row]))
        row = size;
    return row > 0 && nothingBetween(times, column, row) && throughRowsAndColumns(cell, times[row], column, row) ? row : 0;
  }

  private static boolean often(int times, Changes cell) {
    return times >= AGAIN && times * SHARE >= cell.count();
  }

  private static boolean nothingBetween(int[] times, int column, int row) {
    int between = 0, ofTheRow = 0;
    for (int size = 2 * column; size <= row - 2 * column; size++)
      between += times[size];
    for (int size = row - column; size <= Math.min(row + column, times.length - 1); size++)
      ofTheRow += times[size];
    return between <= BETWEEN * ofTheRow;
  }

  private static boolean throughRowsAndColumns(Changes cell, int times, int column, int row) {
    int[] from = new int[row];
    boolean[] through = new boolean[MANY_ROWS];
    int at = MANY_ROWS / 2, columns = 0, rows = 0;
    for (int i = 1; i <= cell.count(); i++) {
      int gone = rows(cell.step(i), row);
      if (gone == 0 || Math.abs(cell.step(i) - gone * row) > column)
        continue;
      from[cell.value(i - 1) % row]++;
      at += gone;
      if (at >= 0 && at < MANY_ROWS)
        through[at] = true;
    }
    for (int each : from)
      columns += each * SHARE >= times ? 1 : 0;
    for (boolean each : through)
      rows += each ? 1 : 0;
    return columns >= COLUMNS && rows >= ROWS;
  }
}
