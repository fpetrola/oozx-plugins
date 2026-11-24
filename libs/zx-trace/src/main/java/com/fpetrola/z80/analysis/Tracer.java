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

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

/**
 * Capture runtime (doc/arquitectura/cadena/ANALISIS-POR-ECUACIONES.md, section 4).
 * <p>
 * Site IDs are original Z80 instruction addresses (0..65535), so all per-site state
 * lives in flat 64K arrays: zero allocation on the hot path. Aggregates only —
 * no per-instance logging.
 */
public final class Tracer {
  public static final int SITE_INIT = 0;
  private static final int SIZE = 0x10000;

  /** site that last wrote each memory address (SITE_INIT = initial snapshot data). */
  public static final int[] lastWriterMem = new int[SIZE];
  /**
   * La constante contra la que compara cada sitio de {@code CP}, y cuantas veces corrio.
   *
   * <p>Es la pata que le falta al despacho por cascada: las aristas de rol COND ya dicen QUE
   * celda decide y el cfg a que destinos, pero no CON QUE VALOR. Un juego que reparte con
   * {@code CP 1 / JR Z / CP 2 / JR Z} tiene un pc distinto por comparacion, asi que una
   * constante por pc alcanza: no hace falta un conjunto.
   *
   * <p>{@code -1} = el sitio comparo contra mas de una constante (codigo automodificado), y
   * entonces no se puede afirmar cual.
   */
  public static final int[] cmpConst = new int[SIZE];
  public static final long[] cmpCount = new long[SIZE];

  /**
   * EL RANGO QUE TOMA CADA INSTRUCCION, y es el dato con el que se decide si un `& 0xff` de la
   * traduccion puede dispararse. Lo que se guarda es el valor del DESTINO antes de operar --
   * `B` antes de un `DEC B` -- porque de ahi y del opcode sale si el calculo crudo se sale de
   * rango: `B - 1` se pasa exactamente cuando B valia 0.
   *
   * <p>Solo se mira cuando el destino es un REGISTRO. Leer una referencia a memoria aca pasaria
   * por el bus y meteria un evento de lectura falso en la traza, que es lo mismo que el CP de
   * mas arriba tiene documentado.
   */
  public static final int[] tgtMin = new int[SIZE];
  public static final int[] tgtMax = new int[SIZE];
  public static final long[] tgtCount = new long[SIZE];
  /** y CUAL registro era, para que quien use el rango pueda comprobar que habla del mismo. */
  public static final String[] tgtName = new String[SIZE];

  // --- per-site write stats (indexed by z80 pc of the writing instruction) ---
  public static final long[] wCount = new long[SIZE];
  public static final int[] wAddrMin = new int[SIZE], wAddrMax = new int[SIZE];
  public static final int[] wValMin = new int[SIZE], wValMax = new int[SIZE];
  public static final int[] wAddrOr = new int[SIZE], wAddrAnd = new int[SIZE];
  public static final int[] wValOr = new int[SIZE], wValAnd = new int[SIZE];
  public static final int[] wFirstFrame = new int[SIZE], wLastFrame = new int[SIZE];

  // --- per-site read stats ---
  public static final long[] rCount = new long[SIZE];
  public static final int[] rAddrMin = new int[SIZE], rAddrMax = new int[SIZE];
  public static final int[] rValMin = new int[SIZE], rValMax = new int[SIZE];
  public static final int[] rAddrOr = new int[SIZE], rAddrAnd = new int[SIZE];
  public static final int[] rValOr = new int[SIZE], rValAnd = new int[SIZE];
  public static final int[] rFirstFrame = new int[SIZE], rLastFrame = new int[SIZE];

  // --- per-site touched 256-byte pages, 256 bits each (4 longs per site). min/max is an
  // ENVELOPE: a site serving two tables claims everything in between, and the zone rules
  // refuse it for addresses it never touched. The page bits keep the true shape at one
  // shift+or per access; the dump derives disjoint intervals from them. ---
  public static final long[] wPages = new long[SIZE * 4], rPages = new long[SIZE * 4];

