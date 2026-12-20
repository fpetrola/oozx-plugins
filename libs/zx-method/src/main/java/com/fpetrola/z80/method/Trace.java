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

package com.fpetrola.z80.method;

import java.util.List;
import java.util.Map;
import java.util.NavigableSet;

/**
 * THE OTHER OBSERVATION of the same run: the trace pipeline, which records what the semantic
 * capture does not - each SITE (a pc) with what it read and wrote, the provenance edges with
 * their ROLE, the control flow graph, and the constant of every {@code CP}.
 *
 * <p>Two pipelines observe the same execution and neither contains the other. The capture
 * aggregates by event and by address; the trace works per site and per edge. A technique that
 * needs the trace asks for it and answers {@code noData} when it is not there, exactly like one
 * that needs a column an old capture does not have - which is why the trace is optional rather
 * than a second parameter everywhere.
 *
 * <p>The vocabulary is deliberately small: this is what the cascade dispatch detector needs,
 * and it is the shape the other nine detectors of the trace pipeline are written against too.
 * Growing it is fine; growing it into "the database" is not - the moment this interface has a
 * method called something like {@code query}, the boundary is gone.
 */
public interface Trace {
  /**
   * Every read site, with the range of addresses it was seen reading, in the store's own
   * order. Whoever needs PROGRAM ORDER sorts by {@code pc}: handing them over sorted looks
   * harmless and silently changes the ties of anyone who sorts by something else afterwards.
   */
  List<Site> reads();

  /** the WRITE site at this pc, or null: same shape, other direction. */
  Site writeAt(int pc);

  /** the READ site at this pc, or null. */
  default Site readAt(int pc) {
    return null;
  }

  /**
   * How many times a cell CHANGED value and how many distinct values it took:
   * {@code {changes, distinct}}. It is not the same as how many times it was written -a cell
   * rewritten with the same value did not change- and that difference is what tells a rebuild
   * triggered by a new value from one that also re-initialises on the same one (death,
   * restart).
   */
  default long[] valueChangesOf(int cell) {
    return new long[]{0, 0};
  }

  /**
   * When each site lived: {@code pc -> {first_frame, last_frame}}, merged over both
   * directions. A site whose last frame precedes the boot boundary is BOOT CODE and that is a
   * fact about the program's phases — the split of the translator's merged entry method
   * licenses itself with exactly this.
   */
  default Map<Integer, int[]> frames() {
    return Map.of();
  }

  /**
   * The control flow's backward edges: {@code {src, dst, count}} with {@code dst < src}. The
   * dominant long-range one is a loop the machine itself declares; an edge from a later
   * region back into an earlier one is a RE-ENTRY, and its absence is what proves a prefix
   * runs once.
   */
  default List<long[]> backwardEdges() {
    return List.of();
  }

  /**
   * The TRUE shape of each spanning site: {@code "pc:kind" -> disjoint [lo,hi] intervals}.
   * min/max is an envelope — a site serving two tables claims everything in between; the
   * intervals say what it actually touched. Only multi-interval sites appear here.
   */
  default Map<String, List<int[]>> intervals() {
    return Map.of();
  }

  /**
   * The C1 evidence: per (site, live CALL pc) traffic, {@code {pc, write?1:0, caller, count,
   * lo, hi}}. A shared reader is only impure GLOBALLY — per activation the caller's pointer
   * decides the zone, and these rows prove which caller means which zone.
   */
  default List<long[]> callerRows() {
    return List.of();
  }

  /** per-caller disjoint intervals, keyed {@code pc:kind:caller} — only shapes still split. */
  default Map<String, List<int[]>> callerIntervals() {
    return Map.of();
  }

  /** every write site. Empty by default so a hand-written trace only states what it needs. */
  default List<Site> writes() {
    return List.of();
  }

  /** the provenance edges ARRIVING at a site: {@code src == 0} is the INIT root. */
  default List<Edge> edgesIn(int pc) {
    return List.of();
  }

