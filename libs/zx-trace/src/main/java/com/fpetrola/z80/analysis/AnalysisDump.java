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

import com.fpetrola.z80.opcodeinfo.Channels;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * F3 (doc/arquitectura/cadena/ANALISIS-POR-ECUACIONES.md, section 5): the Tracer aggregates plus the
 * static equation table (sites.json), as rows: into an {@link AnalysisDB}, or into whatever keeps
 * them (a file) for the analysis layer.
 */
public class AnalysisDump {
  /** the site table, one flat object per line, as the producer wrote it. */
  private final List<String> sitesJson;

  public AnalysisDump(List<String> sitesJson) {
    this.sitesJson = sitesJson;
  }

  /** the aggregates and the site table, in the order the file has always been written. */
  public void into(Rows into) throws Exception {
    Map<Integer, Map<String, String>> roles = loadSites(into, sitesJson);
    dumpStats(into);
    dumpSamples(into);
    dumpIntervals(into);
    dumpCallers(into);
    dumpBulks(into);
    dumpEdges(into, roles);
    dumpCfg(into);
    dumpFlags(into);
    dumpCompares(into);
    dumpTargetRange(into);
    into.done();
  }

  /**
   * Los intervalos disjuntos de un sitio, derivados de sus bits de pagina. Extremos
   * recortados por el min/max observado (la pagina redondea, la observacion no). Un solo
   * intervalo = el envolvente que site_stats ya publica: no se escribe fila.
   */
  private static void addIntervals(Rows into, int site, String op, long[] pages,
                                   int addrMin, int addrMax) {
    java.util.List<int[]> runs = runsOf(
        new long[]{pages[site << 2], pages[(site << 2) | 1], pages[(site << 2) | 2],
            pages[(site << 2) | 3]}, addrMin, addrMax);
    if (runs == null)
      return;
    for (int[] run : runs)
      into.interval(site, op, run[0], run[1]);
  }

  /** the disjoint page runs of one 256-bit map, min/max-clipped; null when fewer than two. */
  private static java.util.List<int[]> runsOf(long[] pages4, int addrMin, int addrMax) {
    java.util.List<int[]> runs = new java.util.ArrayList<>();
    int runStart = -1;
    for (int page = 0; page < 256; page++) {
      boolean touched = (pages4[page >> 6] & (1L << (page & 63))) != 0;
      if (touched && runStart < 0)
        runStart = page;
      if (!touched && runStart >= 0) {
        runs.add(new int[]{runStart << 8, (page << 8) - 1});
        runStart = -1;
      }
    }
    if (runStart >= 0)
      runs.add(new int[]{runStart << 8, 0xFFFF});
    if (runs.size() < 2)
      return null;
    runs.get(0)[0] = Math.max(runs.get(0)[0], addrMin);
    runs.get(runs.size() - 1)[1] = Math.min(runs.get(runs.size() - 1)[1], addrMax);
    return runs;
  }

  private static void dumpStats(Rows into) {
    for (int s = 0; s < 0x10000; s++) {
      if (Tracer.wCount[s] > 0)
        into.stat(new AnalysisDB.Stat(s, "W", Tracer.wCount[s], Tracer.wAddrMin[s], Tracer.wAddrMax[s],
            Tracer.wAddrAnd[s], Tracer.wAddrOr[s], Tracer.wValMin[s], Tracer.wValMax[s],
            Tracer.wValAnd[s], Tracer.wValOr[s], Tracer.wFirstFrame[s], Tracer.wLastFrame[s]));
      if (Tracer.rCount[s] > 0)
        into.stat(new AnalysisDB.Stat(s, "R", Tracer.rCount[s], Tracer.rAddrMin[s], Tracer.rAddrMax[s],
            Tracer.rAddrAnd[s], Tracer.rAddrOr[s], Tracer.rValMin[s], Tracer.rValMax[s],
            Tracer.rValAnd[s], Tracer.rValOr[s], Tracer.rFirstFrame[s], Tracer.rLastFrame[s]));
    }
  }

  private static void dumpSamples(Rows into) {
    for (int s = 0; s < 0x10000; s++)
      for (int i = 0; i < Tracer.rPairN[s]; i++) {
        int k = Tracer.rPairs[s][i];
        into.sample(s, "R", (k >>> 8) & 0xFFFF, k & 0xFF, Tracer.rPairHits[s][i], Tracer.rPairFull[s]);
      }
    for (int s = 0; s < 0x10000; s++)
      for (int i = 0; i < Tracer.bSrcN[s]; i++)
        into.bulkSample(s, Tracer.bSrcs[s][i], Tracer.bSrcHits[s][i], Tracer.bSrcFull[s]);
  }

  private static void dumpIntervals(Rows into) {
    for (int s = 0; s < 0x10000; s++) {
      if (Tracer.wCount[s] > 0)
        addIntervals(into, s, "W", Tracer.wPages, Tracer.wAddrMin[s], Tracer.wAddrMax[s]);
      if (Tracer.rCount[s] > 0)
        addIntervals(into, s, "R", Tracer.rPages, Tracer.rAddrMin[s], Tracer.rAddrMax[s]);
    }
  }

