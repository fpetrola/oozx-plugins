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

import com.fpetrola.z80.analysis.PlayerByTrial.Answer;
import com.fpetrola.z80.analysis.PlayerByTrial.Doubt;
import com.fpetrola.z80.analysis.PlayerByTrial.Way;
import com.fpetrola.z80.method.DrawnAt;

import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalInt;
import java.util.Set;
import java.util.stream.Collectors;

/** The passes a search made: who the player is by them, chosen again as more is known of how the cells move. */
public final class Trials {
  static final int WITH_MORE = 3, LAST = 4, NEAR = 5;
  private final Way way;
  private final Map<Integer, CellTrials.Pass> passes;
  private final List<KeyedCell> cells;
  private final Set<Integer> bothWays;
  /** those tried only for a Y, near an X that had none; null when they were not. */
  private CellTrials.Pass near;

  Trials(Way way, Map<Integer, CellTrials.Pass> passes, List<KeyedCell> cells) {
    this.way = way;
    this.passes = passes;
    this.cells = cells;
    this.bothWays = cells.stream().filter(cell -> cell.upAndDownByKeys() > 0).map(KeyedCell::address).collect(Collectors.toSet());
  }

  void tried(CellTrials.Pass near) {
    this.near = near;
  }

  Set<Integer> cellsTried() {
    return passes.values().stream().flatMap(pass -> pass.cells().stream()).map(CellTrials.Tried::cell).collect(Collectors.toSet());
  }

  /** Whether some pass left several to choose from. */
  public boolean contested() {
    return passes.values().stream().anyMatch(PlayerChoice::contested);
  }

  PlayerChoice.Resolved resolved(Set<Integer> people) {
    return PlayerChoice.resolve(pass -> said(pass, people));
  }

  private PlayerChoice.Said said(int pass, Set<Integer> people) {
    return passes.containsKey(pass) ? PlayerChoice.said(passes.get(pass), people, bothWays) : null;
  }

  /** With the last try, when nothing else said an X. */
  private PlayerChoice.Resolved last(Set<Integer> people) {
    PlayerChoice.Resolved resolved = resolved(people);
    return resolved.said().x() == null ? PlayerChoice.lastResolved(resolved, said(LAST, people)) : resolved;
  }

  /** @param people the cells that move as a person moves them; none when it is not known */
  public Answer choose(Set<Integer> people) {
    PlayerChoice.Resolved resolved = last(people);
    PlayerChoice.Said said = resolved.said(), without = people.isEmpty() ? said : last(Set.of()).said();
    EnumSet<Doubt> doubts = EnumSet.noneOf(Doubt.class);
    if (said.inAList()) doubts.add(Doubt.IN_A_LIST);
    if (said.ofTheY() != null) doubts.add(said.ofTheY());
    if (said.ofItsOwnMap()) doubts.add(Doubt.OWN_MAP);
    if (!Objects.equals(said.x(), without.x()) || !Objects.equals(said.y(), without.y())) doubts.add(Doubt.BY_ITS_MOVES);
    if (said.x() != null && said.partly()) doubts.add(Doubt.PARTLY_THE_PLAYER);
    if (said.x() != null && PlayerChoice.hardlyObeys(said.x(), passes.values())) doubts.add(Doubt.HARDLY_OBEYS);
    List<Integer> passed = List.copyOf(PlayerChoice.passed(passes.values()));
    CellTrials.Tried far = said.x() == null || said.y() != null ? null : PlayerChoice.farY(said.x(), passes.values(), cells);
    if (far != null) {
      doubts.add(Doubt.FAR_Y);
      return new Answer(optional(said.x()), OptionalInt.of(far.cell()), drawn(resolved.pass(), said.x()), drawnLast(far.cell()), resolved.pass(),
          "Y lejos de la X (" + Math.abs(far.cell() - said.x()) + " bytes)", passed, doubts, way);
    }
    CellTrials.Tried almost = said.x() == null || said.y() != null ? null : PlayerChoice.lastY(said.x(), passes.values());
    if (almost != null) {
      PlayerChoice.Chosen last = PlayerChoice.lastResort(almost);
      doubts.add(last.doubt());
      return new Answer(optional(said.x()), OptionalInt.of(almost.cell()), drawn(resolved.pass(), said.x()), drawnLast(almost.cell()), resolved.pass(),
          last.note(), passed, doubts, way);
    }
    CellTrials.Tried beside = near == null || said.x() == null || said.y() != null ? null : PlayerChoice.nearY(said.x(), near);
    if (beside != null) {
      doubts.add(Doubt.BY_NO_KEY);
      return new Answer(optional(said.x()), OptionalInt.of(beside.cell()), drawn(resolved.pass(), said.x()), near.drawn().getOrDefault(beside.cell(), DrawnAt.UNKNOWN), resolved.pass(),
          "Y cercana que ninguna tecla mueve", passed, doubts, way);
    }
    return new Answer(optional(said.x()), optional(said.y()), drawn(resolved.pass(), said.x()),
        Objects.equals(said.x(), said.y()) ? DrawnAt.UNKNOWN : drawn(resolved.pass(), said.y()), resolved.pass(), said.note(), passed, doubts, way,
        said.ofItsOwnMap() ? passes.get(resolved.pass()).places().get(said.x()) : null);
  }

  private DrawnAt drawn(int pass, Integer cell) {
    return cell == null ? DrawnAt.UNKNOWN : passes.get(pass).drawn().getOrDefault(cell, DrawnAt.UNKNOWN);
  }

  /** By the last pass that tried it, as it was judged by. */
  private DrawnAt drawnLast(int cell) {
    return passes.values().stream().map(pass -> pass.drawn().get(cell)).filter(Objects::nonNull).reduce(DrawnAt.UNKNOWN, (before, last) -> last);
  }

  private static OptionalInt optional(Integer cell) {
    return cell == null ? OptionalInt.empty() : OptionalInt.of(cell);
  }
}
