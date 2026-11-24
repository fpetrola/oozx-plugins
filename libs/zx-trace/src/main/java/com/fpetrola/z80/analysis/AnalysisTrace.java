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

import com.fpetrola.z80.method.Trace;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableSet;
import java.util.TreeSet;

/**
 * THE ADAPTER of the trace pipeline: {@link AnalysisDB} seen as a {@link Trace}, the only place
 * where the trace's maps and the vocabulary of the method meet. It answers from memory alone: what
 * a trace kept on file adds -its images, the per-frame cells- is added by whoever reads the file.
 */
public class AnalysisTrace implements Trace {
  protected final AnalysisDB db;
  private final NavigableSet<Integer> sites;

  public AnalysisTrace(AnalysisDB db) {
    this.db = db;
    this.sites = new TreeSet<>(db.method.keySet());
  }

  /**
   * Every read site, in the order the store has them. It is NOT sorted here on purpose:
   * whoever needs PROGRAM ORDER says so -the dispatch and the mixing detectors do- and whoever
   * sorts by address afterwards depends on the previous order for its ties. Sorting here by pc
   * moved one line of the region report, which is how this was noticed.
   */
  public List<Site> reads() {
    return db.reads.values().stream().map(AnalysisTrace::site).toList();
  }

  /** when each site lived, merged over reads and writes: pc -> {first_frame, last_frame}. */
  public Map<Integer, int[]> frames() {
    Map<Integer, int[]> out = new HashMap<>();
    for (var stats : List.of(db.reads, db.writes))
      for (AnalysisDB.Stat s : stats.values())
        out.merge(s.pc(), new int[]{s.firstFrame(), s.lastFrame()},
            (a, b) -> new int[]{Math.min(a[0], b[0]), Math.max(a[1], b[1])});
    return out;
  }

  /** the true shape of each spanning site: "pc:kind" -> disjoint [lo,hi] intervals. */
  public Map<String, List<int[]>> intervals() {
    return db.intervals;
  }

  /** the C1 evidence: per (site, live CALL pc) traffic rows. */
  public List<long[]> callerRows() {
    return db.siteCallers;
  }

  /** per-caller disjoint intervals, keyed pc:kind:caller. */
  public Map<String, List<int[]>> callerIntervals() {
    return db.callerIntervals;
  }

  /** the cfg's backward edges: {src, dst, count} with dst < src. */
  public List<long[]> backwardEdges() {
    List<long[]> out = new java.util.ArrayList<>();
    for (var byPc : db.cfgOut.entrySet())
      for (AnalysisDB.Edge e : byPc.getValue())
        if (e.dst() < e.src())
          out.add(new long[]{e.src(), e.dst(), e.count()});
    out.sort(Comparator.comparingLong(a -> a[0]));
    return out;
  }

  public Site writeAt(int pc) {
    return site(db.writes.get(pc));
  }

  public Site readAt(int pc) {
    return site(db.reads.get(pc));
  }

  @Override
  public Sample readSample(int pc) {
    List<int[]> pairs = db.readSamples.get(pc);
    return pairs == null ? null : new Sample(pc, pairs, db.sampleSaturated.contains(pc));
  }

  @Override
  public Sample writeSample(int pc) {
    List<int[]> pairs = db.writeSamples.get(pc);
    return pairs == null ? null : new Sample(pc, pairs, db.sampleSaturated.contains(pc));
  }

  @Override
  public BulkSample bulkSample(int pc) {
    List<int[]> src = db.bulkSamples.get(pc);
    return src == null ? null : new BulkSample(pc, src, db.bulkSaturated.contains(pc));
  }

  public List<Site> writes() {
    return db.writes.values().stream().map(AnalysisTrace::site).toList();
  }

  public List<Edge> edgesIn(int pc) {
    return db.edgesIn.getOrDefault(pc, List.of()).stream().map(AnalysisTrace::edge).toList();
  }

  public String equationOf(int pc) {
    return db.equation.getOrDefault(pc, "");
  }

  public List<Bulk> bulks() {
    return db.bulks.values().stream()
        .map(b -> new Bulk(b.pc(), b.count(), b.srcMin(), b.srcMax(), b.dstMin(), b.dstMax(),
            b.lenMin(), b.lenMax(), b.lastFrame()))
        .toList();
  }

  public List<Integer> branchSites() {
    return List.copyOf(db.branchSites);
  }

  public List<Integer> ioSites() {
    return List.copyOf(db.ioSites);
  }

  private static Site site(AnalysisDB.Stat s) {
    return s == null ? null : new Site(s.pc(), s.addrMin(), s.addrMax(), s.count(), s.valMin(),
        s.valMax());
  }

  private static Edge edge(AnalysisDB.Edge e) {
    return new Edge(e.src(), e.dst(), e.role(), e.count(), e.label());
  }

  public List<Edge> edgesOut(int pc) {
    return db.edgesOut.getOrDefault(pc, List.of()).stream().map(AnalysisTrace::edge).toList();
  }

  public List<Edge> cfgOut(int pc) {
    return db.cfgOut.getOrDefault(pc, List.of()).stream().map(AnalysisTrace::edge).toList();
  }

  public List<Edge> cfgIn(int pc) {
    return db.cfgIn.getOrDefault(pc, List.of()).stream().map(AnalysisTrace::edge).toList();
  }

  public String routineOf(int pc) {
    return db.nameOf(pc);
  }

  public NavigableSet<Integer> sites() {
    return sites;
  }

  public Integer compareValue(int pc) {
    return db.compares.get(pc);
  }

  public Range targetRange(int pc) {
    return db.targetRange(pc);
  }
}
