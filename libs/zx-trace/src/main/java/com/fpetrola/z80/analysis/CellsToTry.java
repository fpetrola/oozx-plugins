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
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Which cells are worth changing to see whether they move the player: the ones a key takes up and another down, and their
 * neighbours; and, when none of those was the player's X, the ones that come and go the most too.
 */
final class CellsToTry {
  private static final int BY_KEYS = 8, WITH_NEIGHBOURS = 2, NEIGHBOURS = 5, COMING_AND_GOING = 20;
  private static final int STEPS = 20, VALUES = 8;
  /** how far from the X a Y may be when no key moves it, how many steps it has to make, and how many are tried. */
  static final int NEAR = 64;
  private static final int NEAR_STEPS = 10, NEAREST = 8;

  private CellsToTry() {
  }

  /** None when no cell goes up with a key and down with another. */
  static int[] first(List<KeyedCell> cells) {
    List<KeyedCell> byKeys = byKeys(cells);
    return byKeys.isEmpty() ? new int[0] : distinct(withNeighbours(byKeys, cells));
  }

  static int[] second(List<KeyedCell> cells) {
    List<KeyedCell> chosen = withNeighbours(byKeys(cells), cells);
    cells.stream().filter(CellsToTry::moves).filter(cell -> 2 * cell.small() >= cell.steps() && cell.upAndDown() >= 3)
        .sorted(Comparator.comparingInt(cell -> -cell.upAndDown())).limit(COMING_AND_GOING).forEach(chosen::add);
    return distinct(chosen);
  }

  /** How a cell changed while it was played: how many values it took, its steps, and how many of them were small. */
  record Changing(int cell, int values, int steps, int small) {
  }

  /**
   * Those near the X that may be its Y though no key was seen to move them, as what takes the player down may be only that he
   * falls: the nearest that change, by small steps, and were not tried.
   */
  static int[] near(int x, List<Changing> changing, Set<Integer> tried) {
    return changing.stream().filter(cell -> cell.cell != x && Math.abs(cell.cell - x) <= NEAR && !tried.contains(cell.cell))
        .filter(cell -> cell.values >= VALUES && cell.steps >= NEAR_STEPS && 2 * cell.small >= cell.steps)
        .sorted(Comparator.<Changing>comparingInt(cell -> Math.abs(cell.cell - x)).thenComparing(cell -> cell.cell < x)).limit(NEAREST).mapToInt(Changing::cell).toArray();
  }

  /** Those worth a label: the ones a key takes up and another down, counting every write; the surest first. */
  static int[] toLabel(List<KeyedCell> fromAnywhere) {
    return byKeys(fromAnywhere).stream().limit(KeyFlowByLaps.LABELS).mapToInt(KeyedCell::address).toArray();
  }

  /** The cells by their label where it told of them, and what was known of the others. */
  static List<KeyedCell> byLabel(List<KeyedCell> labelled, List<KeyedCell> own) {
    List<KeyedCell> all = new ArrayList<>(labelled);
    own.stream().filter(cell -> labelled.stream().noneMatch(told -> told.address() == cell.address())).forEach(all::add);
    return all;
  }

  private static List<KeyedCell> byKeys(List<KeyedCell> cells) {
    return cells.stream().filter(cell -> cell.upAndDownByKeys() > 0).sorted(Comparator.comparingInt(cell -> -cell.upAndDownByKeys())).toList();
  }

  private static List<KeyedCell> withNeighbours(List<KeyedCell> byKeys, List<KeyedCell> cells) {
    List<KeyedCell> chosen = new ArrayList<>(byKeys.stream().limit(BY_KEYS).toList());
    for (KeyedCell of : byKeys.stream().limit(WITH_NEIGHBOURS).toList()) {
      int at = of.address();
      cells.stream().filter(cell -> cell.address() != at && moves(cell))
          .sorted(Comparator.<KeyedCell>comparingInt(cell -> Math.abs(cell.address() - at)).thenComparing(cell -> cell.address() < at))
          .limit(NEIGHBOURS).forEach(chosen::add);
    }
    return chosen;
  }

  private static boolean moves(KeyedCell cell) {
    return cell.steps() >= STEPS && cell.values() >= VALUES;
  }

  private static int[] distinct(List<KeyedCell> cells) {
    LinkedHashSet<Integer> once = new LinkedHashSet<>();
    cells.forEach(cell -> once.add(cell.address()));
    return once.stream().mapToInt(Integer::intValue).toArray();
  }
}
