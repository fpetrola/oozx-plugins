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

import com.fpetrola.z80.analysis.CellTrials.Change;
import com.fpetrola.z80.analysis.CellTrials.Role;
import com.fpetrola.z80.analysis.CellTrials.Tried;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.IntFunction;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Who keeps the player across and down, among the cells tried. Nothing here depends on the game. */
final class PlayerChoice {
  private static final double X_REACH = 24, X_PLAYER = .7, X_PARTLY = .5, X_PURITY = .15;
  /** another candidate that obeys the keys this much more leaves the X unknown, and is not left out by how it moves; one that obeys less than this is in doubt. */
  private static final double MARGIN = .3;
  private static final double Y_REACH = 12, Y_PLAYER = .7, Y_PURITY = .35;
  static final int FAR = 64;
  /** less is asked of one beside the X. */
  private static final double BESIDE_PLAYER = .65, BESIDE_PURITY = .2;
  private static final int BESIDE = 4;
  private static final double EXACT_MOMENTS = .6, EXACT_SCORE = .75;
  private static final int EXACT_SUMS = 2, EXACT_LOOKS = 4;

  private PlayerChoice() {
  }

  /** A cell or none, what is to be said of it, and why it is in doubt; null when it is not. */
  record Chosen(Tried cell, String note, PlayerByTrial.Doubt doubt) {
    Chosen(Tried cell, String note) {
      this(cell, note, null);
    }
  }

  /** The cells chosen, null what is not known; {@code size} is how many bytes apart the things of a list are, 0 for no list. */
  record Pair(Tried x, Tried y, int size, String note, PlayerByTrial.Doubt ofTheY) {
  }

  /** What a pass says: the cells, null when not known; whether the X is one of a list, or X and Y one place in a map that is not the screen's; and {@code partly}, that the X does not pass. */
  record Said(Integer x, Integer y, String note, boolean inAList, boolean ofItsOwnMap, PlayerByTrial.Doubt ofTheY, boolean partly) {
    Said(Integer x, Integer y, String note) {
      this(x, y, note, false, false, null, false);
    }
  }

  /** What the passes together say; {@code pass} 0 when none does; {@code again}, the list worth trying with more moments, 0 when none. */
  record Resolved(Said said, int pass, int again) {
  }

  private static double obeys(Tried cell) {
    return cell.obeys() / (double) Math.max(1, cell.letGo());
  }

  private static double points(Tried cell) {
    return cell.player() * cell.purity() * obeys(cell);
  }

  /** the first of the greatest, as the order they were tried in breaks ties. */
  private static <T> T most(Collection<T> of, Comparator<T> by) {
    T best = null;
    for (T each : of)
      if (best == null || by.compare(each, best) > 0)
        best = each;
    return best;
  }

  static boolean passesAsX(Tried cell) {
    return movesAcross(cell) && cell.player() >= X_PLAYER;
  }

  /** Passes, or is the player more than half of the time and obeys the keys: he may go from one thing of a list to another. */
  static boolean mayBeX(Tried cell) {
    return passesAsX(cell) || movesAcross(cell) && cell.player() >= X_PARTLY && obeys(cell) >= MARGIN;
  }

  /** Those that pass; the others too when none of those obeys the keys, as it may be an enemy's. */
  private static List<Tried> mayBeX(List<Tried> cells) {
    List<Tried> pass = cells.stream().filter(PlayerChoice::passesAsX).toList();
    return pass.stream().anyMatch(cell -> obeys(cell) >= MARGIN) ? pass : cells.stream().filter(PlayerChoice::mayBeX).toList();
  }

  private static boolean movesAcross(Tried cell) {
    return (cell.role() == Role.X || cell.role() == Role.BOTH) && cell.reach() >= X_REACH && cell.purity() >= X_PURITY;
  }

  /** Of two or more, only those that move as a person moves them, when some does; all, when one of the others obeys the keys much more than any of those. */
  private static List<Tried> asAPerson(List<Tried> cells, Set<Integer> people) {
    List<Tried> moved = cells.size() < 2 ? List.of() : cells.stream().filter(cell -> people.contains(cell.cell())).toList();
    return moved.isEmpty() || mostObeys(cells) - mostObeys(moved) >= MARGIN ? cells : moved;
  }

  /** Without those that are a copy as the frame begins, when some is not: of a place written and copied to another, the one the game goes on from. */
  private static List<Tried> notCopied(List<Tried> cells) {
    List<Tried> own = cells.stream().filter(cell -> !cell.copied()).toList();
    return own.isEmpty() ? cells : own;
  }

