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
import com.fpetrola.z80.method.Ranges;
import com.fpetrola.z80.method.Row;
import com.fpetrola.z80.method.Sites;
import com.fpetrola.z80.method.Technique;
import com.fpetrola.z80.method.Trace;

import java.util.*;

/**
 * THE SELECTOR AND ITS REBUILD: the variables that decide WHICH content the game builds
 * ("current room", "current level"), and the cluster of work each change of theirs triggers.
 * Everything from evidence alone - no address, stride or count is assumed:
 *
 * <ol>
 *   <li><b>the selector</b>: a single dynamic cell whose value feeds, through ADDR edges, the
 *       source address of a bulk copy such that {@code source = base + value*stride} fits the
 *       observed ranges. The copy pulls one record of a table indexed by the cell;</li>
 *   <li><b>the cluster</b>: every other bulk copy running at the same cadence - an integer
 *       multiple of the pinned copy's count, because k records expanded per rebuild show up as
 *       exactly k times the executions;</li>
 *   <li><b>the trigger nuance</b>: executions of the cluster against actual value CHANGES of
 *       the cell. A cluster that runs more often than the value changes also re-initialises on
 *       the same value - death, restart;</li>
 *   <li><b>the hand-off</b>: who READS the rebuilt regions afterwards, which is where to look
 *       next to recover each region's structure.</li>
 * </ol>
 *
 * <p>A second shape covers games that rebuild WITHOUT bulk copies: the selector's value builds
 * the address of reads over cold, static pointer tables, and the consumers redraw the zone
 * walking them. Dynamite Dan builds each room that way; Jet Set Willy copies templates instead.
 *
 * <p>Ported from {@code RebuildFinder} by copying the text and changing only where the data
 * comes from: every {@code db.} became a call on the {@link Trace} port. It is the largest of
 * the ports and the one that made the port grow last: {@code readAt} and {@code valueChangesOf}
 * -how many times a cell CHANGED, which is not how many times it was written-.
 */
public final class Rebuilds implements Technique {
  private static final Decl DECL = Decl.phase(4)
      .name("selectores y reconstrucciones")
      .says("a dynamic cell whose value builds the SOURCE address of a bulk copy -source ="
          + " base + value*stride- is a SELECTOR: it picks WHICH content gets built, and"
          + " whatever runs at its same cadence is the cluster that gets rebuilt")
      .witness("dd", "over the Dynamite Dan trace it finds cell 25250 with 84 changes and 82"
          + " distinct values, rebuilding by DRAWING over an indexed table")
      .caution("the cadence is compared by INTEGER MULTIPLE of the pinned copy's executions: k"
          + " records expanded per rebuild show up as exactly k times the executions, and"
          + " asking for exact equality would lose every cluster of more than one record")
      .caution("VALUE changes are not the same as writes: a cluster that runs more often than"
          + " the cell changes also re-initialises on the same value, which is a death or a"
          + " restart")
      .frozenIn("RebuildsTest");

  public Decl decl() {
    return DECL;
  }

  public Result run(Capture capture, Blackboard board) {
    Trace trace = capture.trace();
    if (trace == null)
      return Result.noData("this run has no trace attached: the selector is followed through"
          + " the ADDR edges and the bulk copies, which the other pipeline produces");
    Finder finder = new Finder(trace);
    List<Map<String, Object>> copying = finder.analyze(), drawing = finder.analyzeDrawing();
    return Result.of(asFacts(copying, drawing), data(copying, drawing),
        finder.report(copying, drawing));
  }

  private List<Fact> asFacts(List<Map<String, Object>> copying,
                             List<Map<String, Object>> drawing) {
    List<Fact> out = new ArrayList<>();
    for (List<Map<String, Object>> group : List.of(copying, drawing))
      for (Map<String, Object> f : group) {
        @SuppressWarnings("unchecked")
        Map<String, Object> selector = (Map<String, Object>) f.get("selector");
        int cell = (int) selector.get("cell");
        out.add(Fact.of(4, DECL.name(), "selector", "mem[" + cell + "]", cell, cell,
            Proof.proven(String.valueOf(f.get("note")))));
      }
    return out;
  }

