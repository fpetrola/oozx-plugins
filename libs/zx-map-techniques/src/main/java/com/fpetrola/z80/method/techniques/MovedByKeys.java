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
import com.fpetrola.z80.method.Trace.ScreenReach;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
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
          + " is the X, the rows of it the Y, and both a cell that reaches the two with no other on the rows alone")
      .witness("jsw", "the keys of the left move 85D3, the pointer of Willy, by -1 through the state 85D0,"
          + " those of the right by +1")
      .frozenIn("MovedByKeysTest");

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
    positions(steps, byKey, t.screenReaches(), facts, report);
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
   */
  private static void positions(Map<Integer, List<KeyWrite>> steps, Map<Integer, Map<Integer, List<KeyWrite>>> byKey,
                                List<ScreenReach> reaches, List<Fact> facts, StringBuilder report) {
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
    axes.forEach((cell, of) -> {
      String type = "position_" + String.join("", of);
      List<String> keys = byKey.entrySet().stream().filter(e -> e.getValue().containsKey(cell)).map(e -> Keys.name(e.getKey())).toList();
      boolean shared = axes.entrySet().stream().anyMatch(o -> !o.getKey().equals(cell) && !Collections.disjoint(o.getValue(), of)
          && !Collections.disjoint(sites.get(cell), sites.get(o.getKey()))
          && !Collections.disjoint(movers.getOrDefault(cell, Set.of()), movers.getOrDefault(o.getKey(), Set.of())));
      String said = type + " " + keys + " at " + sites.get(cell).size() + " drawing sites" + (shared ? ", root not told from another cell" : "");
      Proof proof = shared ? Proof.ambiguous(said) : Proof.proven(said);
      facts.add(Fact.of(7, DECL.name(), type, "position@" + cell, cell, cell + steps.get(cell).get(0).width() - 1,
          proof.with("keys", keys).with("sites", sites.get(cell).size()).with("root", shared ? "ambiguous" : "single")));
      report.append(String.format("  %-14s %04X  %s%n", type, cell, said));
    });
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