  /**
   * Those a key takes up and another down, when some is: what goes on by itself changes too when the keys are let go, as the game
   * may go faster, but no key takes it back.
   */
  private static List<Tried> bothWays(List<Tried> cells, Set<Integer> bothWays) {
    List<Tried> taken = cells.stream().filter(cell -> bothWays.contains(cell.cell())).toList();
    return taken.isEmpty() ? cells : taken;
  }

  private static double mostObeys(List<Tried> cells) {
    return cells.stream().mapToDouble(PlayerChoice::obeys).max().orElse(0);
  }

  /** Whether the cell, by the last of these passes that tried it, does something else so seldom when the keys are let go that it may not be the player's. */
  static boolean hardlyObeys(int address, Collection<CellTrials.Pass> passes) {
    return passes.stream().flatMap(pass -> pass.cells().stream()).filter(cell -> cell.cell() == address).reduce((before, last) -> last).filter(cell -> obeys(cell) < MARGIN).isPresent();
  }

  /** Whether there are two or more to choose from, for the X or for the Y. */
  static boolean contested(CellTrials.Pass pass) {
    return pass.cells().stream().filter(PlayerChoice::mayBeX).count() > 1 || pass.cells().stream().filter(cell -> cell.role() == Role.Y).count() > 1;
  }

  /** @param people the cells that move as a person moves them, here and below: they only settle a choice, and never leave out the only one */
  static Chosen x(List<Tried> cells, Set<Integer> people) {
    return x(cells, people, Set.of());
  }

  /** @param bothWays the cells a key takes up and another down, here and below */
  static Chosen x(List<Tried> cells, Set<Integer> people, Set<Integer> bothWays) {
    List<Tried> pass = asAPerson(bothWays(notCopied(mayBeX(cells)), bothWays), people);
    if (pass.isEmpty())
      return new Chosen(null, "ninguna celda corre el dibujo de costado");
    Tried moves = most(pass, Comparator.comparingDouble(PlayerChoice::points).thenComparingDouble(cell -> cell.player() * cell.purity())),
        obeys = most(pass, Comparator.comparingDouble(PlayerChoice::obeys));
    return obeys(obeys) - obeys(moves) >= MARGIN
        ? new Chosen(null, String.format("%04X corre mejor pero %04X obedece mas a las teclas", moves.cell(), obeys.cell())) : new Chosen(moves, "");
  }

  /**
   * How far apart are the cells that move the same as x, when they are three or more evenly apart that obey alike: a list of
   * things the player may be any of; 0 when there is none. If they do not obey, they are enemies.
   */
  static int list(List<Tried> cells, Tried x) {
    TreeSet<Integer> alike = cells.stream().filter(cell -> cell.role() == x.role() && cell.perUnit() == x.perUnit() && cell.reach() >= X_REACH && obeys(cell) >= obeys(x) / 2)
        .map(Tried::cell).collect(Collectors.toCollection(TreeSet::new));
    alike.add(x.cell());
    int longest = 0, apart = 0;
    for (int size : alike.stream().map(cell -> Math.abs(cell - x.cell())).filter(d -> d >= 4 && d <= 128).collect(Collectors.toCollection(TreeSet::new))) {
      int count = 1;
      for (int at = x.cell() + size; alike.contains(at); at += size)
        count++;
      for (int at = x.cell() - size; alike.contains(at); at -= size)
        count++;
      if (count >= 3 && count > longest) {
        longest = count;
        apart = size;
      }
    }
    return apart;
  }

  /** In how many moments, and by how many sums, the drawing went up or down just what was added, though the game may put the cell back after. */
  record Exact(int moments, int sums) {
  }

  static Exact exact(List<Change> changes, int cell) {
    Map<Double, List<Change>> byUnit = new LinkedHashMap<>();
    for (Change change : changes)
      if (change.cell() == cell)
        for (ScreenShift shift : change.shifts().subList(0, Math.min(EXACT_LOOKS, change.shifts().size())))
          if (shift != null && Math.abs(shift.dx()) <= 16 && shift.dy() != 0 && Math.abs(shift.dy()) <= 32
              && CellTrials.rounded("%.2f", shift.score()) >= EXACT_SCORE) {
            double unit = shift.dy() / (double) change.sum();
            if (Stream.of(.5, 1., 2., 8.).anyMatch(each -> each == Math.abs(unit)))
              byUnit.computeIfAbsent(unit, k -> new ArrayList<>()).add(change);
          }
    if (byUnit.isEmpty())
      return new Exact(0, 0);
    Double best = most(byUnit.keySet(), Comparator.<Double>comparingInt(unit -> moments(byUnit.get(unit))).thenComparingInt(unit -> sums(byUnit.get(unit)))
        .thenComparingDouble(unit -> -Math.abs(unit)));
    return new Exact(moments(byUnit.get(best)), sums(byUnit.get(best)));
  }

