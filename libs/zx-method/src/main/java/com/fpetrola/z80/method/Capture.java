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

/**
 * THE INPUT PORT: what the capture observed, in the vocabulary of the method rather than that
 * of the database. A technique asks "how many times was this address written?" and "which
 * leaves does this event's set have?"; it does not know that on the other side there is
 * SQLite, little-endian short blobs, or a column that older captures do not have.
 *
 * <p>Schema tolerance lives on the adapter side and is resolved ONCE: here an old capture
 * simply looks like a capture with {@code reads == 0} and {@code lastWrite == -1}, which is
 * exactly what a technique needs to know. Before this it was written once per class that
 * opened the database, and each one wrote it its own way.
 *
 * <p>The raw facts are those of phases 0-3 of {@code doc/arquitectura/cadena/FASES-CERTEZA.md}: the per-address
 * profile, the draw events with their leaf sets, and the accesses with their offset pattern.
 * Everything else -zones, roles, cores, instances- is DEDUCED, so it does not come in through
 * the port: it comes out of a technique and goes onto the blackboard.
 */
public interface Capture {
  /** the highest frame the capture saw: the time axis of everything that gets claimed. */
  int frames();

  /**
   * A recording where the player DIES, as a second observation ({@code --deaths}). The main
   * recording of a well-played game never shows what contact costs; the mortal-contact chain
   * can only be measured where lives are lost. Null when none is attached.
   */
  default Trace deaths() {
    return null;
  }

  /**
   * The game over time, tick by tick: the keys it read and what memory and the screen held. Null
   * when this capture carries none, and the techniques that read it answer {@code noData}.
   */
  default Timeline timeline() {
    return null;
  }

  /** one row per address the capture has something to say about (written or read). */
  List<Profile> profiles();

  /** never null: an address nothing is known about returns zeros. */
  Profile profile(int addr);

  List<Event> events();

  /** the leaves of an interned set, or an empty array when the set is not there. */
  int[] leaves(int set);

  List<Access> accesses();

  /**
   * A run that has ONLY the other pipeline's observation: no semantic capture at all. The
   * techniques that read the capture answer {@code noData} and the ones that read the trace
   * run, which is exactly what the two ports are for - and it is also how a trace can be
   * analysed before its semantic capture exists.
   */
  static Capture onlyTrace(Trace trace) {
    return new Capture() {
      public Trace trace() {
        return trace;
      }

      public int frames() {
        return 0;
      }

      public List<Profile> profiles() {
        return List.of();
      }

      public Profile profile(int addr) {
        return new Profile(addr, 0, 0, -1, -1, -1);
      }

      public List<Event> events() {
        return List.of();
      }

      public int[] leaves(int set) {
        return new int[0];
      }

      public List<Access> accesses() {
        return List.of();
      }

      public List<Instance> instances() {
        return List.of();
      }
    };
  }

  /**
   * LA MISMA CAPTURA, DELEGANDO TODO. Un envoltorio existe para cambiar UNA respuesta, y las
   * demas tienen que pasar de largo -- pero Capture tiene puertos que son {@code default} y
   * devuelven vacio, asi que el que se olvida de reenviar uno no falla: contesta "no hay", que
   * es una respuesta legitima. Medido en JSW: con {@code --and} la captura es un {@code Merged},
   * {@code withTrace} caia por aca, y la seccion `graphic` salia 0 de 346 con exit code 0.
   *
   * <p>Por eso la lista de reenvios vive en UN solo lugar y {@code CaptureWrapperTest} la
   * verifica por reflexion: un puerto nuevo en Capture queda cubierto el dia que se escribe.
   */
  abstract class Delegating implements Capture {
    protected final Capture base;

    protected Delegating(Capture base) {
      this.base = base;
    }

    public Trace trace() {
      return base.trace();
    }

    public Trace deaths() {
      return base.deaths();
    }

    public Timeline timeline() {
      return base.timeline();
    }

    public int frames() {
      return base.frames();
    }

    public List<Profile> profiles() {
      return base.profiles();
    }

    public Profile profile(int addr) {
      return base.profile(addr);
    }

