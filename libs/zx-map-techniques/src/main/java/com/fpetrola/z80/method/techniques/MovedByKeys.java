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

import com.fpetrola.z80.method.Blackboard;
import com.fpetrola.z80.method.Capture;
import com.fpetrola.z80.method.Decl;
import com.fpetrola.z80.method.Fact;
import com.fpetrola.z80.method.Keys;
import com.fpetrola.z80.method.Proof;
import com.fpetrola.z80.method.Technique;
import com.fpetrola.z80.method.Trace;
import com.fpetrola.z80.method.Trace.Decided;
import com.fpetrola.z80.method.Trace.KeyWrite;
import com.fpetrola.z80.method.Trace.Landed;
import com.fpetrola.z80.method.Trace.ScreenReach;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IntSummaryStatistics;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.IntStream;

/**
 * WHAT EACH KEY MOVES AND WHERE THE PLAYER IS, followed and not watched: of the writes the keys reached,
 * those that took a cell from its own value to another while one key alone was pressed. A step is told
 * modulo the cell's stride, the smallest power of two that leaves no step of it at zero: on a screen
 * pointer, a row (32) is the other coordinate and what remains is the key's. A cell the steps of which went
 * one way, but for a few left by the speed it kept from before (four to one at least), is MOVED that way. Of the cells some key moved, those the address of what is drawn
 * depends on are the position of the player: the column is its X and the rows its Y.
 *
 * <p>When a state steers the cell -a decision open at every write of it whose tested bits tell its
 * way (in JSW, bit 0 of 85D0 picks -1 or +1)- the state says: a key every change of which to those
 * bits leaves them on one way moves the cell that way, and a key that never changes them does not
 * move it. Writes where the state kept its bits -the air, where the table does not turn- are not the
 * key's doing. Otherwise the cell is only AFFECTED, which is what a jump does to a height.
 */
public final class MovedByKeys implements Technique {
  private static final Decl DECL = Decl.phase(7)
      .name("moved by keys")
      .says("a cell the steps of which, with one key alone pressed and told modulo its stride, went one way"
          + " four times to one at least is moved by that key that way; or the way of which a state's bits decide, and every change the key"
          + " makes to them points one way; a cell some key moved that the column of the address drawn depends on"
          + " is the X, the rows of it the Y, and both a cell that reaches the two with no other on the rows alone;"
          + " a cell a key moved one way that reaches the screen only through a copy with another layout takes the axis where"
          + " what the copy brings lands follows a line over its value")
      .witness("jsw", "the keys of the left move 85D3, the pointer of Willy, by -1 through the state 85D0,"
          + " those of the right by +1")
      .frozenIn("MovedByKeysTest, AnAxisMeasuredWhereItLandsTest");

  public Decl decl() {
    return DECL;
  }

