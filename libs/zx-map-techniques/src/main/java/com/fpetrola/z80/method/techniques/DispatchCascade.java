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

import com.fpetrola.z80.method.Addr;
import com.fpetrola.z80.method.Blackboard;
import com.fpetrola.z80.method.Branch;
import com.fpetrola.z80.method.Capture;
import com.fpetrola.z80.method.Decl;
import com.fpetrola.z80.method.Fact;
import com.fpetrola.z80.method.Flow;
import com.fpetrola.z80.method.Knob;
import com.fpetrola.z80.method.Proof;
import com.fpetrola.z80.method.Technique;
import com.fpetrola.z80.method.Trace;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * CASCADE DISPATCH: a cell whose value decides between several destinations through a run of
 * comparisons, which is how games of the era dispatch when they do not use a jump table. JSW
 * sorts its guardians like that: {@code LD A,(entity) / AND 7 / CP 1 / JR Z,horizontal / CP 2 /
 * JR Z,vertical / ...}.
 *
 * <p><b>The chain has three links and none of them is adjacency</b>. The trace does not record
 * "this read decides this jump": it records the journey of the datum, and on a Z80 the datum
 * goes through the accumulator and the flags before reaching the jump. What has to be followed
 * is {@code read --VAL(A)--> compare --COND(F)--> branch --cfg--> destination}. The compare is
 * the ORIGIN of the COND edge, so its pc is directly the key into the compares table and the
 * value comes out exact, without guessing distances.
 *
 * <p><b>The depth is measured, not chosen</b>: between the read and the compare there may be a
 * normalisation -JSW does {@code AND 3} before comparing the type- but no more. At depth 2 cell
 * 33024 of JSW returns exactly {@code {255, 1, 2, 3, 4}}, word for word what the oracle
 * declares. At depth 3 the values 96 and 160 creep in, which are POSITION checks computed from
 * the same byte: there the value is no longer the cell's.
 *
 * <p>This is the first technique that reads the TRACE instead of the semantic capture, and it
 * asks for it the same way any other asks for a column: if the run has no trace attached, it
 * answers {@code noData} and the engine reports that.
 */
public final class DispatchCascade implements Technique {
  private static final Decl DECL = Decl.phase(5)
      .name("cascade dispatches")
      .says("a cell whose value decides between several destinations through a run of"
          + " comparisons is a dispatch: it follows read -> compare -> branch -> destination,"
          + " and the value comes from the CP that ORIGINATES the COND edge")
      .witness("dd", "19 deciding cells; on JSW there are 18 and all 18 land on a named entry"
          + " of the oracle's memory map, without a single decorative cell")
      .knob(Knob.of("phase5.dispatch.minimum.exits", 3,
              "fewer than three destinations is not a dispatch: it is an if")
          .frozenIn("PortedDispatchTest"))
      .knob(Knob.of("phase5.dispatch.sweep.maximum", 256,
              "wider than this is not a record field being walked but a memory sweep: a record"
                  + " is not 4K wide, and without the cutoff a memset passes as a field")
          .frozenIn("PortedDispatchTest"))
      .knob(Knob.of("phase5.dispatch.value.depth", 2,
              "how many VAL steps there can be between the read and the compare: one for the"
                  + " normalisation -a mask, a shift- and another for the compare itself. With"
                  + " 3, POSITION checks computed from the same byte sneak in")
          .frozenIn("PortedDispatchTest"))
      .caution("it groups by the CELL read and not by the site: a cascade reads the same cell"
          + " once and compares it many times, and two read sites of the same cell are the"
          + " same dispatch seen twice")
      .caution("it depends on COVERAGE: over the 3,000-frame JSW trace this detector returns"
          + " ZERO, because the guardian dispatch does not happen on the title screen. Over"
          + " the whole RZX it returns 18 cells")
      .frozenIn("PortedDispatchTest");

  /** a cell that decides, with the branches consulting it and the destinations reached. */
  public record Dispatch(int cell, List<Integer> branches, List<Integer> destinations,
                         long times, String routine, Map<Integer, Integer> valueToDestination) {
    public int exits() {
      return destinations.size();
    }

    /** how many exits carry the value that fires them, and not just their address. */
    public int withValue() {
      return valueToDestination.size();
    }
  }

  public Decl decl() {
    return DECL;
  }

  public Result run(Capture capture, Blackboard board) {
    Trace trace = capture.trace();
    if (trace == null)
      return Result.noData("this run has no trace attached: the dispatch is read from the"
          + " COND edges, which the other pipeline produces");
    List<Dispatch> dispatches = analyze(trace);
    return Result.of(asFacts(dispatches), data(dispatches), report(dispatches));
  }

  /**
   * The compares this read can see: the sites reachable through VAL edges without leaving the
   * routine and without exceeding the value depth, that have at least one outgoing COND edge.
   * The read site itself counts at depth zero, because there are compares that read memory in
   * one go -{@code BIT 7,(IX+0)}- and there the read IS the compare.
   */
  private static List<Integer> comparesSeenBy(Trace trace, int read, int depth) {
    return Flow.forward(trace).from(read).via("VAL").withinRoutine().depth(depth)
        .collect(pc -> trace.edgesOut(pc).stream().anyMatch(e -> e.roleIs("COND")));
  }