  // --- per-site SAMPLE of the distinct (address, value) PAIRS a read site saw.
  //
  // min/max are two aggregates drawn from DIFFERENT populations, so a test like "the address
  // span equals the stride times the value span" compares things that were never paired: it
  // holds by accident and fails by accident. The sample restores the pairing at a bounded
  // cost -- up to SAMPLE_CAP distinct pairs per site; past that the site is SATURATED and a
  // rule reading it must refuse rather than claim. Packed (addr << 8) | val, with the hit
  // count beside it. Linear scan on purpose: a site stops scanning the moment it saturates,
  // so the hot wide writers pay 512 comparisons once and nothing afterwards.
  // Raising it is how the four sites that read JSW's 6,656-byte graphics bank stop saturating
  // (496 samples each at 512); the default does not move, so an existing capture reads the same
  public static final int SAMPLE_CAP = Integer.getInteger("trace.sample.cap", 512);
  public static final int[][] rPairs = new int[SIZE][];
  public static final int[][] rPairHits = new int[SIZE][];
  public static final int[] rPairN = new int[SIZE];
  public static final boolean[] rPairFull = new boolean[SIZE];

  private static void samplePair(int site, int addr, int val) {
    if (rPairFull[site])
      return;
    int k = (addr << 8) | (val & 0xFF);
    int[] p = rPairs[site];
    if (p == null) {
      p = rPairs[site] = new int[16];
      rPairHits[site] = new int[16];
    }
    int n = rPairN[site];
    for (int i = 0; i < n; i++)
      if (p[i] == k) {
        rPairHits[site][i]++;
        return;
      }
    if (n == p.length) {
      if (n >= SAMPLE_CAP) {
        rPairFull[site] = true;
        return;
      }
      p = rPairs[site] = Arrays.copyOf(p, n * 2);
      rPairHits[site] = Arrays.copyOf(rPairHits[site], n * 2);
    }
    p[n] = k;
    rPairHits[site][n] = 1;
    rPairN[site] = n + 1;
  }

  // --- per (site, call-site) shape: the C1 evidence. A shared reader (one pc serving the
  // charset AND the message text) is only impure GLOBALLY — per activation the CALLER's
  // pointer decides the zone. Keyed site<<32|callSite; -1 = no call frame. Sparse map on
  // purpose: a few thousand keys against 26M ops is fine for a batch capture. ---
  public static int currentCaller = -1;
  public static java.util.HashMap<Long, CallerStat> callerStats = new java.util.HashMap<>();

  public static final class CallerStat {
    public long count;
    public int addrMin = Integer.MAX_VALUE, addrMax = Integer.MIN_VALUE;
    public final long[] pages = new long[4];
    public final boolean write;

    CallerStat(boolean write) {
      this.write = write;
    }
  }

  private static void callerTouch(int site, int addr, boolean write) {
    // direction is part of the key: INC (HL) reads and writes at ONE pc
    long key = ((long) (site * 2 + (write ? 1 : 0)) << 20) | (currentCaller & 0xFFFFF);
    CallerStat s = callerStats.computeIfAbsent(key, k -> new CallerStat(write));
    s.count++;
    if (addr < s.addrMin) s.addrMin = addr;
    if (addr > s.addrMax) s.addrMax = addr;
    s.pages[(addr >>> 14) & 3] |= 1L << ((addr >>> 8) & 63);
  }

  /** the (site, caller) key back apart: {site, write?1:0, caller (-1 = no frame)}. */
  public static int[] callerKey(long key) {
    int caller = (int) (key & 0xFFFFF);
    return new int[]{(int) (key >>> 21), (int) ((key >>> 20) & 1),
        caller == 0xFFFFF ? -1 : caller};
  }

  // --- per-site bulk copy (ldir) stats ---
  //
  // AND THE SAME LESSON AS THE READ SAMPLE, one plane over. min/max/count say a copy's source
  // travelled from A to B; they cannot say in what STEP. A rule that needs the entry size of the
  // table being copied from has to assume the copy LENGTH is the stride -- which holds for JSW's
  // room refill (256 into 256) and fails on Emlyn's $9b82, where 11 bytes are taken out of a
  // stride-23 record and the aggregate cannot tell. So the distinct SOURCE addresses are sampled
  // exactly like the read pairs: bounded, linear scan, saturated past the cap and claiming
  // nothing after that.
  public static final int[][] bSrcs = new int[SIZE][];
  public static final int[][] bSrcHits = new int[SIZE][];
  public static final int[] bSrcN = new int[SIZE];
  public static final boolean[] bSrcFull = new boolean[SIZE];

