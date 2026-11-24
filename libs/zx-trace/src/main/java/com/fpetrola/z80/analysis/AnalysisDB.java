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

import java.util.*;

/**
 * F4: the trace in memory, filled by the producer (or by whoever reads one back from a file), and
 * the primitives the analyzers are built on (equations per site, stats, data-flow adjacency, cfg,
 * bulk copies).
 */
public class AnalysisDB implements Rows {

  public record Stat(int pc, String op, long count, int addrMin, int addrMax, int addrAnd, int addrOr,
                     int valMin, int valMax, int valAnd, int valOr, int firstFrame, int lastFrame) {
  }

  public record Bulk(int pc, long count, int srcMin, int srcMax, int dstMin, int dstMax, int lenMin, int lenMax,
                     int firstFrame, int lastFrame) {
    /** the last address this copy can have touched. */
    public int dstEnd() {
      return dstMax + Math.max(0, lenMax - 1);
    }
  }

  public record Edge(int src, int dst, String ch, String role, long count) {
    /** "H:ADDR" / "MEM:VAL" / "F" (channel without static role). */
    public String label() {
      return ch == null ? "" : role == null ? ch : ch + ":" + role;
    }
  }

  public final Map<Integer, String> equation = new HashMap<>();     // pc -> INSTR/BRANCH stmt
  public final Map<Integer, String> method = new HashMap<>();
  public final Map<Integer, String> kindOf = new HashMap<>();       // pc -> BRANCH if branch site
  public final Map<Integer, Stat> writes = new HashMap<>();
  public final Map<Integer, Stat> reads = new HashMap<>();
  public final Map<Integer, Bulk> bulks = new HashMap<>();
  public final Map<Integer, List<Edge>> edgesIn = new HashMap<>();  // dst -> incoming
  public final Map<Integer, List<Edge>> edgesOut = new HashMap<>(); // src -> outgoing
  public final Map<Integer, List<Edge>> cfgOut = new HashMap<>();
  /** dst -> incoming CONTROL flow. The inverse index, built once: who can jump to this pc. */
  public final Map<Integer, List<Edge>> cfgIn = new HashMap<>();
  public final Set<Integer> ioSites = new HashSet<>();
  public final Set<Integer> branchSites = new HashSet<>();
  /** "pc:op" -> the site's disjoint intervals; only multi-interval sites have rows. */
  public final Map<String, List<int[]>> intervals = new HashMap<>();
  /** the C1 evidence: per (site, live CALL pc) traffic — {pc, write?1:0, caller, count, lo, hi}. */
  public final List<long[]> siteCallers = new ArrayList<>();
  /** "pc:op:caller" -> per-caller disjoint intervals, when the shape stays split. */
  public final Map<String, List<int[]>> callerIntervals = new HashMap<>();
  /**
   * pc -> the distinct {address, value, hits} triples that READ site saw.
   *
   * <p>{@code addrMin/addrMax} and {@code valMin/valMax} are two aggregates over DIFFERENT
   * populations, so crossing them ("the address span is the stride times the value span")
   * is true by accident and false by accident. These are the pairs as they happened, and
   * they are what lets a rule say "this site walked 128 entries of 2 bytes".
   */
  public final Map<Integer, List<int[]>> readSamples = new HashMap<>();
  /** las muestras de ESCRITURA, que la tabla siempre tuvo y nadie cargaba: sin ellas no hay
   *  forma de probar que un sitio de escritura toca siempre el mismo campo de un registro. */
  public final Map<Integer, List<int[]>> writeSamples = new HashMap<>();
  /** the read sites whose sample hit its cap: it is PARTIAL, so a rule must refuse on it. */
  public final Set<Integer> sampleSaturated = new HashSet<>();
  /** the distinct SOURCE addresses of each bulk copy: the step min/max cannot report. */
  public final Map<Integer, List<int[]>> bulkSamples = new HashMap<>();
  public final Set<Integer> bulkSaturated = new HashSet<>();

  /** the constant each CP compared against, when it was always the same one. */
  public final Map<Integer, Integer> compares = new HashMap<>();
  /** the normalised equation of a site (varN inlined), which wins over its raw statement. */
  private final Map<Integer, String> normalised = new HashMap<>();
  /** which tables this one keeps. */
  private final java.util.function.Predicate<String> keeps;

  /** filled in memory as the rows arrive, keeping every table. */
  public AnalysisDB() {
    this(table -> true);
  }

  /** filled in memory as the rows arrive, keeping only those tables. */
  public AnalysisDB(Set<String> tables) {
    this(tables::contains);
  }

  private AnalysisDB(java.util.function.Predicate<String> keeps) {
    this.keeps = keeps;
  }

  @Override
  public void site(int pc, String routine, int line, String kind, String index, String value, String statement,
                   String normalisedEquation) {
    if (!keeps.test("sites"))
      return;
    method.putIfAbsent(pc, routine);
    if ("INSTR".equals(kind) || "BRANCH".equals(kind)) {
      equation.put(pc, statement);
      if ("BRANCH".equals(kind))
        kindOf.put(pc, kind);
    }
    if (normalisedEquation != null)
      normalised.put(pc, normalisedEquation);
  }

  /** the roles only matter to who resolves each edge's role, which the producer already did. */
  @Override
  public void siteRole(int pc, String channel, String role) {
  }

  @Override
  public void stat(Stat s) {
    if (keeps.test("site_stats"))
      ("W".equals(s.op) ? writes : reads).put(s.pc, s);
  }

