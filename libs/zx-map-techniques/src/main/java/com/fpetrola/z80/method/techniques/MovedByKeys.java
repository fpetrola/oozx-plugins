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
import com.fpetrola.z80.method.Proof;
import com.fpetrola.z80.method.Technique;
import com.fpetrola.z80.method.Trace;
import com.fpetrola.z80.method.Trace.Decided;
import com.fpetrola.z80.method.Trace.KeyWrite;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * WHAT EACH KEY MOVES, followed and not watched: of the writes the keys reached, those that took a
 * cell from its own value to another while one key alone was pressed. For each key, the cells it
 * reaches through the fewest stores are the ones it moves -what is further is a consequence, like a
 * fall after walking off an edge-. A step is told modulo the cell's stride, the smallest power of
 * two that leaves no step of it at zero: on a screen pointer, a row (32) is the other coordinate and
 * what remains is the key's. A cell every step of which went the same way is MOVED that way.
 *
 * <p>When a state steers the cell -a decision open at every write of it whose tested bits tell its
 * way (in JSW, bit 0 of 85D0 picks -1 or +1)- the state says: a key every change of which to those
 * bits leaves them on one way moves the cell that way, and a key that never changes them does not
 * move it. Writes where the state kept its bits -the air, where the table does not turn- are not the
 * key's doing. Otherwise the cell is only AFFECTED, which is what a jump does to a height.
 */
public final class MovedByKeys implements Technique {
  /** the keyboard's half rows in the order their port bits select them, and Kempston's five. */
  private static final String[] KEYS = {"CAPS", "Z", "X", "C", "V", "A", "S", "D", "F", "G", "Q", "W", "E", "R", "T",
      "1", "2", "3", "4", "5", "0", "9", "8", "7", "6", "P", "O", "I", "U", "Y", "ENTER", "L", "K", "J", "H",
      "SPACE", "SYM", "M", "N", "B", "KEMPSTON RIGHT", "KEMPSTON LEFT", "KEMPSTON DOWN", "KEMPSTON UP", "KEMPSTON FIRE"};

  private static final Decl DECL = Decl.phase(7)
      .name("moved by keys")
      .says("a cell every step of which, with one key alone pressed and told modulo its stride, went the same"
          + " way is moved by that key; or the way of which a state's bits decide, and every change the key"
          + " makes to them points one way; of the cells a key reaches, those through the fewest stores")
      .witness("jsw", "the keys of the left move 85D3, the pointer of Willy, by -1 through the state 85D0,"
          + " those of the right by +1")
      .frozenIn("MovedByKeysTest");

  public static String keyName(int key) {
    return key >= 0 && key < KEYS.length ? KEYS[key] : "?" + key;
  }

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
      int fewest = cells.values().stream().flatMap(List::stream).mapToInt(KeyWrite::hops).min().orElse(0);
      cells.forEach((cell, writes) -> {
        if (writes.stream().mapToInt(KeyWrite::hops).min().orElse(0) > fewest)
          return;
        int stride = stride(steps.get(cell));
        TreeSet<Integer> told = new TreeSet<>();
        writes.forEach(w -> told.add(residue(w, stride)));
        Steering through = steered.computeIfAbsent(cell, c -> steering(steps.get(c), stride, changes));
        int way = through == null ? 0 : through.wayOf(key, changes);
        boolean oneWay = through == null ? told.first() > 0 || told.last() < 0 : way != 0;
        if (way != 0)
          told.removeIf(step -> Integer.signum(step) != way);
        String said = (oneWay ? "moved" : "affected") + " by " + keyName(key) + ": " + told + " in " + writes.size()
            + " writes, " + fewest + " stores away" + (stride > 4 ? ", stride " + stride : "")
            + (way != 0 ? String.format(", through %04X & %02X decided at %04X", through.cell, through.mask, through.decision) : "");
        int width = writes.get(0).width();
        Proof proof = Proof.proven(said).with("key", keyName(key)).with("steps", List.copyOf(told))
            .with("writes", writes.size()).with("stores", fewest).with("stride", stride);
        facts.add(Fact.of(7, DECL.name(), oneWay ? "moved_by_key" : "affected_by_key", keyName(key) + "@" + cell, cell,
            cell + width - 1, way != 0 ? proof.with("through", through.cell).with("decision", through.decision) : proof));
        data.put(keyName(key) + "@" + cell, said);
        report.append(String.format("  %-14s %04X  %s%n", keyName(key), cell, said));
      });
    });
    return Result.of(facts, data, report.toString());
  }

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