  private static void sampleSource(int site, int src) {
    if (bSrcFull[site])
      return;
    int[] p = bSrcs[site];
    if (p == null) {
      p = bSrcs[site] = new int[16];
      bSrcHits[site] = new int[16];
    }
    int n = bSrcN[site];
    for (int i = 0; i < n; i++)
      if (p[i] == src) {
        bSrcHits[site][i]++;
        return;
      }
    if (n == p.length) {
      if (n >= SAMPLE_CAP) {
        bSrcFull[site] = true;
        return;
      }
      p = bSrcs[site] = Arrays.copyOf(p, n * 2);
      bSrcHits[site] = Arrays.copyOf(bSrcHits[site], n * 2);
    }
    p[n] = src;
    bSrcHits[site][n] = 1;
    bSrcN[site] = n + 1;
  }

  public static final long[] bCount = new long[SIZE];
  public static final int[] bSrcMin = new int[SIZE], bSrcMax = new int[SIZE];
  public static final int[] bDstMin = new int[SIZE], bDstMax = new int[SIZE];
  public static final int[] bLenMin = new int[SIZE], bLenMax = new int[SIZE];
  public static final int[] bFirstFrame = new int[SIZE], bLastFrame = new int[SIZE];

  public static int currentPc = -1;
  public static int currentFrame = -1;

  // ================= F2: provenance =================
  // La identidad de los canales (los 23 slots de registro, MEM y STK) vive en Channels, del
  // modulo zx-opcodes: la comparten esta tuberia y la del taint, y tenerla aca ponia al
  // reves la dependencia — la tabla de opcodes necesitaba conocer al tracer para nombrar
  // sus propios canales.
  public static final int[] regProv = new int[Channels.REG_SLOTS];

  /** sources (site, channel) read so far by the CURRENT Z80 instruction (one instruction = one site). */
  private static final int[] curSrc = new int[64];
  private static final int[] curCh = new int[64];
  private static int curSrcN;

  /** data-flow edges: (srcSite, dstSite, channel) with count. */
  public static final EdgeMap edges = new EdgeMap(1 << 16);
  /** dynamic CFG: instruction transitions prevPc -> nextPc with count. */
  public static final EdgeMap cfg = new EdgeMap(1 << 16);
  /** sites whose instruction reads the F register (conditional branches / flag users). */
  public static final boolean[] readsF = new boolean[SIZE];
  /** sites that read external input (RZX in()): roots for backward slicing. */
  public static final boolean[] ioSites = new boolean[SIZE];

  /** provenance travelling through the Z80 stack: one source-set snapshot per push. */
  private static final java.util.ArrayDeque<int[]> stackProv = new java.util.ArrayDeque<>();

  public static void src(int site, int ch) {
    if (site < 0)
      return;
    for (int i = 0; i < curSrcN; i++)
      if (curSrc[i] == site && curCh[i] == ch)
        return;
    if (curSrcN < curSrc.length) {
      curSrc[curSrcN] = site;
      curCh[curSrcN++] = ch;
    }
  }

  public static void regRead(int slot) {
    src(regProv[slot], slot);
    if (slot == Channels.R_F && currentPc >= 0)
      readsF[currentPc] = true;
  }

  public static void regRead2(int hi, int lo) {
    src(regProv[hi], hi);
    src(regProv[lo], lo);
  }

  public static void regWrite(int slot) {
    if (currentPc >= 0)
      regProv[slot] = currentPc;
  }

  public static void regWrite2(int hi, int lo) {
    if (currentPc >= 0) {
      regProv[hi] = currentPc;
      regProv[lo] = currentPc;
    }
  }

  public static void flagWrite() {
    regWrite(Channels.R_F);
  }

  public static void ioIn() {
    if (currentPc >= 0)
      ioSites[currentPc] = true;
  }

  public static void pushProv() {
    stackProv.push(java.util.Arrays.copyOf(curSrc, curSrcN));
  }