  @Override
  public void bulk(Bulk b) {
    if (keeps.test("bulk_stats"))
      bulks.put(b.pc, b);
  }

  @Override
  public void edge(Edge e) {
    if (!keeps.test("edges"))
      return;
    edgesIn.computeIfAbsent(e.dst, k -> new ArrayList<>()).add(e);
    edgesOut.computeIfAbsent(e.src, k -> new ArrayList<>()).add(e);
  }

  @Override
  public void jump(int src, int dst, long count) {
    if (!keeps.test("cfg"))
      return;
    Edge e = new Edge(src, dst, null, null, count);
    cfgOut.computeIfAbsent(src, k -> new ArrayList<>()).add(e);
    cfgIn.computeIfAbsent(dst, k -> new ArrayList<>()).add(e);
  }

  @Override
  public void flags(int pc, boolean readsFlags, boolean io) {
    if (!keeps.test("flags"))
      return;
    if (io)
      ioSites.add(pc);
    if (readsFlags)
      branchSites.add(pc);
  }

  @Override
  public void interval(int pc, String op, int lo, int hi) {
    if (keeps.test("site_intervals"))
      intervals.computeIfAbsent(pc + ":" + op, k -> new ArrayList<>()).add(new int[]{lo, hi});
  }

  @Override
  public void caller(int pc, String op, int caller, long count, int addrMin, int addrMax) {
    if (keeps.test("site_callers"))
      siteCallers.add(new long[]{pc, "W".equals(op) ? 1 : 0, caller, count, addrMin, addrMax});
  }

  @Override
  public void callerInterval(int pc, String op, int caller, int lo, int hi) {
    if (keeps.test("site_caller_intervals"))
      callerIntervals.computeIfAbsent(pc + ":" + op + ":" + caller, k -> new ArrayList<>()).add(new int[]{lo, hi});
  }

  @Override
  public void sample(int pc, String op, int address, int value, int hits, boolean saturated) {
    if (!keeps.test("site_samples"))
      return;
    ("W".equals(op) ? writeSamples : readSamples).computeIfAbsent(pc, k -> new ArrayList<>())
        .add(new int[]{address, value, hits});
    if (saturated)
      sampleSaturated.add(pc);
  }

  @Override
  public void bulkSample(int pc, int source, int hits, boolean saturated) {
    if (!keeps.test("bulk_samples"))
      return;
    bulkSamples.computeIfAbsent(pc, k -> new ArrayList<>()).add(new int[]{source, hits});
    if (saturated)
      bulkSaturated.add(pc);
  }

  @Override
  public void targetRange(int pc, String register, int min, int max, long count) {
    if (!keeps.test("target_range"))
      return;
    targetRegisters.put(pc, register);
    targetRanges.put(pc, new long[]{min, max, count});
  }

  /** -1: the site compared against more than one constant, and which one cannot be said. */
  @Override
  public void compare(int pc, int value, long count) {
    if (keeps.test("compares") && value >= 0)
      compares.put(pc, value);
  }

  @Override
  public void done() {
    equation.putAll(normalised);
    edgesIn.values().forEach(l -> l.sort(Comparator.comparingLong((Edge e) -> -e.count)));
    edgesOut.values().forEach(l -> l.sort(Comparator.comparingLong((Edge e) -> -e.count)));
  }

  private final Map<Integer, long[]> targetRanges = new HashMap<>();
  private final Map<Integer, String> targetRegisters = new HashMap<>();

  /** the range the instruction's target took at {@code pc}, or null when it was never seen. */
  public com.fpetrola.z80.method.Trace.Range targetRange(int pc) {
    long[] r = targetRanges.get(pc);
    return r == null ? null : new com.fpetrola.z80.method.Trace.Range(
        targetRegisters.get(pc), (int) r[0], (int) r[1], r[2]);
  }

  /** the routine label owning {@code pc}, or "?" when the site has none. */
  public String nameOf(int pc) {
    return method.getOrDefault(pc, "?");
  }

  public String describe(int pc) {
    if (pc == 0)
      return "INIT (dato original del snapshot)";
    StringBuilder sb = new StringBuilder(String.valueOf(pc));
    if (method.containsKey(pc))
      sb.append(" [").append(method.get(pc)).append(']');
    Stat w = writes.get(pc), r = reads.get(pc);
    if (w != null)
      sb.append(" W:addr[").append(w.addrMin).append("..").append(w.addrMax)
          .append("] val[").append(w.valMin).append("..").append(w.valMax).append(']');
    if (r != null)
      sb.append(" R:addr[").append(r.addrMin).append("..").append(r.addrMax)
          .append("] val[").append(r.valMin).append("..").append(r.valMax).append(']');
    Bulk b = bulks.get(pc);
    if (b != null)
      sb.append(" BULK:[").append(b.srcMin).append("..").append(b.srcMax).append("]->[")
          .append(b.dstMin).append("..").append(b.dstMax).append("] len[")
          .append(b.lenMin).append("..").append(b.lenMax).append(']');
    if (ioSites.contains(pc))
      sb.append(" [IO/input]");
    String eq = equation.get(pc);
    if (eq != null)
      sb.append("\n      eq: ").append(eq.length() > 100 ? eq.substring(0, 100) + "..." : eq);
    return sb.toString();
  }

  /** write-sites whose address range intersects [lo..hi]. */
  public List<Stat> writersIntersecting(int lo, int hi) {
    return writes.values().stream()
        .filter(s -> s.addrMax >= lo && s.addrMin <= hi)
        .sorted(Comparator.comparingLong((Stat s) -> -s.count))
        .toList();
  }
}