  private static int moments(List<Change> changes) {
    return (int) changes.stream().map(Change::frame).distinct().count();
  }

  private static int sums(List<Change> changes) {
    return (int) changes.stream().map(Change::sum).distinct().count();
  }

  static boolean passesAsY(Tried cell) {
    return cell.role() == Role.Y && cell.reach() >= Y_REACH && cell.player() >= Y_PLAYER && cell.purity() >= Y_PURITY;
  }

  static Chosen y(List<Tried> cells, Tried x, IntFunction<Exact> exact, int far, Set<Integer> people) {
    if (x.role() == Role.BOTH)
      return new Chosen(x, "misma celda");
    Comparator<Tried> nearest = Comparator.comparingInt(cell -> -away(cell, x));
    List<Tried> down = cells.stream().filter(cell -> passesAsY(cell) && away(cell, x) <= far).toList();
    if (!down.isEmpty())
      return new Chosen(most(asAPerson(down, people), nearest), "");
    List<Tried> beside = cells.stream().filter(cell -> away(cell, x) > 0 && away(cell, x) <= Math.min(BESIDE, far) && cell.role() != Role.X
        && cell.role() != Role.BOTH && !(cell.role() == Role.Y && cell.reach() < Y_REACH)).toList();
    List<Tried> weak = beside.stream().filter(cell -> cell.role() == Role.Y && cell.player() >= BESIDE_PLAYER && cell.purity() >= BESIDE_PURITY).toList();
    if (!weak.isEmpty())
      return new Chosen(most(asAPerson(weak, people), nearest.thenComparing(cell -> cell.cell() > x.cell())), "vecina");
    Map<Tried, Exact> just = new LinkedHashMap<>();
    for (Tried cell : beside) {
      Exact it = exact.apply(cell.cell());
      if (it.moments >= Math.max(3, EXACT_MOMENTS * cell.moments()) && it.sums >= EXACT_SUMS)
        just.putIfAbsent(cell, it);
    }
    if (!just.isEmpty()) {
      Tried putBack = most(just.keySet(), Comparator.<Tried, Boolean>comparing(cell -> cell.role() == Role.Y)
          .thenComparingInt(cell -> just.get(cell).moments * just.get(cell).sums).thenComparing(nearest));
      // seen to be a Y, though it does not pass, is better than put back; but one that is a Y too is only left for a better one of the same
      Tried almost = putBack.role() != Role.Y || almostAY(putBack) ? lastY(x, far, cells) : null;
      return almost != null && almost != putBack ? lastResort(almost) : new Chosen(putBack, "vecina: corre justo aunque el juego la reponga", PlayerByTrial.Doubt.PUT_BACK);
    }
    return new Chosen(null, "sin Y");
  }

  /**
   * The last resort, once every pass left the X without a Y: one further than {@link #FAR}, as the variables of a compiled
   * program are kept anywhere. Many cells move something down the screen, so it has to be the only one that passes, that a key
   * takes up and another down, and by keys that do not move the X. Each cell is judged by the last pass that tried it. Null when
   * there is no such one, when some Y is near, and when the X is one of a list.
   *
   * @param passes those made, in order
   */
  static Tried farY(int xCell, Collection<CellTrials.Pass> passes, List<KeyedCell> keyed) {
    Map<Integer, Tried> last = new LinkedHashMap<>();
    for (CellTrials.Pass pass : passes) {
      pass.cells().forEach(cell -> last.put(cell.cell(), cell));
      if (pass.cells().stream().anyMatch(cell -> cell.cell() == xCell && mayBeX(cell) && list(pass.cells(), cell) != 0))
        return null;
    }
    Map<Integer, KeyedCell> byCell = keyed.stream().collect(Collectors.toMap(KeyedCell::address, cell -> cell));
    long across = keysOf(byCell.get(xCell));
    List<Tried> down = last.values().stream().filter(PlayerChoice::passesAsY).toList();
    if (across == 0 || down.stream().anyMatch(cell -> Math.abs(cell.cell() - xCell) <= FAR))
      return null;
    List<Tried> own = down.stream().filter(cell -> byCell.containsKey(cell.cell())).filter(cell -> {
      long up = byCell.get(cell.cell()).keysOneWay(true), back = byCell.get(cell.cell()).keysOneWay(false);
      return up != 0 && back != 0 && ((up | back) & across) == 0;
    }).toList();
    return own.size() == 1 ? own.get(0) : null;
  }