  public Result run(Capture capture, Blackboard board) {
    Trace t = capture == null ? null : capture.trace();
    if (t == null || t.keyWrites().isEmpty())
      return Result.noData("the trace did not follow the keys: no write the keyboard reached");
    Map<Integer, List<KeyWrite>> steps = new TreeMap<>(), changes = new TreeMap<>();
    Map<Integer, Map<Integer, List<KeyWrite>>> byKey = new TreeMap<>();
    for (KeyWrite write : t.keyWrites()) {
      changes.computeIfAbsent(write.address(), a -> new ArrayList<>()).add(write);
      if (!write.self())
        continue;
      steps.computeIfAbsent(write.address(), a -> new ArrayList<>()).add(write);
      if (write.onlyPressedKey() >= 0)
        byKey.computeIfAbsent(write.onlyPressedKey(), k -> new TreeMap<>())
            .computeIfAbsent(write.address(), a -> new ArrayList<>()).add(write);
    }
    List<Fact> facts = new ArrayList<>();
    Map<String, Object> data = new LinkedHashMap<>();
    StringBuilder report = new StringBuilder("===== MOVED BY KEYS =====\n");
    Map<Integer, Steering> steered = new TreeMap<>();
    byKey.forEach((key, cells) -> {
      cells.forEach((cell, writes) -> {
        int stride = stride(steps.get(cell)), stores = writes.stream().mapToInt(KeyWrite::hops).min().orElse(0);
        TreeSet<Integer> told = new TreeSet<>();
        writes.forEach(w -> told.add(residue(w, stride)));
        Steering through = steered.computeIfAbsent(cell, c -> steering(steps.get(c), stride, changes));
        int way = through == null ? mostly(writes, stride) : through.wayOf(key, changes);
        boolean oneWay = way != 0;
        long against = way == 0 ? 0 : writes.stream().filter(w -> Integer.signum(residue(w, stride)) == -way).count();
        if (way != 0)
          told.removeIf(step -> Integer.signum(step) != way);
        String said = (oneWay ? "moved" : "affected") + " by " + Keys.name(key) + ": " + told + " in " + writes.size()
            + " writes" + (against > 0 ? " (" + against + " the other way)" : "") + ", " + stores + " stores away" + (stride > 4 ? ", stride " + stride : "")
            + (through != null && way != 0 ? String.format(", through %04X & %02X decided at %04X", through.cell, through.mask, through.decision) : "");
        int width = writes.get(0).width();
        Proof proof = Proof.proven(said).with("key", Keys.name(key)).with("steps", List.copyOf(told))
            .with("writes", writes.size()).with("against", against).with("stores", stores).with("stride", stride);
        facts.add(Fact.of(7, DECL.name(), oneWay ? "moved_by_key" : "affected_by_key", Keys.name(key) + "@" + cell, cell,
            cell + width - 1, through != null && way != 0 ? proof.with("through", through.cell).with("decision", through.decision) : proof));
        data.put(Keys.name(key) + "@" + cell, said);
        report.append(String.format("  %-14s %04X  %s%n", Keys.name(key), cell, said));
      });
    });
    Set<Integer> movedOneWay = new TreeSet<>();
    facts.stream().filter(f -> f.type().equals("moved_by_key")).forEach(f -> movedOneWay.add(f.lo()));
    positions(steps, byKey, t.screenReaches(), t.landed(), movedOneWay, facts, report);
    packed(t, byKey, facts, report);
    return Result.of(facts, data, report.toString());
  }