  public Map<String, Object> data(List<Map<String, Object>> copying,
                                  List<Map<String, Object>> drawing) {
    Map<String, Object> out = new LinkedHashMap<>();
    out.put("selectores_por_copia", copying.size());
    out.put("selectores_por_dibujo", drawing.size());
    out.put("reconstrucciones", copying);
    out.put("reconstrucciones_por_dibujo", drawing);
    return out;
  }

  /** the computation, over the trace. The body is the old class, copied. */
  public static final class Finder {
    private final Trace trace;

    public Finder(Trace trace) {
      this.trace = trace;
    }


    /** a bulk copy whose source address is computed from a selector cell. */
    private record Pinned(int cell, Trace.Bulk bulk, int readSite, int stride, int base) {
    }

    /** all selector-driven rebuilds as data, ready for the JSON export. */
    public List<Map<String, Object>> analyze() {
      List<Pinned> pinned = new ArrayList<>();
      for (Trace.Bulk b : trace.bulks())
        pinned.addAll(pinSelector(b));

      // group by selector cell; one finding per cell
      Map<Integer, List<Pinned>> byCell = new TreeMap<>();
      for (Pinned p : pinned)
        byCell.computeIfAbsent(p.cell(), k -> new ArrayList<>()).add(p);

      List<Map<String, Object>> out = new ArrayList<>();
      for (Map.Entry<Integer, List<Pinned>> e : byCell.entrySet())
        out.add(describe(e.getKey(), e.getValue()));
      return out;
    }

    /**
     * selector candidates for one bulk copy: walk the copy's ADDR dependencies back to
     * single-cell dynamic reads and keep those whose value RANGE explains the copy's
     * source range as {@code base + value*stride}.
     */
    private List<Pinned> pinSelector(Trace.Bulk b) {
      List<Pinned> out = new ArrayList<>();
      int srcSpan = b.srcMax() - b.srcMin();
      if (srcSpan <= 0)
        return out; // fixed source: nothing selects it
      // A RECONSTRUCTION REBUILDS THE SAME WINDOW. If the destination travels too, the copy
      // stamps successive records and nothing is being rebuilt -- the same condition
      // PrototypeTable refuses by name for the opposite shape. Without it this fitted
      // base + value*stride over generic ROM copies whose destination envelope covered
      // [1..23942] on Abu Simbel, which is almost the whole memory
      if (b.dstMin() != b.dstMax())
        return out;
      Set<Integer> seen = new HashSet<>();
      ArrayDeque<Integer> queue = new ArrayDeque<>();
      for (Trace.Edge e : trace.edgesIn(b.pc()))
        if (e.src() != 0 && e.role() != null && e.role().contains("ADDR") && seen.add(e.src()))
          queue.add(e.src());
      for (int depth = 0; depth < 4 && !queue.isEmpty(); depth++) {
        int n = queue.size();
        for (int i = 0; i < n; i++) {
          int pc = queue.poll();
          Trace.Site r = trace.readAt(pc);
          if (r != null && r.addrMin() == r.addrMax() && isMutableCell(r.addrMin())) {
            int span = r.valMax() - r.valMin();
            if (span > 0) {
              int stride = Math.round((float) srcSpan / span);
              boolean fits = stride >= 2 && Math.abs(srcSpan - stride * span) <= stride / 4;
              double cadence = (double) b.count() / r.count();
              // AND A BASE THAT IS NOT AN ADDRESS IS NOT A TABLE. The fit puts record zero at
              // srcMin - valMin*stride, which goes below zero as soon as the cell does not
              // start near it, and the last record has to end inside the 64K as well. Abu
              // Simbel published `source = -44442 + selector*633`: a record zero living before
              // byte zero says the cell is not indexing this copy at all
              int base = b.srcMin() - r.valMin() * stride;
              long top = (long) base + (long) r.valMax() * stride + Math.max(1, b.lenMax()) - 1;
              if (fits && cadence >= 0.2 && cadence <= 5.0 && base >= 0 && top <= 0xffff)
                out.add(new Pinned(r.addrMin(), b, pc, stride, base));
            }
          }
          for (Trace.Edge e : trace.edgesIn(pc))
            if (e.src() != 0 && seen.add(e.src()))
              queue.add(e.src());
        }
      }
      return out;
    }

