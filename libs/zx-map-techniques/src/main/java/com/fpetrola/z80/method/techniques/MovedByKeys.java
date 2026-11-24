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
 * fall after walking off an edge-, and a cell every one of whose writes went the same way is MOVED
 * that way; one write the other way, and it is only AFFECTED, which is what a jump does to a height.
 */
public final class MovedByKeys implements Technique {
  /** the keyboard's half rows in the order their port bits select them, and Kempston's five. */
  private static final String[] KEYS = {"CAPS", "Z", "X", "C", "V", "A", "S", "D", "F", "G", "Q", "W", "E", "R", "T",
      "1", "2", "3", "4", "5", "0", "9", "8", "7", "6", "P", "O", "I", "U", "Y", "ENTER", "L", "K", "J", "H",
      "SPACE", "SYM", "M", "N", "B", "KEMPSTON RIGHT", "KEMPSTON LEFT", "KEMPSTON DOWN", "KEMPSTON UP", "KEMPSTON FIRE"};

  private static final Decl DECL = Decl.phase(7)
      .name("moved by keys")
      .says("a cell every write of which, with one key alone pressed, went from its own value the same way"
          + " is moved by that key; of the cells a key reaches, those through the fewest stores")
      .witness("jsw", "the keys of the left move 85D3, the pointer of Willy, by -1, those of the right by +1")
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
    Map<Integer, Map<Integer, List<KeyWrite>>> byKey = new TreeMap<>();
    for (KeyWrite write : t.keyWrites())
      if (write.self() && write.delta() != 0 && write.onlyPressedKey() >= 0)
        byKey.computeIfAbsent(write.onlyPressedKey(), k -> new TreeMap<>())
            .computeIfAbsent(write.address(), a -> new ArrayList<>()).add(write);
    List<Fact> facts = new ArrayList<>();
    Map<String, Object> data = new LinkedHashMap<>();
    StringBuilder report = new StringBuilder("===== MOVED BY KEYS =====\n");
    byKey.forEach((key, cells) -> {
      int fewest = cells.values().stream().flatMap(List::stream).mapToInt(KeyWrite::hops).min().orElse(0);
      cells.forEach((cell, writes) -> {
        if (writes.stream().mapToInt(KeyWrite::hops).min().orElse(0) > fewest)
          return;
        TreeSet<Integer> steps = new TreeSet<>();
        writes.forEach(w -> steps.add(w.delta()));
        boolean oneWay = steps.first() > 0 || steps.last() < 0;
        String said = (oneWay ? "moved" : "affected") + " by " + keyName(key) + ": " + steps + " in " + writes.size()
            + " writes, " + fewest + " stores away";
        int width = writes.get(0).width();
        facts.add(Fact.of(7, DECL.name(), oneWay ? "moved_by_key" : "affected_by_key", keyName(key) + "@" + cell, cell,
            cell + width - 1, Proof.proven(said).with("key", keyName(key)).with("steps", List.copyOf(steps))
                .with("writes", writes.size()).with("stores", fewest)));
        data.put(keyName(key) + "@" + cell, said);
        report.append(String.format("  %-14s %04X  %s%n", keyName(key), cell, said));
      });
    });
    return Result.of(facts, data, report.toString());
  }
}