  /**
   * WHERE THE PLAYER IS, from both sides: a cell some key moved by its own value that the address of what is
   * drawn depends on. By the bits it reaches: the column is the X, the rows (line, row and third) the Y. A cell
   * that reaches both is the X when another one, moved by a key that does not move it, reaches the rows alone at
   * the same drawing site, and both axes otherwise. A copy is no candidate, for it is moved by nothing of its own;
   * two cells sharing an axis and a drawing site that one key alone moves cannot be told apart as the root of it,
   * and are reported as ambiguous. A cell left on both axes whose writes along one of them are at least
   * {@link #MOSTLY} times those along the other is that axis alone: the few are a real but minor dependence
   * (a ramp under Willy lifting the drawn row as X goes), not what the cell is.
   *
   * <p>A cell some key moved one way that reaches the screen with no axis of its address -only as squares, brought by a
   * copy with another layout- takes the axis of the line where what the copy brought lands ({@link LandedLine}): the column
   * is the X, the row the Y, and its drawing sites are the instructions it arrives at. What the address says is never
   * overruled: the line only completes what the address does not tell. A copy, moved by nothing of its own, is no candidate.
   * A cell with an axis of its address that lands along that same axis has it confirmed by the screen, which
   * {@link PlayerByKeys} weighs. Its drawing sites join the others before the roots are told: a cell measured at the instructions of a copy shares
   * them with every other cell that copy brings on the same axis, and a position by its address drawn there too, moved by
   * the same key, turns ambiguous with it.
   */
  private static void positions(Map<Integer, List<KeyWrite>> steps, Map<Integer, Map<Integer, List<KeyWrite>>> byKey,
                                List<ScreenReach> reaches, List<Landed> landed, Set<Integer> movedOneWay, List<Fact> facts,
                                StringBuilder report) {
    Map<Integer, Integer> owner = new HashMap<>();
    steps.forEach((cell, writes) -> IntStream.range(0, writes.get(0).width()).forEach(i -> owner.put(cell + i & 0xFFFF, cell)));
    Map<Integer, Set<Integer>> columnAt = new TreeMap<>(), rowsAt = new TreeMap<>();
    Map<Integer, Long> columnWrites = new HashMap<>(), rowWrites = new HashMap<>();
    for (ScreenReach r : reaches)
      if (!r.attributes()) {
        r.horizontal().stream().filter(owner::containsKey).map(owner::get).distinct().forEach(c -> columnWrites.merge(c, r.writes(), Long::sum));
        r.vertical().stream().filter(owner::containsKey).map(owner::get).distinct().forEach(c -> rowWrites.merge(c, r.writes(), Long::sum));
        r.horizontal().stream().filter(owner::containsKey).forEach(b -> columnAt.computeIfAbsent(r.pc(), p -> new TreeSet<>()).add(owner.get(b)));
        r.vertical().stream().filter(owner::containsKey).forEach(b -> rowsAt.computeIfAbsent(r.pc(), p -> new TreeSet<>()).add(owner.get(b)));
      }
    Map<Integer, Set<Integer>> movers = new HashMap<>();
    byKey.forEach((key, cells) -> cells.keySet().forEach(cell -> movers.computeIfAbsent(cell, c -> new TreeSet<>()).add(key)));
    Map<Integer, Set<String>> axes = new TreeMap<>();
    Map<Integer, Set<Integer>> sites = new HashMap<>();
    java.util.stream.Stream.concat(columnAt.keySet().stream(), rowsAt.keySet().stream()).distinct().forEach(pc -> {
      Set<Integer> column = columnAt.getOrDefault(pc, Set.of()), rows = rowsAt.getOrDefault(pc, Set.of());
      Set<Integer> rowsAlone = new TreeSet<>(rows);
      rowsAlone.removeAll(column);
      java.util.stream.Stream.concat(column.stream(), rows.stream()).distinct().forEach(cell -> {
        if (column.contains(cell))
          axes.computeIfAbsent(cell, c -> new TreeSet<>()).add("x");
        Set<Integer> mine = movers.getOrDefault(cell, Set.of());
        boolean partnered = rowsAlone.stream().anyMatch(other -> !mine.containsAll(movers.getOrDefault(other, Set.of())));
        if (rows.contains(cell) && (!column.contains(cell) || !partnered))
          axes.computeIfAbsent(cell, c -> new TreeSet<>()).add("y");
        sites.computeIfAbsent(cell, c -> new TreeSet<>()).add(pc);
      });
    });
    axes.forEach((cell, of) -> {
      if (of.size() == 2) {
        long column = columnWrites.getOrDefault(cell, 0L), rows = rowWrites.getOrDefault(cell, 0L);
        if (column >= MOSTLY * rows)
          of.remove("y");
        else if (rows >= MOSTLY * column)
          of.remove("x");
      }
    });
    Map<Integer, String> measured = new TreeMap<>();
    Map<Integer, Set<Integer>> arrivals = new TreeMap<>();
    for (ScreenReach r : reaches)
      if (!r.attributes())
        r.squares().stream().filter(owner::containsKey).map(owner::get).filter(movedOneWay::contains)
            .forEach(c -> arrivals.computeIfAbsent(c, k -> new TreeSet<>()).add(r.pc()));
    Map<Integer, String> confirmed = new TreeMap<>();
    arrivals.forEach((cell, at) -> {
      Fact column = LandedLine.of(cell, landed, false), row = LandedLine.of(cell, landed, true);
      if (axes.containsKey(cell)) { // the axis of its address stands: the line only confirms it, when it is the same
        String same = (column != null && axes.get(cell).contains("x") ? "screen_column " : "") + (row != null && axes.get(cell).contains("y") ? "screen_row" : "");
        if (!same.isBlank())
          confirmed.put(cell, same.trim());
        return;
      }
      if (column == null && row == null)
        return;
      if (column != null)
        axes.computeIfAbsent(cell, c -> new TreeSet<>()).add("x");
      if (row != null)
        axes.computeIfAbsent(cell, c -> new TreeSet<>()).add("y");
      measured.put(cell, column != null && row != null ? "screen_column screen_row" : column != null ? "screen_column" : "screen_row");
      sites.put(cell, at);
    });
    axes.forEach((cell, of) -> {
      String type = "position_" + String.join("", of);
      List<String> keys = byKey.entrySet().stream().filter(e -> e.getValue().containsKey(cell)).map(e -> Keys.name(e.getKey())).toList();
      boolean shared = axes.entrySet().stream().anyMatch(o -> !o.getKey().equals(cell) && !Collections.disjoint(o.getValue(), of)
          && !Collections.disjoint(sites.get(cell), sites.get(o.getKey()))
          && !Collections.disjoint(movers.getOrDefault(cell, Set.of()), movers.getOrDefault(o.getKey(), Set.of())));
      String said = type + " " + keys + " at " + sites.get(cell).size() + " drawing sites" + (shared ? ", root not told from another cell" : "")
          + (measured.containsKey(cell) ? ", the axis measured where it lands" : "");
      Proof proof = shared ? Proof.ambiguous(said) : Proof.proven(said);
      if (measured.containsKey(cell))
        proof = proof.with("landed", measured.get(cell));
      if (confirmed.containsKey(cell))
        proof = proof.with("confirmed", confirmed.get(cell));
      facts.add(Fact.of(7, DECL.name(), type, "position@" + cell, cell, cell + steps.get(cell).get(0).width() - 1,
          proof.with("keys", keys).with("sites", sites.get(cell).size()).with("root", shared ? "ambiguous" : "single")));
      report.append(String.format("  %-14s %04X  %s%n", type, cell, said));
    });
  }