    /** a cell some small-range write site rewrites (wide clears do not count as writers). */
    private boolean isMutableCell(int addr) {
      for (Trace.Site w : Sites.writes(trace).covering(addr).spanAtMost(4))
        return true;
      return false;
    }

    // ---------- rebuild by DRAWING: selector -> cold static tables, no copies ----------

    /**
     * Selectors that rebuild by DRAWING: the cell's value builds the ADDRESS of reads over
     * cold static tables (pointers/layouts consulted only when the content changes — a
     * per-frame lookup table would be hot), and the consumers walk them to redraw. Cells
     * already pinned to a bulk copy are excluded: this is the fallback shape.
     */
    public List<Map<String, Object>> analyzeDrawing() {
      Set<Integer> pinnedCells = new HashSet<>();
      for (Trace.Bulk b : trace.bulks())
        for (Pinned p : pinSelector(b))
          pinnedCells.add(p.cell());

      // cell -> (table read-site pc -> its stat)
      Map<Integer, Map<Integer, Trace.Site>> tablesByCell = new TreeMap<>();
      for (Trace.Site t : trace.reads()) {
        int size = t.addrMax() - t.addrMin() + 1;
        if (size < 8 || size > 4096)
          continue;
        if (t.count() > 16L * size)
          continue; // hot per-frame lookup (screen row tables), not rebuild data
        if (isMutableRange(t.addrMin(), t.addrMax()))
          continue; // rebuilt/state zones do not count as source tables
        Integer cell = selectorFeedingAddress(t.pc());
        if (cell == null || pinnedCells.contains(cell))
          continue;
        tablesByCell.computeIfAbsent(cell, k -> new TreeMap<>()).put(t.pc(), t);
      }

      List<Map<String, Object>> out = new ArrayList<>();
      for (Map.Entry<Integer, Map<Integer, Trace.Site>> e : tablesByCell.entrySet()) {
        Map<Integer, Trace.Site> tables = e.getValue();
        if (tables.size() < 2)
          continue; // one casual lookup is not a rebuild cluster
        int cell = e.getKey();
        Map<String, Object> f = new LinkedHashMap<>();
        f.put("kind", "rebuild_by_drawing");
        Map<String, Object> selector = new LinkedHashMap<>();
        selector.put("cell", cell);
        long[] changes = cellChanges(cell);
        if (changes[0] > 0) {
          selector.put("value_changes", changes[0]);
          selector.put("distinct_values", changes[1]);
        }
        selector.put("written_by", writersOf(cell));
        f.put("selector", selector);
        List<Object> tableRows = new ArrayList<>();
        List<int[]> walkRanges = new ArrayList<>();
        for (Trace.Site t : tables.values()) {
          Map<String, Object> tm = new LinkedHashMap<>();
          tm.put("read_site", t.pc());
          tm.put("routine", trace.routineOf(t.pc()));
          tm.put("times", t.count());
          tm.put("table_range", List.of(t.addrMin(), t.addrMax()));
          tableRows.add(tm);
          walkRanges.addAll(walkZonesFrom(t.pc()));
        }
        f.put("indexed_tables", tableRows);
        List<int[]> walks = Ranges.merge(walkRanges, 64);
        if (!walks.isEmpty())
          f.put("walked_data", walks.stream().map(r -> List.of(r[0], r[1])).toList());
        f.put("note", "rebuild by drawing: no bulk copies — the selector indexes static tables"
            + " and the consumers redraw walking them");
        out.add(f);
      }
      return out;
    }

    /** wide loader sweeps and one-shot decompression do not make a table mutable. */
    private boolean isMutableRange(int lo, int hi) {
      for (Trace.Site w : Sites.writes(trace).touching(lo, hi).spanAtMost(64))
        return true;
      for (Trace.Bulk b : trace.bulks())
        if (b.count() > 2 && b.dstMax() + Math.max(0, b.lenMax() - 1) >= lo && b.dstMin() <= hi)
          return true;
      return false;
    }