  /** the equation the trace pipeline reconstructed for this site, or "" when there is none. */
  default String equationOf(int pc) {
    return "";
  }

  /**
   * The BULK copies of the LDIR family, aggregated with their source and destination ranges:
   * the game's memory pipelines -level data to backbuffer to screen, attribute tables-. The
   * semantic capture cannot see them: there a copy shows up as a draw event of the tree root,
   * with no source or destination separated.
   */
  default List<Bulk> bulks() {
    return List.of();
  }

  /** the sites that are branches: a cfg node with two exits that is not one of these is not a
   * decision but a fall-through of the listing. */
  default List<Integer> branchSites() {
    return List.of();
  }

  /**
   * The sites that talk to a PORT (IN/OUT). They are the program's edge with the outside -
   * keyboard, border, beeper- and also the thing that decides whether the flat 64K model holds:
   * a 128K game pages memory through a port, and a replay that does not follow it is reading
   * the wrong bank without knowing.
   */
  default List<Integer> ioSites() {
    return List.of();
  }

  /**
   * THE MEMORY AS DATA, and not as events: the game's 64K as loaded plus the mask of which
   * addresses the run overwrote. Everything else here is a verb -who read, who wrote, what
   * flowed where- and there are things that are only visible as a NOUN: a row-address table is
   * a run of never-written words that happen to be screen addresses, and no site, edge or count
   * says that.
   */
  default Image image() {
    return Image.NONE;
  }

  /**
   * The memory image with its written mask. The mask is the whole point: what a byte holds is
   * only DATA if the run never overwrote it, and a variable holding a plausible address right
   * now is not a table. Building it is the adapter's business -it comes from the dumps the
   * trace pipeline writes plus the frame each site last wrote at- and a technique only asks
   * {@link #present()} and reads.
   */
  interface Image {
    /** no image was dumped: nothing is static, and every caller stops at {@link #present()}. */
    Image NONE = new Image() {
      public boolean present() {
        return false;
      }

      public boolean written(int a) {
        return true;
      }

      public int byteAt(int a) {
        return 0;
      }
    };

    /** false when no memory dump was taken; guard on it before reading anything. */
    boolean present();

    /** whether the run overwrote this address, so what it holds is state and not data. */
    boolean written(int a);

    /** the byte at {@code a}, 0..255. */
    int byteAt(int a);

    /** the 16-bit little-endian value at {@code a}: a row-table entry, a pointer. */
    default int word(int a) {
      return byteAt(a) | (byteAt(a + 1) << 8);
    }

    /**
     * The longest run of never-written addresses within {@code [lo..hi]} at least {@code minLen}
     * bytes long, as {@code {runLo, runHi}}, or null if none qualifies — the static-data span
     * inside a candidate table (glyphs, a row table) with any runtime-patched holes excluded.
     *
     * <p>It is a default and not the adapter's job because it is arithmetic over the mask: two
     * images that agree on {@link #written} have to agree on this, and letting each adapter
     * write it is how they stop agreeing.
     */
    default int[] largestUnwrittenRun(int lo, int hi, int minLen) {
      lo = Math.max(0, lo);
      hi = Math.min(0xffff, hi);
      int bestLo = -1, bestHi = -1, curLo = -1;
      for (int a = lo; a <= hi + 1; a++) {
        boolean blocked = a > hi || written(a);
        if (!blocked) {
          if (curLo < 0)
            curLo = a;
        } else {
          if (curLo >= 0 && a - 1 - curLo > bestHi - bestLo) {
            bestLo = curLo;
            bestHi = a - 1;
          }
          curLo = -1;
        }
      }
      return bestLo >= 0 && bestHi - bestLo + 1 >= minLen ? new int[]{bestLo, bestHi} : null;
    }
  }

  /** the provenance edges leaving a site: where what it computed went, and by which role. */
  List<Edge> edgesOut(int pc);

  /** the control flow edges leaving a branch: where it can jump. */
  List<Edge> cfgOut(int pc);