  /**
   * THE POSITION KEPT TWICE: a cell that draws on both axes may be the two coordinates in one number, {@code width*Y + X}
   * and a constant, while the game keeps the X and the Y apart for everything but the drawing (Saboteur: 9C42 is
   * 30 times 9C40 plus 9C41). Nothing drawn depends on those two, so they are told by the sum: the cells the keys
   * move that add up to the drawn one every time the three were still, whoever moved them then. Two values of the Y
   * solve the width, so each must take a third for the sum to be proof of anything; and an X as wide as the row would
   * be no column of it. The drawn one need not draw by itself: it may choose a square of a map as wide as that row,
   * which says no axis, and then it is a position only when the sum is found. An X or a Y the drawing had already given
   * but not told from others is proven by the sum; one it gave on another axis is left as it was. Each drawn one has its
   * own X and Y: those of another character kept the same way (Saboteur: A3AE is 30 times A3B2 plus A3B3) put none in doubt.
   */
  private static void packed(Trace t, Map<Integer, Map<Integer, List<KeyWrite>>> byKey, List<Fact> facts, StringBuilder report) {
    Set<Integer> placed = new TreeSet<>(), moved = new TreeSet<>();
    facts.stream().filter(f -> f.type().startsWith("position_")).forEach(f -> placed.add(f.lo()));
    byKey.values().forEach(cells -> moved.addAll(cells.keySet()));
    Set<Integer> drawn = facts.stream().filter(f -> f.type().equals("position_xy")).map(Fact::lo).collect(java.util.stream.Collectors.toCollection(TreeSet::new));
    t.screenReaches().stream().filter(r -> !r.attributes()).flatMap(r -> r.squares().stream()).filter(moved::contains).forEach(drawn::add);
    if (drawn.isEmpty() || moved.size() < 2)
      return;
    List<Integer> both = List.copyOf(drawn);
    int[] cells = IntStream.concat(moved.stream().mapToInt(Integer::intValue), both.stream().flatMapToInt(c -> IntStream.of(c, c + 1 & 0xffff))).toArray();
    List<int[]> held = t.heldBy(cells);
    for (int d = 0; d < both.size(); d++) {
      Map<String, Map<Integer, String>> found = new TreeMap<>();
      int low = moved.size() + 1 + 2 * d, cell = both.get(d);
      Map<Integer, List<int[]>> alone = new HashMap<>(), paired = new HashMap<>();
      IntStream.rangeClosed(1, moved.size()).filter(i -> cells[i - 1] != cell && cells[i - 1] != (cell + 1 & 0xffff)).forEach(i -> alone.put(i, still(held, low, low + 1, i)));
      for (boolean word : new boolean[]{true, false}) {
        // the same sum is the same row and column: what is not the same whenever the drawn one is, is neither -but for an X
        // wider than the row, where one sum is two places: then each change of it must at least change the drawn one (see wide)
        int[] parts = alone.keySet().stream().mapToInt(Integer::intValue).sorted()
            .filter(i -> varies(alone.get(i), i) && (follows(alone.get(i), low, word, i) || changesWith(alone.get(i), low, word, i))).toArray();
        for (int y : parts)
          for (int x : parts) {
            if (x == y)
              continue;
            List<int[]> still = paired.computeIfAbsent(Math.min(x, y) * 0x10000 + Math.max(x, y), k -> still(held, low, low + 1, y, x));
            int width = follows(still, low, word, y) && follows(still, low, word, x) ? rowWidth(still, low, word, y, x) : wide(still, low, word, y, x);
            if (width == 0)
              continue;
            String said = String.format("%04X = %d*%04X + %04X and a constant, every time they were still", cell, width, cells[y - 1], cells[x - 1]);
            found.computeIfAbsent("position_x", k -> new TreeMap<>()).put(cells[x - 1], said);
            found.computeIfAbsent("position_y", k -> new TreeMap<>()).put(cells[y - 1], said);
            if (!placed.contains(cell))
              found.computeIfAbsent("position_xy", k -> new TreeMap<>()).put(cell, said);
          }
      }
      found.forEach((type, of) -> of.forEach((part, said) -> {
        boolean shared = of.size() > 1;
        if (placed.contains(part) && (shared || facts.stream().noneMatch(f -> f.lo() == part && f.type().equals(type) && !f.proof().holds())))
          return;
        List<String> keys = byKey.entrySet().stream().filter(e -> e.getValue().containsKey(part)).map(e -> Keys.name(e.getKey())).toList();
        facts.removeIf(f -> f.lo() == part && f.type().equals(type));
        facts.add(Fact.of(7, DECL.name(), type, "position@" + part, part, part,
            (shared ? Proof.ambiguous(said) : Proof.proven(said)).with("keys", keys).with("sites", 0).with("root", shared ? "ambiguous" : "single")));
        report.append(String.format("  %-14s %04X  %s%n", type, part, said));
      }));
    }
  }