    public List<Event> events() {
      return base.events();
    }

    public int[] leaves(int set) {
      return base.leaves(set);
    }

    public List<Access> accesses() {
      return base.accesses();
    }

    public List<Instance> instances() {
      return base.instances();
    }

    public List<Struct> structs() {
      return base.structs();
    }

    public boolean hasPieces() {
      return base.hasPieces();
    }

    public List<Event> pieces() {
      return base.pieces();
    }

    public List<Values> values() {
      return base.values();
    }

    public int firstWrite(int addr) {
      return base.firstWrite(addr);
    }

    public List<Canvas> canvas() {
      return base.canvas();
    }

    public List<Port> ports() {
      return base.ports();
    }

    public List<Graphic> graphics() {
      return base.graphics();
    }

    public List<Shape> shapes() {
      return base.shapes();
    }

    public List<Origin> origins() {
      return base.origins();
    }

    public List<Arbitration> arbitrations() {
      return base.arbitrations();
    }

    public List<SnapshotMove> snapshotMoves() {
      return base.snapshotMoves();
    }

    public Map<String, Integer> grain() {
      return base.grain();
    }
  }

  /** A run that has only the game over time: the techniques that read the timeline run, the rest answer noData. */
  static Capture ofTimeline(Timeline timeline) {
    return new Delegating(onlyTrace(null)) {
      public Timeline timeline() {
        return timeline;
      }
    };
  }

  /**
   * THE SAME CAPTURE WITH A TRACE ATTACHED, whatever the capture is. The sqlite adapter has its
   * own {@code withTrace} because it can push the trace down; this one works for any capture -
   * a merge of several recordings, a stub in a test - and without it, attaching a trace to
   * anything the adapter did not build silently throws the capture away.
   */
  static Capture attaching(Capture base, Trace trace) {
    return new Delegating(base) {
      public Trace trace() {
        return trace;
      }
    };
  }

  /**
   * LA GRABACION DONDE EL JUGADOR MUERE, colgada de una captura cualquiera. El adaptador sqlite
   * tiene su propio {@code withDeaths}; sin esto, {@code --deaths} sobre una union se descartaba
   * sin decir nada y con el se caian cuatro escalones -- lethal_tile, lives, player_field y la
   * cadena de muerte -- que se leen como una regresion del cambio que uno acaba de hacer.
   */
  static Capture attachingDeaths(Capture base, Trace deaths) {
    return new Delegating(base) {
      public Trace deaths() {
        return deaths;
      }
    };
  }

  /**
   * The OTHER observation of the same run, when it is there: the trace pipeline. Null is the
   * normal case -most runs have only the semantic capture- and a technique that needs it
   * answers {@code noData}, exactly like one that needs a column an old capture does not have.
   *
   * <p>It hangs off the capture rather than being a second parameter everywhere because the
   * two are observations of the SAME execution, and because a technique that does not need it
   * should not have to mention it.
   */
  default Trace trace() {
    return null;
  }

  /**
   * The structs a previous run left proposed: base, end, stride and how many slots. Like the
   * instances, they are a previous DEDUCTION and not a raw fact, and they come in through the
   * port for the same reason - phase 4 re-reads what the build left in the capture.
   */
  default List<Struct> structs() {
    return List.of();
  }

  /**
   * Does the capture carry the EXACT pieces per event ({@code draw_pieces}) instead of only the
   * aggregated ones? A capture that has them lets a technique read one event's core without the
   * blur that aggregation adds; one that does not falls back to the events, which is the older
   * and coarser answer.
   */
  default boolean hasPieces() {
    return false;
  }

  /**
   * The exact pieces, when the capture has them: one row per raw event before aggregating.
   * Only {@code coreSet} and {@code routine} are filled, which is what they are read for.
   */
  default List<Event> pieces() {
    return List.of();
  }

  /**
   * WHAT VALUES EACH CELL TOOK, when the capture recorded them. Everything else in this port
   * measures FREQUENCY -how many times, when, by whom- which says where the state lives but not
   * what each cell IS. A flag is a cell with two values, a counter is one that advances by one,
   * a pointer is one whose values land in another zone: all three are claims about the value.
   *
   * <p>Empty on a capture that predates {@code mem_values}, which reads as "nothing to say about
   * values" - and the technique that needs them answers {@code noData} with that reason.
   */
  default List<Values> values() {
    return List.of();
  }