  public List<Dispatch> analyze(Trace trace) {
    int minimumExits = (int) DECL.knob("phase5.dispatch.minimum.exits").value();
    int sweepMaximum = (int) DECL.knob("phase5.dispatch.sweep.maximum").value();
    int depth = (int) DECL.knob("phase5.dispatch.value.depth").value();

    Map<Integer, Set<Integer>> branchesPerCell = new TreeMap<>();
    Map<Integer, Long> timesPerCell = new TreeMap<>();
    Map<Integer, String> routinePerCell = new TreeMap<>();
    Map<Integer, Map<Integer, Integer>> valuesPerCell = new TreeMap<>();
    // in program order and not in a HashMap's: the routine reported and the destination a
    // repeated value wins come from the FIRST site that saw it, and that has to be the same on
    // every run
    for (Trace.Site r : trace.reads().stream()
        .sorted(Comparator.comparingInt(Trace.Site::pc)).toList()) {
      // a VARIABLE (a cell) or a FIELD of a record being walked. The second case is the one
      // that motivated all this and was excluded: the guardian type of JSW is read from
      // 33024 + k*8, a different address per entity, so the read is a sweep. The field's
      // identity is its FIRST address, the same on every pass.
      if (r.span() > sweepMaximum)
        continue;
      for (int compare : comparesSeenBy(trace, r.pc(), depth)) {
        Integer value = trace.compareValue(compare);
        for (Trace.Edge e : trace.edgesOut(compare)) {
          if (!e.roleIs("COND"))
            continue;
          branchesPerCell.computeIfAbsent(r.addrMin(), k -> new TreeSet<>()).add(e.dst());
          timesPerCell.merge(r.addrMin(), e.count(), Long::sum);
          routinePerCell.putIfAbsent(r.addrMin(), trace.routineOf(r.pc()));
          Integer destination = Branch.of(trace, e.dst()).taken();
          if (value != null && destination != null)
            valuesPerCell.computeIfAbsent(r.addrMin(), k -> new TreeMap<>())
                .putIfAbsent(value, destination);
        }
      }
    }

    List<Dispatch> out = new ArrayList<>();
    branchesPerCell.forEach((cell, branches) -> {
      Set<Integer> destinations = new TreeSet<>();
      for (int b : branches) {
        Integer destination = Branch.of(trace, b).taken();
        if (destination != null)
          destinations.add(destination);
      }
      if (destinations.size() >= minimumExits)
        out.add(new Dispatch(cell, new ArrayList<>(branches), new ArrayList<>(destinations),
            timesPerCell.getOrDefault(cell, 0L), routinePerCell.getOrDefault(cell, "?"),
            valuesPerCell.getOrDefault(cell, Map.of())));
    });
    out.sort(Comparator.comparingLong(Dispatch::times).reversed());
    return out;
  }

  private List<Fact> asFacts(List<Dispatch> dispatches) {
    List<Fact> out = new ArrayList<>();
    for (Dispatch d : dispatches)
      out.add(Fact.of(5, DECL.name(), "deciding_cell", "cell " + d.cell(), d.cell(),
          d.cell(), Proof.proven(d.exits() + " destinations through " + d.branches().size()
                  + " branches, " + d.times() + " times, at " + d.routine())
              .with("exits", d.exits()).with("with_value", d.withValue())
              // the STATES travel with the cell: which value sends it where is what phase 7
              // turns into a state machine, and reading it back off the trace would mean the
              // fact says less than the technique knew
              .with("states", d.valueToDestination())));
    return out;
  }

  public Map<String, Object> data(List<Dispatch> d) {
    Map<String, Object> out = new LinkedHashMap<>();
    out.put("dispatches", d.size());
    out.put("cells", d.stream().limit(20).map(x -> {
      Map<String, Object> row = new LinkedHashMap<>();
      row.put("cell", x.cell());
      row.put("exits", x.exits());
      row.put("branches", x.branches().size());
      row.put("times", x.times());
      row.put("routine", x.routine());
      row.put("value_to_destination", x.valueToDestination());
      return row;
    }).toList());
    return out;
  }

  /** the same text with the same formats: this port's regression point. */
  public String report(List<Dispatch> d) {
    StringBuilder sb = new StringBuilder();
    sb.append(String.format("=== Cascade dispatches (" + d.size()
        + " deciding cells) ===%n"));
    sb.append(String.format("  the value comes from the CP that ORIGINATES the COND edge, following"
        + " read -> compare -> branch -> destination.%n"));
    for (Dispatch x : d.stream().limit(20).toList()) {
      sb.append(String.format("  cell %5d  %2d exits  %2d branches  x%-8d %s%n",
          x.cell(), x.exits(), x.branches().size(), x.times(), x.routine()));
      x.valueToDestination().forEach((v, destination) ->
          sb.append(String.format("      value %-4d -> %s%n", v,
              Addr.of(destination))));
    }
    return sb.toString();
  }
}