    /**
     * The single-cell mutable read whose value builds this site's ADDRESS (first hop
     * restricted to ADDR edges, then any), or null: the selector candidate for the table.
     * The chain is deeper than the copy case (register shuffles across calls: A=mem[cell],
     * B=A, ..., HL=add16), so it walks up to 8 hops.
     */
    private Integer selectorFeedingAddress(int tableSite) {
      Set<Integer> seen = new HashSet<>();
      ArrayDeque<Integer> queue = new ArrayDeque<>();
      for (Trace.Edge e : trace.edgesIn(tableSite))
        if (e.src() != 0 && e.role() != null && e.role().contains("ADDR") && seen.add(e.src()))
          queue.add(e.src());
      for (int depth = 0; depth < 8 && !queue.isEmpty(); depth++) {
        int n = queue.size();
        for (int i = 0; i < n; i++) {
          int pc = queue.poll();
          Trace.Site r = trace.readAt(pc);
          if (r != null && r.addrMin() == r.addrMax() && isMutableCell(r.addrMin())
              && r.valMax() > r.valMin())
            return r.addrMin();
          for (Trace.Edge e : trace.edgesIn(pc))
            if (e.src() != 0 && seen.add(e.src()))
              queue.add(e.src());
        }
      }
      return null;
    }

    /** larger read ranges fed (within 2 hops) by the table read: the layout data it points at. */
    private List<int[]> walkZonesFrom(int tableSite) {
      List<int[]> out = new ArrayList<>();
      Set<Integer> seen = new HashSet<>();
      ArrayDeque<Integer> queue = new ArrayDeque<>();
      queue.add(tableSite);
      for (int depth = 0; depth < 2 && !queue.isEmpty(); depth++) {
        int n = queue.size();
        for (int i = 0; i < n; i++) {
          int pc = queue.poll();
          for (Trace.Edge e : trace.edgesOut(pc))
            if (seen.add(e.dst())) {
              Trace.Site r = trace.readAt(e.dst());
              if (r != null && r.addrMax() - r.addrMin() + 1 >= 256)
                out.add(new int[]{r.addrMin(), r.addrMax()});
              queue.add(e.dst());
            }
        }
      }
      return out;
    }

    private Map<String, Object> describe(int cell, List<Pinned> copies) {
      copies.sort(Comparator.comparingLong(p -> -p.bulk().count()));
      Pinned main = copies.get(0);
      long mainCount = main.bulk().count();

      Map<String, Object> f = new LinkedHashMap<>();
      Trace.Site sel = trace.readAt(main.readSite());
      Map<String, Object> selector = new LinkedHashMap<>();
      selector.put("cell", cell);
      selector.put("values", List.of(sel.valMin(), sel.valMax()));
      long[] changes = cellChanges(cell);
      if (changes[0] > 0) {
        selector.put("value_changes", changes[0]);
        selector.put("distinct_values", changes[1]);
      }
      selector.put("written_by", writersOf(cell));
      f.put("selector", selector);

      List<Object> mainCopies = new ArrayList<>();
      for (Pinned p : copies) {
        Trace.Bulk b = p.bulk();
        int records = (b.srcMax() - b.srcMin()) / p.stride() + 1;
        Map<String, Object> c = new LinkedHashMap<>();
        c.put("site", b.pc());
        c.put("routine", trace.routineOf(b.pc()));
        c.put("times", b.count());
        c.put("formula", "source = " + p.base() + " + selector*" + p.stride());
        c.put("indexed_table", Row.of(
            "base", p.base(), "record_bytes", p.stride(), "used_records", records,
            "range", List.of(b.srcMin(), b.srcMax() + Math.max(0, b.lenMax() - 1))));
        c.put("destination", List.of(b.dstMin(), b.dstMax() + Math.max(0, b.lenMax() - 1)));
        mainCopies.add(c);
      }
      f.put("copies_indexed_by_selector", mainCopies);

      if (changes[0] > 0 && mainCount > changes[0] * 3 / 2)
        f.put("trigger_note", "the rebuild ran x" + mainCount + " but the selector changed value "
            + changes[0] + " times: it also re-runs without a value change (death/restart)");

      // the rest of the cluster: bulk copies running an integer multiple of the main cadence
      Set<Integer> pinnedPcs = new HashSet<>();
      for (Pinned p : copies)
        pinnedPcs.add(p.bulk().pc());
      List<Object> cluster = new ArrayList<>();
      List<int[]> regiones = new ArrayList<>();
      for (Pinned p : copies)
        regiones.add(new int[]{p.bulk().dstMin(), p.bulk().dstMax() + Math.max(0, p.bulk().lenMax() - 1)});
      for (Trace.Bulk b : trace.bulks()) {
        if (pinnedPcs.contains(b.pc()))
          continue;
        long k = Math.round((double) b.count() / mainCount);
        if (k < 1 || k > 16 || Math.abs(b.count() - k * mainCount) > k * mainCount / 10)
          continue;
        Map<String, Object> c = new LinkedHashMap<>();
        c.put("site", b.pc());
        c.put("routine", trace.routineOf(b.pc()));
        c.put("times", b.count());
        c.put("per_rebuild", k);
        c.put("source", List.of(b.srcMin(), b.srcMax() + Math.max(0, b.lenMax() - 1)));
        c.put("destination", List.of(b.dstMin(), b.dstMax() + Math.max(0, b.lenMax() - 1)));
        // the LDIR fill idiom: source = destination - 1 propagates one byte over the block
        if (b.srcMin() + 1 == b.dstMin() && b.srcMax() < b.dstMax() + b.lenMax())
          c.put("note", "fill with one value (source = destination-1: propagates one byte)");
        cluster.add(c);
        regiones.add(new int[]{b.dstMin(), b.dstMax() + Math.max(0, b.lenMax() - 1)});
      }
      if (!cluster.isEmpty())
        f.put("same_cadence_copies", cluster);

      List<int[]> merged = Ranges.merge(regiones, 16);
      f.put("rebuilt_regions", merged.stream()
          .map(r -> List.of(r[0], r[1])).toList());

      // hand-off: who consumes each rebuilt region afterwards (where structure recovery goes next)
      Map<String, Object> readers = new LinkedHashMap<>();
      for (int[] r : merged)
        readers.put("[" + r[0] + ".." + r[1] + "]", readersOf(r[0], r[1], pinnedPcs));
      f.put("destination_read_by", readers);
      return f;
    }