  /**
   * The frame of the FIRST write, or -1 when the capture does not date it. It is NOT the same
   * question as {@link Profile#lastWrite()} and the difference is measured: in a replay with
   * deaths, the last write of the lives counter is the last decrement, not the 7 the game
   * started with. Asking which cells were initialised at a mode boundary needs the first one.
   */
  default int firstWrite(int addr) {
    return -1;
  }

  /**
   * THE CANVAS THE CAPTURE DECLARES it draws on. It is asked rather than inferred because
   * inferring it failed three times: the ranges in {@code draw_events} are indices RELATIVE to
   * the base and not addresses; the last writer of a screen byte is the bulk copy and not the
   * routine that drew it (0% hits); and in three of the four games the composition buffer is
   * never discovered at all.
   */
  default List<Canvas> canvas() {
    return List.of();
  }

  /**
   * WHO TOUCHES WHICH PORT, and with which bits. Empty on a capture that did not record IN/OUT -
   * which was every capture until recently, and is why three things could not be deduced at all,
   * the most asked-for of them being WHO THE PLAYER IS.
   */
  default List<Port> ports() {
    return List.of();
  }

  /**
   * A routine touching a port: how many times, which bits it ever saw and which ones CHANGE.
   * The changing ones are what matters - a routine always writing the same border colour is not
   * painting the border, it set it once.
   */
  record Port(int routine, int port, boolean out, long times, int bitsSeen, int bitsChanging) {
  }

  /** where the game draws and how many bytes of pixels: the attributes hang off the same base. */
  record Canvas(int base, int bytes) {
  }

  /**
   * The values one cell took. {@code mask} is the compact form -one bit per possible byte- and
   * nothing outside this record should look at its bytes: {@link #all()} and {@link #has(int)}
   * are the two questions worth asking.
   *
   * <p>{@code upOnes} and {@code downOnes} count the changes of exactly +1 and -1, which is the
   * predicate that separates a counter from a coordinate. Monotonicity does not: JSW's lives
   * counter is monotone in 86% of its changes and Willy's Y coordinate rises 98 times and falls
   * 40, so any loose cut keeps both. Counting only unit steps separates them on their own - the
   * Y does ZERO unit steps out of 138 changes, the lives do 6 out of 7.
   */
  record Values(int addr, int distinct, int min, int max, int upOnes, int downOnes, int changes,
                byte[] mask) {
    public boolean has(int value) {
      return mask != null && mask.length == 32 && (mask[value >>> 3] & (1 << (value & 7))) != 0;
    }

    /** the values it took, as a set: empty when the capture stored no mask. */
    public java.util.SortedSet<Integer> all() {
      java.util.SortedSet<Integer> out = new java.util.TreeSet<>();
      for (int v = 0; v < 256; v++)
        if (has(v))
          out.add(v);
      return out;
    }
  }

  /**
   * The instances a previous run left proposed. They are the ONLY thing in the port that is
   * not a raw fact but a previous deduction, and they come in anyway because phase 6
   * re-verifies what is ALREADY in the database, not what this run just deduced.
   */
  List<Instance> instances();

  /**
   * What is known about an address. {@code lastWrite == -1} means "written, but when is
   * unknown", which is NOT the same as "written while loading": with no date there is no alibi
   * and the address counts as state.
   *
   * <p><b>Two dates and not one</b>, and the difference is measured. {@code lastWrite} is what
   * the per-byte profile says, exactly; {@code lastWriteInferred} additionally takes the frame
   * of the patterned accesses that wrote the address, which is the fallback the memory
   * geography needs so an old capture without per-byte dates still separates load time from
   * play.
   *
   * <p>They were the same field for a while and it cost a wrong answer: the mode detector
   * counts the cells whose ONLY write happened on a given frame, and with the inferred date it
   * saw bursts that were not there -four boundaries instead of two on Emlyn, and 431 cells
   * where the exact count is 436. Whoever asks "when was this written" and whoever asks "was it
   * written before the game started" are not asking the same thing.
   */
  record Profile(int addr, int writes, int reads, int lastWrite, int lastWriteInferred,
                 int lastWriter) {
    public boolean neverWritten() {
      return writes == 0;
    }

    /** written, and the exact per-byte date says it happened on this frame. */
    public boolean writtenExactlyOn(int frame) {
      return writes > 0 && lastWrite == frame;
    }

    public boolean writtenBefore(int frame) {
      return writes > 0 && lastWriteInferred >= 0 && lastWriteInferred <= frame;
    }
  }