  public static void popProv() {
    int[] saved = stackProv.poll();
    if (saved != null)
      for (int s : saved)
        src(s, Channels.CH_STK);
  }

  /**
   * instruction boundary: flush data-flow edges of the finished instruction and record
   * the CFG transition. Called from pc(nextPc) BEFORE currentPc is updated.
   */
  public static void boundary(int nextPc) {
    int pc = currentPc;
    if (pc >= 0) {
      for (int i = 0; i < curSrcN; i++)
        if (curSrc[i] != pc)
          edges.increment(curSrc[i], pc, curCh[i]);
      cfg.increment(pc, nextPc);
    }
    curSrcN = 0;
  }
  // ================= end F2 =================

  static {
    reset();
  }

  public static void reset() {
    Arrays.fill(regProv, SITE_INIT);
    curSrcN = 0;
    edges.clear();
    cfg.clear();
    Arrays.fill(readsF, false);
    Arrays.fill(ioSites, false);
    stackProv.clear();
    resetF1();
  }

  private static void resetF1() {
    Arrays.fill(lastWriterMem, SITE_INIT);
    Arrays.fill(cmpConst, 0);
    Arrays.fill(cmpCount, 0);
    Arrays.fill(wCount, 0);
    Arrays.fill(rCount, 0);
    Arrays.fill(bCount, 0);
    for (int[] a : new int[][]{wAddrMin, wValMin, rAddrMin, rValMin, bSrcMin, bDstMin, bLenMin})
      Arrays.fill(a, Integer.MAX_VALUE);
    for (int[] a : new int[][]{wAddrMax, wValMax, rAddrMax, rValMax, bSrcMax, bDstMax, bLenMax})
      Arrays.fill(a, Integer.MIN_VALUE);
    for (int[] a : new int[][]{wAddrOr, wValOr, rAddrOr, rValOr})
      Arrays.fill(a, 0);
    for (int[] a : new int[][]{wAddrAnd, wValAnd, rAddrAnd, rValAnd})
      Arrays.fill(a, -1);
    for (int[] a : new int[][]{wFirstFrame, rFirstFrame, wLastFrame, rLastFrame, bFirstFrame, bLastFrame})
      Arrays.fill(a, -1);
    Arrays.fill(wPages, 0);
    Arrays.fill(rPages, 0);
    Arrays.fill(rPairs, null);
    Arrays.fill(rPairHits, null);
    Arrays.fill(rPairN, 0);
    Arrays.fill(rPairFull, false);
    Arrays.fill(bSrcs, null);
    Arrays.fill(bSrcHits, null);
    Arrays.fill(bSrcN, 0);
    Arrays.fill(bSrcFull, false);
    // a new map and not clear(): clear() keeps the grown table, and a second trace in the same
    // process walked the callers in another order than a first one does
    callerStats = new java.util.HashMap<>();
    currentCaller = -1;
    // a second trace in the same process starts from nowhere: without these the first instruction
    // of a replay was joined to the last one of the one before, and its targets kept their ranges
    currentPc = -1;
    currentFrame = -1;
    Arrays.fill(tgtCount, 0);
    Arrays.fill(tgtName, null);
  }

  /** memory made consistent with the loaded snapshot: everything belongs to SITE_INIT again. */
  public static void initDone() {
    Arrays.fill(lastWriterMem, SITE_INIT);
  }

  public static void wr(int site, int addr, int val) {
    wCount[site]++;
    if (addr < wAddrMin[site]) wAddrMin[site] = addr;
    if (addr > wAddrMax[site]) wAddrMax[site] = addr;
    if (val < wValMin[site]) wValMin[site] = val;
    if (val > wValMax[site]) wValMax[site] = val;
    wAddrOr[site] |= addr;
    wAddrAnd[site] &= addr;
    wValOr[site] |= val;
    wValAnd[site] &= val;
    if (wFirstFrame[site] < 0) wFirstFrame[site] = currentFrame;
    wLastFrame[site] = currentFrame;
    wPages[(site << 2) | ((addr >>> 14) & 3)] |= 1L << ((addr >>> 8) & 63);
    callerTouch(site, addr, true);
    lastWriterMem[addr & 0xFFFF] = site;
  }