    /** small-range write sites covering the cell: who changes the selector, with what values. */
    private List<Object> writersOf(int cell) {
      List<Object> out = new ArrayList<>();
      trace.writes().stream()
          .filter(w -> w.addrMin() <= cell && cell <= w.addrMax() && w.addrMax() - w.addrMin() <= 4)
          .sorted(Comparator.comparingLong(w -> -w.count()))
          .limit(8)
          .forEach(w -> out.add(Row.of(
              "site", w.pc(), "routine", trace.routineOf(w.pc()),
              "times", w.count(), "values", List.of(w.valMin(), w.valMax()))));
      return out;
    }

    /** routines reading [lo..hi], heaviest first. */
    private List<Object> readersOf(int lo, int hi, Set<Integer> exclude) {
      Map<String, long[]> byRoutine = new TreeMap<>(); // routine -> {reads, sites}
      for (Trace.Site r : Sites.reads(trace).touching(lo, hi)) {
        if (exclude.contains(r.pc()))
          continue;
        long[] acc = byRoutine.computeIfAbsent(trace.routineOf(r.pc()), k -> new long[2]);
        acc[0] += r.count();
        acc[1]++;
      }
      return byRoutine.entrySet().stream()
          .sorted((a, b2) -> Long.compare(b2.getValue()[0], a.getValue()[0]))
          .limit(6)
          .map(e -> (Object) Row.of("routine", e.getKey(),
              "reads", e.getValue()[0], "sites", e.getValue()[1]))
          .toList();
    }

    /** value changes of the cell over the whole replay, from the per-frame track log. */
    private long[] cellChanges(int cell) {
        return trace.valueChangesOf(cell);
      }