  private static void dumpCallers(Rows into) {
    List<Runnable> callerIntervals = new java.util.ArrayList<>();
    for (var e : Tracer.callerStats.entrySet()) {
      int[] key = Tracer.callerKey(e.getKey());
      Tracer.CallerStat s = e.getValue();
      String op = key[1] == 1 ? "W" : "R";
      into.caller(key[0], op, key[2], s.count, s.addrMin, s.addrMax);
      List<int[]> runs = runsOf(s.pages, s.addrMin, s.addrMax);
      if (runs != null)
        for (int[] run : runs)
          callerIntervals.add(() -> into.callerInterval(key[0], op, key[2], run[0], run[1]));
    }
    callerIntervals.forEach(Runnable::run);
  }

  private static void dumpBulks(Rows into) {
    for (int s = 0; s < 0x10000; s++)
      if (Tracer.bCount[s] > 0)
        into.bulk(new AnalysisDB.Bulk(s, Tracer.bCount[s], Tracer.bSrcMin[s], Tracer.bSrcMax[s], Tracer.bDstMin[s],
            Tracer.bDstMax[s], Tracer.bLenMin[s], Tracer.bLenMax[s], Tracer.bFirstFrame[s], Tracer.bLastFrame[s]));
  }

  /** data-flow edges: resolves each edge's role by (dst site, channel) from sites.json. */
  private static void dumpEdges(Rows into, Map<Integer, Map<String, String>> roles) {
    Tracer.edges.forEach((src, dst, ch, count) -> {
      String chName = Channels.CH_NAME[ch];
      Map<String, String> siteRoles = roles.get(dst);
      into.edge(new AnalysisDB.Edge(src, dst, chName, siteRoles != null ? siteRoles.get(chName) : null, count));
    });
  }

  private static void dumpCfg(Rows into) {
    Tracer.cfg.forEach((src, dst, ch, count) -> into.jump(src, dst, count));
  }

  private static void dumpCompares(Rows into) {
    for (int s = 0; s < 0x10000; s++)
      if (Tracer.cmpCount[s] > 0)
        into.compare(s, Tracer.cmpConst[s], Tracer.cmpCount[s]);
  }

  /** el rango del destino por pc, que es de lo que se deduce si una mascara puede disparar. */
  private static void dumpTargetRange(Rows into) {
    for (int s = 0; s < 0x10000; s++)
      if (Tracer.tgtCount[s] > 0)
        into.targetRange(s, Tracer.tgtName[s], Tracer.tgtMin[s], Tracer.tgtMax[s], Tracer.tgtCount[s]);
  }

  private static void dumpFlags(Rows into) {
    for (int s = 0; s < 0x10000; s++)
      if (Tracer.readsF[s] || Tracer.ioSites[s])
        into.flags(s, Tracer.readsF[s], Tracer.ioSites[s]);
  }

  private static final Pattern FIELD =
      Pattern.compile("\"(pc|method|line|kind|index|value|stmt|roles|equation)\": (\\d+|\"(?:[^\"\\\\]|\\\\.)*\")");

  /**
   * minimal parser for our own sites.json (flat objects, no nesting).
   * Returns the static role table: pc -> channel -> role ("ADDR", "VAL", "COND" or "+"-joined).
   */
  private static Map<Integer, Map<String, String>> loadSites(Rows into, List<String> lines) {
    Map<Integer, Map<String, String>> rolesByPc = new HashMap<>();
    List<Runnable> siteRoles = new java.util.ArrayList<>();
    for (String line : lines) {
      Map<String, String> site = line.trim().startsWith("{") ? fields(line) : Map.of();
      if (!site.containsKey("pc"))
        continue;
      int pc = Integer.parseInt(site.get("pc"));
      into.site(pc, site.get("method"), Integer.parseInt(site.getOrDefault("line", "-1")), site.get("kind"),
          site.get("index"), site.get("value"), site.get("stmt"), site.get("equation"));
      for (String entry : site.getOrDefault("roles", "").split(";")) {
        int eq = entry.indexOf('=');
        if (eq <= 0)
          continue;
        String ch = entry.substring(0, eq), role = expandRole(entry.substring(eq + 1));
        rolesByPc.computeIfAbsent(pc, k -> new HashMap<>()).put(ch, role);
        siteRoles.add(() -> into.siteRole(pc, ch, role));
      }
    }
    siteRoles.forEach(Runnable::run);
    return rolesByPc;
  }

  /** the fields of one flat object, strings unquoted. */
  private static Map<String, String> fields(String line) {
    Map<String, String> fields = new HashMap<>();
    Matcher m = FIELD.matcher(line);
    while (m.find()) {
      String v = m.group(2);
      fields.put(m.group(1), v.startsWith("\"")
          ? v.substring(1, v.length() - 1).replace("\\\"", "\"").replace("\\\\", "\\") : v);
    }
    return fields;
  }

  private static String expandRole(String letters) {
    StringBuilder sb = new StringBuilder();
    for (char ch : letters.toCharArray()) {
      if (sb.length() > 0)
        sb.append('+');
      sb.append(switch (ch) {
        case 'A' -> "ADDR";
        case 'V' -> "VAL";
        case 'C' -> "COND";
        default -> String.valueOf(ch);
      });
    }
    return sb.toString();
  }
}