  /**
   * what the cells at {@code of} held each time they were still: a change of theirs found changed again on the next frame may
   * have been halfway. Only their own changes count: a cell of another thing changing every frame does not keep them moving.
   */
  private static List<int[]> still(List<int[]> held, int... of) {
    List<int[]> changes = new ArrayList<>();
    for (int[] now : held)
      if (changes.isEmpty() || java.util.Arrays.stream(of).anyMatch(c -> changes.get(changes.size() - 1)[c] != now[c]))
        changes.add(now);
    return IntStream.range(0, changes.size()).filter(i -> i + 1 == changes.size() || changes.get(i + 1)[0] > changes.get(i)[0] + 1).mapToObj(changes::get).toList();
  }

  /** whether the drawn one changed every time the cell did. */
  private static boolean changesWith(List<int[]> held, int low, boolean word, int cell) {
    return IntStream.range(1, held.size()).allMatch(i -> held.get(i)[cell] == held.get(i - 1)[cell]
        || held.get(i)[low] != held.get(i - 1)[low] || word && held.get(i)[low + 1] != held.get(i - 1)[low + 1]);
  }

  /** whether the cell held more than two values. */
  private static boolean varies(List<int[]> held, int cell) {
    return held.stream().map(now -> now[cell]).distinct().limit(3).count() > 2;
  }

  /**
   * the width of the row when the parts do not each follow the drawn one because the X is wider than the row -one sum is
   * two places, as Saboteur 2's 0106 is 38,7 and 6,8- or because they had to be read going round; 0 otherwise. The sum
   * holding every time and no step crossing a row alone ({@link #rowWidth}) is then what proves them.
   */
  private static int wide(List<int[]> held, int low, boolean word, int y, int x) {
    int width = rowWidth(held, low, word, y, x, false);
    if (width != 0) {
      IntSummaryStatistics xs = held.stream().mapToInt(now -> now[x]).summaryStatistics();
      return xs.getMax() - xs.getMin() >= width ? width : 0;
    }
    return rowWidth(held, low, word, y, x, true);
  }

  /** whether the cell held one value, and more than two in all, for each value of the drawn one. */
  private static boolean follows(List<int[]> held, int low, boolean word, int cell) {
    Map<Integer, Integer> of = new HashMap<>();
    for (int[] now : held) {
      Integer before = of.putIfAbsent(now[low] + (word ? now[low + 1] << 8 : 0), now[cell]);
      if (before != null && before != now[cell])
        return false;
    }
    return new TreeSet<>(of.values()).size() > 2;
  }

  /**
   * the width of the row for which the word or byte at {@code low} is {@code width*y + x} and a constant in all of {@code held}, 0 when there is none.
   * As {@link ScreenAxis#going} and {@link OnScreenPairs} read a place, the parts are read as they are and, when that does not add
   * up, going round as bytes do: Saboteur 2's X of -1 is 255 and its word 32*Y + X goes below zero with it. Where nothing goes
   * round both readings are the same. The X may go wider than the row -Saboteur 2's goes -3..38 in rows of 32- but no step of
   * it may cross more than a row with the Y still: that would be a row the word does not show, an X that is no column of it.
   * Leaving the screen on one side and coming back on the other is a row exactly, and is a column.
   */
  private static int rowWidth(List<int[]> held, int low, boolean word, int y, int x) {
    int width = rowWidth(held, low, word, y, x, false);
    return width != 0 ? width : rowWidth(held, low, word, y, x, true);
  }