  /**
   * A drawing: the canvas writes of ONE invocation. {@code gfxBase == 0} means "this event had
   * no graphic", not "the graphic is in ROM" - taking it literally marked whole first pages as
   * a source of pixels.
   *
   * <p>{@code screenLo} is an OFFSET inside the display file (0..6911), not an address: the
   * capture works with screen-relative indices. Taking it as absolute left the feeding DAG
   * without a single value or dir edge, which is what used to happen.
   */
  record Event(int gfxBase, int bytes, int count, int screenLo, int dirSet, int coreSet,
               int routine, int parentRoutine, int frameFirst, int frameLast) {
    public boolean withoutGraphic() {
      return gfxBase <= 0;
    }
  }

  /**
   * The addresses one invocation touched, with its offset pattern already interned. Rows come
   * aggregated with their frame range and how many times they repeated, which is why the
   * temporal profile of a routine needs no new instrumentation: counting rows per window IS
   * the histogram.
   */
  record Access(int base, int n, int count, int writes, int[] offsets, int routine,
                int frameFirst, int frameLast) {
    public boolean readOnly() {
      return writes == 0;
    }
  }

  /** a struct proposed by the build: where it starts, where it ends, its stride and slots. */
  /**
   * A candidate structure, with WHAT ITS EXTENT RESTS ON. The extent is not measured, it is
   * built by chaining adjacent, aligned candidates, so losing one link does not cost that
   * link's evidence - it costs everything that came after it. {@code links} is how many were
   * chained and {@code minLinkVotes} the votes of the WEAKEST of them, which is the number
   * the total hides: a struct of 1548 votes over 15 links can rest on a link with one.
   *
   * <p>Measured on Emlyn, and the same on both recordings: 93% of the structs that come from
   * more than one link depend on one with a single vote. That is why the same game gives a
   * different extent on a different recording, and why the number has to travel.
   */
  /**
   * A CATALOGUED GRAPHIC: where it starts, how many bytes it is, and HOW WIDE. The width is the
   * one thing neither pipeline can deduce -- a run sees the bytes reaching the screen, not the
   * shape they were meant to have -- and without it a sprite table can only be drawn at a
   * default width, which is how a catalogue of 16px sprites comes out looking like noise.
   *
   * <p>It travels INSIDE the recording, in the {@code sprites_found} table {@code TaintDiscover}
   * leaves in the same database, and the width comes from the kind: 8px is what the hardware
   * gives a UDG for free, 16px is what the sprite of these games draws. It used to come from
   * {@code doc/catalogo-<game>.md} so a person could correct a width by hand, and that cost two
   * measured things -- a new capture OVERWRITES the file a later run consumes, and merging two
   * recordings had one catalogue for both -- while nobody ever corrected one: across the eight
   * catalogues in the repo, every single stride is {@code kind == fondo ? 1 : 2}.
   *
   * <p>Which leaves the width as the weakest thing here, and {@link
   * com.fpetrola.z80.method.techniques.SpriteShape} is the answer: it MEASURES the footprint
   * from where one call of the drawing routine landed on the glass.
   */
  record Graphic(int base, int bytes, int bytesPerRow, String kind, long times) {
    /** how many character cells wide: what a UDG array needs. */
    public int cellsWide() {
      return Math.max(1, bytesPerRow);
    }
  }