  /**
   * The Y when no cell passed as one, nor far: of those near that move the player down the screen and obey the keys, the one that
   * does it best. Each is judged by the last pass that tried it. Null when there is none, or when one near does pass.
   */
  static Tried lastY(int xCell, Collection<CellTrials.Pass> passes) {
    Map<Integer, Tried> last = new LinkedHashMap<>();
    passes.forEach(pass -> pass.cells().forEach(cell -> last.put(cell.cell(), cell)));
    Tried x = last.get(xCell);
    return last.values().stream().anyMatch(cell -> passesAsY(cell) && away(cell, x) <= FAR) ? null : lastY(x, FAR, last.values());
  }

  private static Tried lastY(Tried x, int far, Collection<Tried> cells) {
    return cells.stream().filter(cell -> almostAY(cell) && away(cell, x) > 0 && away(cell, x) <= far).max(Comparator.comparingDouble(cell -> cell.player() * cell.purity())).orElse(null);
  }

  /** Seen to move the player down the screen, and obeys the keys, though it falls short of passing. */
  private static boolean almostAY(Tried cell) {
    return cell.role() == Role.Y && cell.player() >= BESIDE_PLAYER && cell.obeys() >= 1;
  }

  static Chosen lastResort(Tried y) {
    return new Chosen(y, "Y de ultimo recurso: ninguna paso", PlayerByTrial.Doubt.LAST_RESORT);
  }

  /** The keys that take the X one way or the other, though only one way was seen; when none does it surely, all that moved it. */
  private static long keysOf(KeyedCell x) {
    if (x == null)
      return 0;
    long surely = x.keysOneWay(true) | x.keysOneWay(false);
    return surely != 0 ? surely : x.keysAtAll();
  }

  /** The nearest that passes of those tried near an X with no Y; null when none does. */
  static Tried nearY(int xCell, CellTrials.Pass near) {
    return near.cells().stream().filter(cell -> passesAsY(cell) && cell.cell() != xCell).min(Comparator.comparingInt(cell -> Math.abs(cell.cell() - xCell))).orElse(null);
  }

  private static int away(Tried cell, Tried from) {
    return Math.abs(cell.cell() - from.cell());
  }

  /** How many bytes apart the things of a list are, and how far from the X of each its Y is. */
  private record Thing(int size, int toItsY) {
  }

  /**
   * Where the things of a list keep their Y, by the cells that move the drawing across as the X does and those that move it down,
   * though no more than a part of the time it is the player: he may go from one thing to another. The distance the most things
   * have a Y at, and the nearest of them; null when two do not agree, or only two do and the one of this X was not seen to be a Y.
   */
  private static Thing thing(List<Tried> cells, Tried x) {
    if (x.role() != Role.X)
      return null;
    Set<Integer> across = cells.stream().filter(cell -> cell.role() == Role.X && cell.perUnit() == x.perUnit() && cell.reach() >= X_REACH).map(Tried::cell).collect(Collectors.toCollection(TreeSet::new)),
        down = cells.stream().filter(cell -> cell.role() == Role.Y && cell.reach() >= Y_REACH && cell.purity() >= Y_PURITY).map(Tried::cell).collect(Collectors.toSet()),
        tried = cells.stream().map(Tried::cell).collect(Collectors.toSet());
    Thing best = null;
    long most = 1;
    for (int size : across.stream().map(cell -> Math.abs(cell - x.cell())).filter(away -> away >= 4 && away <= 128).collect(Collectors.toCollection(TreeSet::new))) {
      List<Integer> things = across.stream().filter(cell -> (cell - x.cell()) % size == 0).toList();
      for (int away = 1; away < size; away++)
        for (int toItsY : new int[]{away, -away}) {
          long agree = things.stream().filter(cell -> down.contains(cell + toItsY)).count();
          if (tried.contains(x.cell() + toItsY) && (agree >= 3 || down.contains(x.cell() + toItsY))
              && (agree > most || agree == most && best != null && away < Math.abs(best.toItsY))) {
            most = agree;
            best = new Thing(size, toItsY);
          }
        }
    }
    return best;
  }

  /** X and Y come from the same thing, when there are several: when the Y there is another than the one chosen, it is the one. */
  static Pair pair(List<Tried> cells, Tried x, IntFunction<Exact> exact, Set<Integer> people) {
    Pair pair = chosenPair(cells, x, exact, people);
    Thing thing = thing(cells, pair.x);
    if (thing == null || pair.y != null && pair.y.cell() == pair.x.cell() + thing.toItsY)
      return pair;
    return new Pair(pair.x, cells.stream().filter(cell -> cell.cell() == pair.x.cell() + thing.toItsY).findFirst().orElseThrow(), thing.size, "la Y de su ficha", null);
  }