  /**
   * THE CONTROL FLOW EDGES ARRIVING at an address: who can jump HERE. It is the inverse of
   * {@link #cfgOut} and it exists because asking that question by walking the forward graph
   * means walking every branch in the program per query, while the trace already has the whole
   * edge list and can index it once.
   *
   * <p>Not to be confused with {@link #edgesIn}, which answers a different graph: PROVENANCE,
   * where a value came from. Confusing the two is not hypothetical — {@code CodeSegments} asked
   * {@code edgesIn} for single entry and every multi-instruction segment came out with a door
   * it did not have (doc/arquitectura/cadena/SEGMENTACION-CODIGO.md §2.8).
   *
   * <p>Empty by default, like every other optional part of this contract: a hand-written trace
   * states only what it needs. An empty answer therefore means "no such edge IN THIS TRACE",
   * the same certainty the rest of the pipeline works with.
   */
  default List<Edge> cfgIn(int pc) {
    return List.of();
  }

  /** the name the trace gives the routine containing this site. */
  String routineOf(int pc);

  /**
   * THE ENTRY OF THE ROUTINE THIS SITE BELONGS TO, or the site itself when the trace cannot
   * say. It is what turns a list of write sites back into a list of routines: the semantic
   * capture attributes a write to the PC that made it, so a routine that writes from several
   * places comes back as several "routines" -- measured on Emlyn, 704 of them where the trace
   * sees 209 methods, with $38 and $39 reported as two when they are two sites of one.
   *
   * <p>The trace names a method {@code $NNNNN} in DECIMAL, which is the spelling the sites
   * table uses; anything else is a named method and contributes no entry.
   */
  default int entryOf(int pc) {
    String name = routineOf(pc);
    if (name == null || !name.startsWith("$"))
      return pc;
    try {
      return Integer.parseInt(name.substring(1));
    } catch (NumberFormatException notAnAddress) {
      return pc;
    }
  }

  /** every site in PROGRAM ORDER: it is what tells a branch's fall-through from its handler. */
  NavigableSet<Integer> sites();

  /** the constant a {@code CP} compares against, or null when it is not known. */
  Integer compareValue(int pc);

  /**
   * THE RANGE THE INSTRUCTION'S TARGET TOOK over the whole recording, or null when the trace
   * never saw one there. What is recorded is the value BEFORE the operation -- {@code B} before
   * a {@code DEC B} -- because from that and the opcode follows whether the raw computation
   * leaves the byte: {@code B - 1} does exactly when B was 0.
   *
   * <p>Only registers are watched. Reading a memory reference at that point would go through the
   * bus and put a false read event in the trace.
   */
  default Range targetRange(int pc) {
    return null;
  }

  /**
   * what a stretch of values took, how many times it was looked at, and WHICH register it was.
   * The name is what lets whoever uses the range check that it is talking about the same thing
   * the expression in front of them is: a range read onto another register is a wrong answer
   * that nothing downstream could catch.
   */
  record Range(String register, int min, int max, long count) {
  }

  /**
   * A site and the span of addresses it touched. The span is what separates a VARIABLE
   * from a FIELD of a record being walked: the guardian type of JSW is read from
   * {@code 33024 + k*8}, a different address per entity, so the read is a sweep. The field's
   * identity is its FIRST address, the same on every pass.
   */
  record Site(int pc, int addrMin, int addrMax, long count, int valMin, int valMax) {
    /** the short form, for the walks that only care about where it touched. */
    public Site(int pc, int addrMin, int addrMax) {
      this(pc, addrMin, addrMax, 0, 0, 0);
    }

    public int span() {
      return addrMax - addrMin;
    }

    /** one address and not a range: a variable, as opposed to a table or a buffer. */
    public boolean single() {
      return addrMin == addrMax;
    }
  }