    // ---------- text rendering ----------
    @SuppressWarnings("unchecked")
    public String report(List<Map<String, Object>> all, List<Map<String, Object>> drawing) {
      StringBuilder sb = new StringBuilder();
      if (all.isEmpty() && drawing.isEmpty()) {
        line(sb, "no selectors detected (no bulk copy or indexed-table read depends on a dynamic cell)");
        return sb.toString();
      }
      for (Map<String, Object> f : drawing) {
        Map<String, Object> sel = (Map<String, Object>) f.get("selector");
        sb.append(String.format("%n===== SELECTOR mem[%d]  (rebuild by DRAWING)%s =====%n",
            (int) sel.get("cell"),
            sel.containsKey("value_changes")
                ? "  (" + sel.get("value_changes") + " changes, "
                + sel.get("distinct_values") + " distinct values)" : ""));
        for (Object wo : (List<Object>) sel.get("written_by")) {
          Map<String, Object> w = (Map<String, Object>) wo;
          List<Integer> wv = (List<Integer>) w.get("values");
          sb.append(String.format("  written by %s @%s x%s val[%d..%d]%n",
              w.get("routine"), w.get("site"), w.get("times"), wv.get(0), wv.get(1)));
        }
        for (Object to : (List<Object>) f.get("indexed_tables")) {
          Map<String, Object> t = (Map<String, Object>) to;
          List<Integer> tr = (List<Integer>) t.get("table_range");
          sb.append(String.format("  INDEXED TABLE [%d..%d] read @%s (%s) x%s%n",
              tr.get(0), tr.get(1), t.get("read_site"), t.get("routine"), t.get("times")));
        }
        if (f.containsKey("walked_data"))
          line(sb, "  walked data zones: " + f.get("walked_data"));
        line(sb, "  " + f.get("note"));
      }
      for (Map<String, Object> f : all) {
        Map<String, Object> sel = (Map<String, Object>) f.get("selector");
        List<Integer> vals = (List<Integer>) sel.get("values");
        sb.append(String.format("%n===== SELECTOR mem[%d]  val[%d..%d]%s =====%n",
            (int) sel.get("cell"), vals.get(0), vals.get(1),
            sel.containsKey("value_changes")
                ? "  (" + sel.get("value_changes") + " changes, "
                + sel.get("distinct_values") + " distinct values)" : ""));
        for (Object wo : (List<Object>) sel.get("written_by")) {
          Map<String, Object> w = (Map<String, Object>) wo;
          List<Integer> wv = (List<Integer>) w.get("values");
          sb.append(String.format("  written by %s @%s x%s val[%d..%d]%n",
              w.get("routine"), w.get("site"), w.get("times"), wv.get(0), wv.get(1)));
        }
        for (Object co : (List<Object>) f.get("copies_indexed_by_selector")) {
          Map<String, Object> c = (Map<String, Object>) co;
          Map<String, Object> t = (Map<String, Object>) c.get("indexed_table");
          List<Integer> dst = (List<Integer>) c.get("destination");
          sb.append(String.format("  COPY @%s (%s) x%s: %s  — table of %s records of %s bytes -> destination [%d..%d]%n",
              c.get("site"), c.get("routine"), c.get("times"), c.get("formula"),
              t.get("used_records"), t.get("record_bytes"), dst.get(0), dst.get(1)));
        }
        if (f.containsKey("trigger_note"))
          line(sb, "  NOTE: " + f.get("trigger_note"));
        if (f.containsKey("same_cadence_copies")) {
          line(sb, "  same cadence (part of the rebuild):");
          for (Object co : (List<Object>) f.get("same_cadence_copies")) {
            Map<String, Object> c = (Map<String, Object>) co;
            List<Integer> src = (List<Integer>) c.get("source"), dst = (List<Integer>) c.get("destination");
            sb.append(String.format("    @%s (%s) x%s (%sx per rebuild): [%d..%d] -> [%d..%d]%s%n",
                c.get("site"), c.get("routine"), c.get("times"), c.get("per_rebuild"),
                src.get(0), src.get(1), dst.get(0), dst.get(1),
                c.containsKey("note") ? "  <- " + c.get("note") : ""));
          }
        }
        line(sb, "  rebuilt regions: " + f.get("rebuilt_regions"));
        for (Map.Entry<String, Object> le : ((Map<String, Object>) f.get("destination_read_by")).entrySet()) {
          line(sb, "  " + le.getKey() + " read afterwards by:");
          for (Object ro : (List<Object>) le.getValue()) {
            Map<String, Object> r = (Map<String, Object>) ro;
            sb.append(String.format("    %s (x%s reads, %s sites)%n",
                r.get("routine"), r.get("reads"), r.get("sites")));
          }
        }
      }
      return sb.toString();
    }

    /** appends a line that is already built: an equation or a percentage carries %. */
    private static void line(StringBuilder sb, String text) {
      sb.append(text).append(String.format("%n"));
    }
  }
}