  /** el valor que el destino de la instruccion en {@code pc} tenia ANTES de operar. */
  public static void target(int pc, String register, int value) {
    tgtName[pc] = register;
    if (tgtCount[pc] == 0) {
      tgtMin[pc] = value;
      tgtMax[pc] = value;
    } else {
      if (value < tgtMin[pc]) tgtMin[pc] = value;
      if (value > tgtMax[pc]) tgtMax[pc] = value;
    }
    tgtCount[pc]++;
  }

  /** un {@code CP} contra una constante en {@code pc}. */
  public static void compare(int pc, int valor) {
    if (cmpCount[pc] == 0)
      cmpConst[pc] = valor;
    else if (cmpConst[pc] != valor)
      cmpConst[pc] = -1;
    cmpCount[pc]++;
  }

  public static void rd(int site, int addr, int val) {
    src(lastWriterMem[addr & 0xFFFF], Channels.CH_MEM);
    rCount[site]++;
    if (addr < rAddrMin[site]) rAddrMin[site] = addr;
    if (addr > rAddrMax[site]) rAddrMax[site] = addr;
    if (val < rValMin[site]) rValMin[site] = val;
    if (val > rValMax[site]) rValMax[site] = val;
    rAddrOr[site] |= addr;
    rAddrAnd[site] &= addr;
    rValOr[site] |= val;
    rValAnd[site] &= val;
    if (rFirstFrame[site] < 0) rFirstFrame[site] = currentFrame;
    rLastFrame[site] = currentFrame;
    rPages[(site << 2) | ((addr >>> 14) & 3)] |= 1L << ((addr >>> 8) & 63);
    samplePair(site, addr, val);
    callerTouch(site, addr, false);
  }

  public static void bulk(int site, int src, int dst, int len) {
    if (site < 0 || len <= 0)
      return;
    bCount[site]++;
    sampleSource(site, src);
    if (src < bSrcMin[site]) bSrcMin[site] = src;
    if (src > bSrcMax[site]) bSrcMax[site] = src;
    if (dst < bDstMin[site]) bDstMin[site] = dst;
    if (dst > bDstMax[site]) bDstMax[site] = dst;
    if (len < bLenMin[site]) bLenMin[site] = len;
    if (len > bLenMax[site]) bLenMax[site] = len;
    if (bFirstFrame[site] < 0) bFirstFrame[site] = currentFrame;
    bLastFrame[site] = currentFrame;
    // provenance of the copied block: sample the writers of the source range BEFORE
    // tagging the destination, so copy chains stay connected.
    if (src >= 0 && src < SIZE) {
      edges.increment(lastWriterMem[src], site, Channels.CH_MEM);
      int mid = src + len / 2, last = src + len - 1;
      if (mid < SIZE) edges.increment(lastWriterMem[mid], site, Channels.CH_MEM);
      if (last < SIZE) edges.increment(lastWriterMem[last], site, Channels.CH_MEM);
    }
    int end = Math.min(dst + len, SIZE);
    for (int a = Math.max(dst, 0); a < end; a++)
      lastWriterMem[a] = site;
  }

  /**
   * dump {@link #lastWriterMem} as 64K little-endian site ids. Per-site address ranges are only
   * an envelope — a routine that writes both the screen and a buffer claims everything in
   * between, static data included — while this says EXACTLY who wrote each address, at no extra
   * cost since the hot path maintains it anyway. {@code MemoryImage} masks with it.
   */
  public static void dumpWriterMap(String path) {
    byte[] out = new byte[SIZE * 2];
    for (int a = 0; a < SIZE; a++) {
      out[a * 2] = (byte) lastWriterMem[a];
      out[a * 2 + 1] = (byte) (lastWriterMem[a] >>> 8);
    }
    write(path, out);
  }