  /** In a list, the best thing that has both; of those that pass when x does. */
  private static Pair chosenPair(List<Tried> cells, Tried x, IntFunction<Exact> exact, Set<Integer> people) {
    int size = list(cells, x);
    if (size == 0) {
      Chosen y = y(cells, x, exact, FAR, people);
      return new Pair(x, y.cell, 0, y.note, y.doubt);
    }
    List<Tried> things = asAPerson(cells.stream().filter(cell -> cell.role() == x.role() && cell.perUnit() == x.perUnit() && (cell.cell() - x.cell()) % size == 0 && (passesAsX(x) ? passesAsX(cell) : mayBeX(cell)))
        .sorted(Comparator.comparingDouble(cell -> -points(cell))).toList(), people);
    for (Tried thing : things) {
      Chosen y = y(cells, thing, exact, size - 1, people);
      if (y.cell != null)
        return new Pair(thing, y.cell, size, y.note, y.doubt);
    }
    return new Pair(x, null, size, "sin Y", null);
  }

  static Said said(CellTrials.Pass pass, Set<Integer> people) {
    return said(pass, people, Set.of());
  }

  static Said said(CellTrials.Pass pass, Set<Integer> people, Set<Integer> bothWays) {
    Chosen x = x(pass.cells(), people, bothWays);
    if (x.cell == null)
      return new Said(null, null, x.note);
    Pair pair = pair(pass.cells(), x.cell, cell -> exact(pass.changes(), cell), people);
    String list = pair.size == 0 ? "" : "lista de fichas de " + pair.size + " bytes: el lugar puede cambiar";
    CellTrials.Grid grid = pair.y == pair.x ? pass.grids().get(pair.x.cell()) : null;
    if (grid != null && grid.parts() != null)
      return new Said(grid.parts().column(), grid.parts().row(), String.format("la columna y la fila de %04X, un lugar en un mapa de %d columnas", pair.x.cell(), grid.width()), pair.size != 0, false, null, !passesAsX(pair.x));
    String map = grid == null ? "" : "es un lugar en un mapa de " + grid.width() + " columnas" + (Math.abs(grid.height()) == 8 ? "" : " y filas de " + Math.abs(grid.height()) + " pixeles");
    return new Said(pair.x.cell(), pair.y == null ? null : pair.y.cell(), Stream.of(pair.note, map, list).filter(text -> !text.isEmpty()).collect(Collectors.joining("; ")), pair.size != 0, grid != null, pair.ofTheY, !passesAsX(pair.x));
  }

  /** @param pass what pass 1, 2 or 3 -the one with more moments- says; null when it was not made or had nothing to try */
  static Resolved resolve(IntFunction<Said> pass) {
    String note = "sin datos";
    for (int p = 1; p <= 2; p++) {
      Said said = pass.apply(p);
      if (said == null)
        continue;
      if (said.x != null && said.y != null && !said.partly)
        return new Resolved(said, p, 0);
      if (said.x != null || said.note.contains("obedece")) {
        Said more = pass.apply(3);
        if (more != null && said.partly)
          return new Resolved(more, more.x == null ? 0 : 3, 0);
        if (more != null && more.x != null && (more.y != null || said.x == null))
          return new Resolved(more, 3, 0);
        return new Resolved(said, p, more == null ? p : 0);
      }
      note = said.note;
    }
    return new Resolved(new Said(null, null, note), 0, 0);
  }

  /**
   * The list worth a last try with more moments when no X came: the longest that has something, unless it was the one tried with
   * more moments already; 0 when there is none.
   *
   * @param second how many cells the second list has
   * @param again  the list already tried with more moments, 0 when none was
   */
  static int lastTry(Resolved resolved, int second, int again) {
    int list = second > 0 ? 2 : 1;
    return resolved.said.x != null || list == again ? 0 : list;
  }

  /** What stands after the last try. */
  static Resolved lastResolved(Resolved resolved, Said last) {
    return last == null || last.x == null ? resolved : new Resolved(last, 4, 0);
  }

  /** Every cell that passed as X in some pass: one alone is a sure answer. */
  static Set<Integer> passed(Collection<CellTrials.Pass> passes) {
    return passes.stream().flatMap(pass -> pass.cells().stream()).filter(PlayerChoice::passesAsX).map(Tried::cell)
        .collect(Collectors.toCollection(TreeSet::new));
  }
}