  /**
   * ONE PIECE'S FOOTPRINT ON THE GLASS: which graphic, how many bytes it put down, the lowest and
   * highest offset of the display file it reached, and WHEN — which frame, which routine, and
   * where in the run's write order.
   *
   * <p>The two ends carry the shape of the PIECE, because the screen is not laid out linearly and
   * a block of W by H bytes leaves a span almost no other shape of the same byte count leaves.
   * The three timing fields carry something the span cannot: <b>which pieces were the same
   * drawing</b>. A game that draws a row at a time leaves one of these per row, and until the
   * rows can be put back together the honest answer about its sprites is "3 bytes by 1 row".
   *
   * <p>Frame and routine are the invocation as closely as the capture records it. They are not
   * the invocation: JSW's sprite routine draws the row of remaining lives with seven calls in one
   * frame, and by this key those seven are one. The write order is what separates them again —
   * see {@code SpriteShape}, which walks the pieces in it.
   *
   * <p>{@link Event} keeps only the low end because nothing needed the other one until the shape
   * did. Adding the field there would have touched every construction of it in the chain, and a
   * record about the same rows under a name of its own costs nothing.
   */
  /**
   * WHAT THE CALL CUTTER READS. A game that draws a row at a time leaves one piece per row, and
   * putting the rows back together is the same problem whatever the pieces are being measured
   * FOR -- the shape they covered, the graphic they read, or the role they play. So the rule
   * lives once, in {@code Calls}, and everything that has a span and a place in time can be fed
   * to it.
   *
   * <p>Measured on Abu Simbel, which is why this exists: reading its pieces one at a time gives
   * 764 "graphics" of 2 and 3 bytes, because each piece is one row of a sprite and its origins
   * are that row's two bytes. Grouped into calls the rows rejoin.
   */
  interface Piece {
    int screenLo();

    int screenHi();

    int bytes();

    int frame();

    int routine();

    int writeOrder();
  }

  record Shape(int gfxBase, int screenLo, int screenHi, int bytes, int routine, int frame,
               int writeOrder) implements Piece {
    /** the shape before the timing travelled: every piece lands in one group, in file order. */
    public Shape(int gfxBase, int screenLo, int screenHi, int bytes, int routine) {
      this(gfxBase, screenLo, screenHi, bytes, routine, 0, 0);
    }

    int span() {
      return screenHi - screenLo;
    }
  }

  /** the footprint of each drawing; empty on a capture written before it was recorded. */
  default List<Shape> shapes() {
    return List.of();
  }

  /**
   * WHERE EACH DRAWING'S BYTES CAME FROM: the source addresses the value plane recorded, one
   * entry per drawing, un-aggregated.
   *
   * <p>This is the observation {@code gfxBase} is a CONCLUSION from. The producer decides which
   * graphic a drawing used by voting per byte against the catalogue, and until now that decision
   * travelled without its evidence: a consumer who disagreed had nothing to disagree with, and a
   * drawing whose graphic the catalogue never listed arrived as {@code gfxBase == 0} —
   * indistinguishable from a drawing with no origins at all.
   *
   * <p><b>Measured on JSW</b> (1500 frames): 1118 of 2466 drawings carry origins, 1071 carry a
   * catalogued graphic, and the graphic the producer chose falls inside the origins <b>964 times
   * out of 964</b> — the conclusion is fully recoverable from the observation. The other 154 are
   * the interesting ones: drawings with real origins and no catalogued graphic.
   *
   * <p>Empty unless the capture ran with {@code -Dsemantic.valset}: it costs one more leaf
   * expansion per canvas byte, and an absent list means nobody looked, not that nothing was
   * found.
   */
  default List<Origin> origins() {
    return List.of();
  }

  /**
   * The source addresses of one drawing, beside the graphic the producer concluded from them
   * ({@code gfxBase == 0} when it concluded none).
   *
   * @param addrs sorted, de-duplicated. There is no "core" here as there is for the dir plane: a
   *     32-byte sprite has 32 distinct source addresses, one per byte, so no address appears in
   *     80% of the bytes and a core would always come out empty.
   */
  record Origin(int frame, int screenLo, int screenHi, int bytes, int routine, int writeOrder,
                int gfxBase, int[] addrs) implements Piece {
  }