  /**
   * The distinct (address, value) PAIRS a read site saw, with how often each happened.
   *
   * <p>A {@link Site}'s address range and value range are two aggregates over different
   * populations: crossing them -"the address span is the stride times the value span"- holds
   * by accident and fails by accident. The pairs are the same events as they happened, and
   * they are what lets a technique say "this site walked N entries of stride S" instead of
   * guessing it from two envelopes.
   *
   * <p>{@code saturated} = the sample hit its cap during the capture and is PARTIAL. A
   * technique reading a saturated sample must refuse, exactly as it refuses an absent one:
   * a truncated set of addresses looks like a small table and is not one.
   */
  record Sample(int pc, List<int[]> pairs, boolean saturated) {
    /** the addresses, deduplicated, in order. */
    public java.util.NavigableSet<Integer> addresses() {
      return pairs.stream().map(p -> p[0])
          .collect(java.util.stream.Collectors.toCollection(java.util.TreeSet::new));
    }

    /** usable = there are pairs AND the capture did not truncate them. */
    public boolean usable() {
      return !saturated && !pairs.isEmpty();
    }
  }

  /**
   * The pair sample of a read site, or null when the capture has none -a trace taken before
   * the sample existed. Null and {@link Sample#saturated} mean the same thing to a caller:
   * do not claim.
   */
  default Sample readSample(int pc) {
    return null;
  }

  /**
   * La muestra de un sitio de ESCRITURA. Existe por la misma razon que la de lectura: sin las
   * direcciones que el sitio TOCO no hay forma de probar que siempre toca el mismo campo de un
   * registro — y los extremos del rango observado NO alcanzan, porque dos extremos pueden
   * compartir fase mientras el medio no la comparte. Eso rompio el gate una vez.
   */
  default Sample writeSample(int pc) {
    return null;
  }

  /**
   * The distinct SOURCE addresses one bulk site copied from, with how often each happened, and
   * whether the capture truncated the set.
   *
   * <p>A {@link Bulk}'s {@code srcMin}/{@code srcMax} say where the source travelled from and
   * to; they cannot say in what STEP. Without the step a consumer has to assume the copy LENGTH
   * is the entry's stride, which is true of JSW's room refill and false of Emlyn's {@code
   * $9b82}, where eleven bytes are taken out of a stride-23 record. These are the same events as
   * they happened.
   */
  record BulkSample(int pc, java.util.List<int[]> sources, boolean saturated) {
    /** the addresses, deduplicated, in order. */
    public NavigableSet<Integer> addresses() {
      return sources.stream().map(p -> p[0])
          .collect(java.util.stream.Collectors.toCollection(java.util.TreeSet::new));
    }

    public boolean usable() {
      return !saturated && !sources.isEmpty();
    }
  }

  /** the source sample of a bulk site, or null when the capture predates it. */
  default BulkSample bulkSample(int pc) {
    return null;
  }

  /** a bulk copy, with the ranges its source and destination were seen spanning. */
  record Bulk(int pc, long count, int srcMin, int srcMax, int dstMin, int dstMax, int lenMin,
              int lenMax, int lastFrame) {
    /** the shape before the date travelled, for callers that do not have one. */
    public Bulk(int pc, long count, int srcMin, int srcMax, int dstMin, int dstMax, int lenMin,
                int lenMax) {
      this(pc, count, srcMin, srcMax, dstMin, dstMax, lenMin, lenMax, 0);
    }
  }

  /** an edge with its role: VAL (the value went there), ADDR (it became an address), COND. */
  /**
   * A write to memory the keyboard reached: which keys its value or the decision it was made under
   * depended on, which of them were pressed then, how many stores the dependence went through, and
   * whether it was the cell going from its own value to another ({@code self}, {@code before} to
   * {@code after}). One per write, in the order they happened.
   */
  /**
   * A decision on keys open when a write happened: where it was, the way it went, and the bits of the
   * cell its condition tested as they were (cell -1 when the condition was not bits of one cell).
   */
  record Decided(int pc, int way, int cell, int mask, int value) {
  }