  public static void write(String path, byte[] bytes) {
    try {
      if (Path.of(path).getParent() != null)
        Files.createDirectories(Path.of(path).getParent());
      Files.write(Path.of(path), bytes);
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

  /** dump all active sites as JSON for inspection (SQLite arrives in F3). */
  public static void dump(String path) {
    StringBuilder sb = new StringBuilder("{\n\"sites\": [\n");
    boolean first = true;
    for (int s = 0; s < SIZE; s++) {
      if (wCount[s] == 0 && rCount[s] == 0 && bCount[s] == 0)
        continue;
      if (!first)
        sb.append(",\n");
      first = false;
      sb.append("  {\"pc\": ").append(s);
      if (wCount[s] > 0)
        sb.append(", \"w\": {\"count\": ").append(wCount[s])
            .append(", \"addr\": [").append(wAddrMin[s]).append(", ").append(wAddrMax[s]).append(']')
            .append(", \"val\": [").append(wValMin[s]).append(", ").append(wValMax[s]).append(']')
            .append(", \"addrBits\": [").append(wAddrAnd[s]).append(", ").append(wAddrOr[s]).append(']')
            .append(", \"valBits\": [").append(wValAnd[s]).append(", ").append(wValOr[s]).append(']')
            .append(", \"frames\": [").append(wFirstFrame[s]).append(", ").append(wLastFrame[s]).append("]}");
      if (rCount[s] > 0)
        sb.append(", \"r\": {\"count\": ").append(rCount[s])
            .append(", \"addr\": [").append(rAddrMin[s]).append(", ").append(rAddrMax[s]).append(']')
            .append(", \"val\": [").append(rValMin[s]).append(", ").append(rValMax[s]).append(']')
            .append(", \"addrBits\": [").append(rAddrAnd[s]).append(", ").append(rAddrOr[s]).append(']')
            .append(", \"valBits\": [").append(rValAnd[s]).append(", ").append(rValOr[s]).append(']')
            .append(", \"frames\": [").append(rFirstFrame[s]).append(", ").append(rLastFrame[s]).append("]}");
      if (bCount[s] > 0)
        sb.append(", \"bulk\": {\"count\": ").append(bCount[s])
            .append(", \"src\": [").append(bSrcMin[s]).append(", ").append(bSrcMax[s]).append(']')
            .append(", \"dst\": [").append(bDstMin[s]).append(", ").append(bDstMax[s]).append(']')
            .append(", \"len\": [").append(bLenMin[s]).append(", ").append(bLenMax[s]).append("]}");
      if (readsF[s])
        sb.append(", \"readsF\": true");
      if (ioSites[s])
        sb.append(", \"io\": true");
      sb.append('}');
    }
    sb.append("\n],\n");

    sb.append("\"edges\": [\n");
    StringBuilder eb = new StringBuilder();
    edges.forEach((src, dst, ch, count) -> {
      if (eb.length() > 0) eb.append(",\n");
      eb.append("  {\"src\": ").append(src).append(", \"dst\": ").append(dst)
          .append(", \"ch\": \"").append(Channels.CH_NAME[ch])
          .append("\", \"count\": ").append(count).append('}');
    });
    sb.append(eb).append("\n],\n");

    sb.append("\"cfg\": [\n");
    StringBuilder cb = new StringBuilder();
    cfg.forEach((src, dst, ch, count) -> {
      if (cb.length() > 0) cb.append(",\n");
      cb.append("  {\"src\": ").append(src).append(", \"dst\": ").append(dst)
          .append(", \"count\": ").append(count).append('}');
    });
    sb.append(cb).append("\n]\n}\n");
    try {
      if (Path.of(path).getParent() != null)
        Files.createDirectories(Path.of(path).getParent());
      Files.writeString(Path.of(path), sb.toString());
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

  public static String summary() {
    int activeW = 0, activeR = 0, activeB = 0;
    long totalW = 0, totalR = 0;
    for (int s = 0; s < SIZE; s++) {
      if (wCount[s] > 0) { activeW++; totalW += wCount[s]; }
      if (rCount[s] > 0) { activeR++; totalR += rCount[s]; }
      if (bCount[s] > 0) activeB++;
    }
    return "Tracer: " + activeW + " write-sites (" + totalW + " ops), "
        + activeR + " read-sites (" + totalR + " ops), " + activeB + " bulk-sites, "
        + edges.size() + " data-flow edges, " + cfg.size() + " cfg edges";
  }

  private Tracer() {
  }
}