package com.fpetrola.z80.method.techniques;

import com.fpetrola.z80.method.Blackboard;
import com.fpetrola.z80.method.Capture;
import com.fpetrola.z80.method.Decl;
import com.fpetrola.z80.method.Fact;
import com.fpetrola.z80.method.Flow;
import com.fpetrola.z80.method.Knob;
import com.fpetrola.z80.method.Proof;
import com.fpetrola.z80.method.Technique;
import com.fpetrola.z80.method.Trace;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * THE BYTES THE KEYBOARD IS COMPARED WITH (PLAN-ROLES A6). What the game reads from an input port is
 * the keyboard (or a joystick) by the hardware's definition; a byte of memory it compares that value
 * with -- a site that reads the byte and decides on it, reached by value from the port read -- is a key
 * code: the game keeps, there, which key it expects.
 */
public final class KeyData implements Technique {
  private static final Decl DECL = Decl.phase(7)
      .name("key data")
      .says("a byte the game compares with what it read from an input port is a key code: a site"
          + " that reads the byte and decides on it, reached by value from the port read")
      .witness("jsw", "the code-entry trick: in(BC) at 35775, masked, compared with mem[IX + 0] at"
          + " 35779 -- 34279, the only entry of the table the recording saw (the counter stayed 0)")
      .knob(Knob.of("phase7.keys.hops", 4,
              "a key row goes from the port to its compare through a mask and a complement at most"
                  + " (two hops in JSW's trick); four keeps the walk inside the reading of one row")
          .frozenIn("KeyDataTest"))
      .frozenIn("KeyDataTest");

  public Decl decl() {
    return DECL;
  }

  public Result run(Capture capture, Blackboard board) {
    Trace t = capture == null ? null : capture.trace();
    if (t == null)
      return Result.noData("no trace attached: the port reads and their compares live there");
    int hops = (int) DECL.knob("phase7.keys.hops").value();
    Map<Integer, Trace.Site> readsAt = new TreeMap<>();
    for (Trace.Site read : t.reads()) readsAt.put(read.pc(), read);

    Map<List<Integer>, List<String>> keys = new TreeMap<>((a, b) -> a.get(0).equals(b.get(0)) ? a.get(1) - b.get(1) : a.get(0) - b.get(0));
    for (int port : t.sites()) {
      if (!t.equationOf(port).contains("in(")) continue;
      for (int compare : Flow.forward(t).from(port).via("VAL").depth(hops)
          .collect(pc -> readsAt.containsKey(pc) && t.edgesOut(pc).stream().anyMatch(e -> e.roleIs("COND")))) {
        Trace.Site read = readsAt.get(compare);
        keys.computeIfAbsent(List.of(read.addrMin(), read.addrMax()), k -> new ArrayList<>()).add(port + "->" + compare);
      }
    }

    List<Fact> out = new ArrayList<>();
    Map<String, Object> data = new LinkedHashMap<>();
    StringBuilder report = new StringBuilder("===== KEY DATA =====\n");
    for (Map.Entry<List<Integer>, List<String>> each : keys.entrySet()) {
      int lo = each.getKey().get(0), hi = each.getKey().get(1);
      out.add(Fact.of(7, DECL.name(), "key_data", lo + ".." + hi, lo, hi,
          Proof.proven("compared with what an input port gave: " + String.join(", ", each.getValue())
                  + " (port read -> the compare that reads the byte)")
              .with("chains", each.getValue())));
      data.put(lo + ".." + hi, each.getValue());
      report.append(String.format("  %d..%d  %s%n", lo, hi, String.join(", ", each.getValue())));
    }
    return Result.of(out, data, out.isEmpty() ? report + "  no byte is compared with the keyboard on this trace\n" : report.toString());
  }
}