  record KeyWrite(int frame, int pc, int address, int width, int before, int after, boolean self, long keys,
                  long pressed, int hops, java.util.List<Decided> by) {
    /** the change, when the cell went from its own value to another: signed, in its width. */
    public int delta() {
      int span = width == 2 ? 0x10000 : 0x100, d = Math.floorMod(after - before, span);
      return d >= span / 2 ? d - span : d;
    }

    /** the one key pressed among those it depends on, or -1 when none or several were. */
    public int onlyPressedKey() {
      return Long.bitCount(pressed) == 1 ? Long.numberOfTrailingZeros(pressed) : -1;
    }
  }

  /** the writes the keyboard reached, when the trace followed the keys; none otherwise. */
  default java.util.List<KeyWrite> keyWrites() {
    return java.util.List.of();
  }

  /**
   * {@code squares}: the cells that chose what is drawn by a square of a map that is not laid out as the screen is, so
   * that they reach the drawing and nothing tells along which axis.
   */
  record ScreenReach(int pc, boolean attributes, java.util.List<Integer> horizontal, java.util.List<Integer> vertical,
                     java.util.List<Integer> value, java.util.List<Integer> squares, long writes) {
    public ScreenReach(int pc, boolean attributes, java.util.List<Integer> horizontal, java.util.List<Integer> vertical,
                       java.util.List<Integer> value, long writes) {
      this(pc, attributes, horizontal, vertical, value, java.util.List.of(), writes);
    }
  }

  default java.util.List<ScreenReach> screenReaches() {
    return java.util.List.of();
  }

  /**
   * Where on the screen the bytes a cell brought by a copy with no axis fell in a pass of the copy -until the copy lands
   * again on a byte it already copied to, which may be in the next frame-: the box of the bitmap they reached, from the
   * leftmost column (0-31) and the topmost line of pixels (0-191) to the rightmost and the lowest, with the value the cell
   * held at its last copy in the pass, and the frame of the first copy of the pass. One for each pass that landed otherwise
   * than the last one of that cell.
   */
  record Landed(int frame, int cell, int value, int column, int line, int right, int bottom) {
    /** a box of one byte. */
    public Landed(int frame, int cell, int value, int column, int line) {
      this(frame, cell, value, column, line, column, line);
    }
  }

  /** where the cells that arrive only as squares landed, when the trace followed the keys; none otherwise. */
  default java.util.List<Landed> landed() {
    return java.util.List.of();
  }

  /**
   * What those bytes of memory held, whoever wrote them: {@code {frame, value of each}}, one for each frame that found
   * any of them changed, in order. Empty when the trace cannot replay.
   */
  default java.util.List<int[]> heldBy(int... cells) {
    return java.util.List.of();
  }

  /**
   * A frame as it began: the keys the game was told were held during the one before ({@link Keys}), what the bytes
   * asked about held, and whether the game read the keys at all in that frame before ({@link Keys#read}): a frame
   * with no read says nothing of the keys, not that they were released.
   */
  record Played(long keys, int[] held, boolean read) {
    /** a frame whose keys were read: what was built before the reads were told. */
    public Played(long keys, int[] held) {
      this(keys, held, true);
    }
  }

  /** Every frame played, with those bytes of memory. Empty when the trace cannot replay. */
  default java.util.List<Played> playedWith(int... cells) {
    return java.util.List.of();
  }

  record Edge(int src, int dst, String role, long count, String label) {
    /** without a label: the walks that only follow the graph do not need it. */
    public Edge(int src, int dst, String role, long count) {
      this(src, dst, role, count, "");
    }

    /**
     * EL CANAL POR EL QUE VIAJO EL VALOR: un registro ({@code A}, {@code IXL}, {@code F}) o
     * {@code MEM}. Es la primera mitad de {@link #label}, que se escribe {@code "H:ADDR"}.
     * Vacio cuando la traza no lo dice —las escritas a mano suelen no decirlo—, y quien lo use
     * tiene que tratar ese vacio como "no hay canal", no como un registro sin nombre.
     */
    public String channel() {
      int colon = label == null ? -1 : label.indexOf(':');
      return label == null ? "" : colon < 0 ? label : label.substring(0, colon);
    }

    public boolean roleIs(String tag) {
      return role != null && role.contains(tag);
    }
  }
}