  /** the catalogued graphics; empty when the run has no catalogue attached. */
  default List<Graphic> graphics() {
    return List.of();
  }

  /**
   * WHAT THE SHADOW ARBITER REFUTED: a range whose bytes the local store and {@code mem[]}
   * disagreed on, with the measurement that caught it.
   *
   * <p>It is an OBSERVATION and not a deduction, which is why it comes in through this port
   * rather than being read where it is used. It is measured by a different run than the capture
   * -- the full-recording gate, with every write landing on both stores and every read comparing
   * -- exactly as the trace and the deaths recording are measured elsewhere and arrive here.
   * What turns it into a fact is a technique, like everything else.
   *
   * <p>Empty is the normal case: most games have no shadowed chain at all.
   */
  default List<Arbitration> arbitrations() {
    return List.of();
  }

  /** one refutation: the range, and the reproducible measurement that caught it. */
  record Arbitration(int lo, int hi, String caught) {
  }

  /**
   * WHAT THE RECORDING'S SNAPSHOT MOVES: a range whose bytes the re-seeding after the swap
   * changes, so a segment that declares itself already built would block the move and diverge.
   *
   * <p>Like the arbitration it is an OBSERVATION of another run -- measured with
   * {@code -Dzx.e1=report}, which compares what a zone's array holds at its first and second
   * {@code seed()} -- and like it, a technique is what turns it into a claim. Measured on JSW:
   * 99 bytes over 10 ranges, and 80 of the 99 are one of them.
   */
  default List<SnapshotMove> snapshotMoves() {
    return List.of();
  }

  /** one range the snapshot moves, and how many of its bytes differ. */
  record SnapshotMove(int lo, int hi, int bytes) {
  }

  /**
   * EL GRANO CON EL QUE LA CAPTURA COMPRIMIO: qué agregó, con qué piso de hoja, y con qué corte
   * llamó núcleo a un conjunto de hojas.
   *
   * <p>El productor puede comprimir y tiene que hacerlo — 130 millones de bytes dibujados no
   * entran crudos, y por eso la agregación existe. Lo que no puede es comprimir en silencio: una
   * técnica que razona sobre estas filas necesita saber SOBRE QUÉ GRANO razona, y el corte del
   * núcleo (las hojas presentes en ≥80% de los bytes de un evento) decide cuáles hojas son la
   * identidad y cuáles contaminación por solape — la clave de {@code deps}.
   *
   * <p>Vacío en una captura anterior a que esto se registrara, que se lee como "no se sabe con
   * qué grano", y es distinto de conocerlo.
   */
  default Map<String, Integer> grain() {
    return Map.of();
  }

  record Struct(int base, int end, int stride, int slots, int links, int minLinkVotes) {
    /** the shape before the fragility travelled, for captures written before it existed. */
    public Struct(int base, int end, int stride, int slots) {
      this(base, end, stride, slots, 0, 0);
    }

    /** whether anything is known about what the extent rests on. */
    public boolean fragilityKnown() {
      return links > 0;
    }
  }

  /** a per-object state record proposed by phase 4: base, stride and lifetime. */
  record Instance(int slot, int base, int stride, int frameFirst, int frameLast, long events,
                  List<Integer> graphics) {
    /** the shape before the catalogue travelled: an instance nobody linked to a graphic. */
    public Instance(int slot, int base, int stride, int frameFirst, int frameLast, long events) {
      this(slot, base, stride, frameFirst, frameLast, events, List.of());
    }

    /**
     * The ONE graphic all its draws used, or null when there are several or none. It is what
     * separates naming a slot {@code instance_k_of_$B} from naming it
     * {@code sprite_$G_instance_of_$B}: a slot that always draws the same thing IS that thing,
     * and one that cycles through eight is animating.
     */
    public Integer singleGraphic() {
      return graphics.size() == 1 ? graphics.get(0) : null;
    }

    /** the block it occupies: a {@code stride} of 0 reads as 1, the single byte case. */
    public int hi() {
      return base + Math.max(1, stride) - 1;
    }
  }
}