  private static int rowWidth(List<int[]> held, int low, boolean word, int y, int x, boolean round) {
    TreeSet<Integer> xs = new TreeSet<>(), ys = new TreeSet<>();
    int width = 0, across = 0;
    int[] first = held.get(0), before = first;
    for (int[] now : held) {
      if (now[y] == before[y])
        across = Math.max(across, Math.abs(read(now[x], round, 0x100) - read(before[x], round, 0x100)));
      before = now;
      int rows = read(now[y], round, 0x100) - read(first[y], round, 0x100);
      int sum = word ? now[low] + (now[low + 1] << 8) : now[low], sum0 = word ? first[low] + (first[low + 1] << 8) : first[low], span = word ? 0x10000 : 0x100;
      int rest = read(sum, round, span) - read(sum0, round, span) - (read(now[x], round, 0x100) - read(first[x], round, 0x100));
      if (width == 0 && rows != 0) {
        if (rest % rows != 0 || rest / rows < 2)
          return 0;
        width = rest / rows;
      }
      if (rest != width * rows)
        return 0;
      ys.add(read(now[y], round, 0x100));
      xs.add(read(now[x], round, 0x100));
    }
    return ys.size() > 2 && xs.size() > 2 && across <= width ? width : 0;
  }

  /** the value as kept, or going round below zero past the middle of its {@code span}. */
  private static int read(int value, boolean round, int span) {
    return round && value >= span / 2 ? value - span : value;
  }

  /**
   * the way at least {@link #MOSTLY} of every step of the cell went with the key, 0 when none did: the few
   * the other way are the speed the cell kept from before (Monty's AFDC), not the key's doing.
   */
  static int mostly(List<KeyWrite> writes, int stride) {
    long up = writes.stream().filter(w -> residue(w, stride) > 0).count(), down = writes.stream().filter(w -> residue(w, stride) < 0).count();
    return up >= MOSTLY * down && up > 0 ? 1 : down >= MOSTLY * up && down > 0 ? -1 : 0;
  }

  /** how many steps one way, for each the other way, make the cell move one way. */
  static final int MOSTLY = 4;

  /** the smallest power of two that leaves none of the cell's steps at zero nor halfway: 0 when none does. */
  static int stride(List<KeyWrite> writes) {
    int span = writes.get(0).width() == 2 ? 0x10000 : 0x100;
    for (int stride = 4; stride < span; stride <<= 1) {
      int s = stride;
      if (writes.stream().allMatch(w -> Math.floorMod(w.delta(), s) != 0 && Math.floorMod(w.delta(), s) != s / 2))
        return stride;
    }
    return 0;
  }

  static int residue(KeyWrite write, int stride) {
    if (stride == 0)
      return write.delta();
    int r = Math.floorMod(write.delta(), stride);
    return r > stride / 2 ? r - stride : r;
  }

  /** a decision open at every step of a cell whose tested bits tell the step's way: value -> way. */
  record Steering(int decision, int cell, int mask, Map<Integer, Integer> ways) {
    /** the way every change the key alone made to the bits leaves them on; 0 when there is none or not one. */
    int wayOf(int key, Map<Integer, List<KeyWrite>> changes) {
      TreeSet<Integer> found = new TreeSet<>();
      for (KeyWrite w : changes.getOrDefault(cell, List.of()))
        if (w.width() == 1 && w.onlyPressedKey() == key && (w.before() & mask) != (w.after() & mask))
          found.add(ways.getOrDefault(w.after() & mask, 0));
      return found.size() == 1 ? found.first() : 0;
    }
  }

  static Steering steering(List<KeyWrite> writes, int stride, Map<Integer, List<KeyWrite>> changes) {
    for (Decided candidate : writes.get(0).by()) {
      if (candidate.cell() < 0)
        continue;
      Map<Integer, Integer> ways = new TreeMap<>();
      boolean tells = true;
      for (KeyWrite w : writes) {
        Decided d = w.by().stream().filter(o -> o.pc() == candidate.pc() && o.cell() == candidate.cell()).findFirst().orElse(null);
        int way = Integer.signum(residue(w, stride));
        tells = d != null && ways.merge(d.value(), way, (a, b) -> a.equals(b) ? a : 0) != 0;
        if (!tells)
          break;
      }
      if (tells && ways.containsValue(1) && ways.containsValue(-1))
        return new Steering(candidate.pc(), candidate.cell(), candidate.mask(), ways);
    }
    return null;
  }
}
