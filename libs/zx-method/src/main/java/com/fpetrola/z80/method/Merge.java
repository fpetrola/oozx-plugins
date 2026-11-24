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

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

/**
 * SEVERAL RECORDINGS OF THE SAME GAME, AS ONE CAPTURE. One recording walks the whole game but
 * the player dies twice; another is short but dies every way there is. Neither alone shows the
 * game, and re-recording a single perfect session is not a thing anyone can do on demand.
 *
 * <p>The model is <b>concatenation, not superposition</b>: the result is what the capture would
 * have looked like if the player had played the first session and then the second, in one
 * sitting. Everything that is a COUNT adds up; everything that is a DATE gets shifted into the
 * concatenated timeline. That is the only reading under which the frame ranges the techniques
 * reason with stay true statements about something that actually happened.
 *
 * <p>Because this is composition over the port, the fifteen techniques do not learn a thing:
 * they keep receiving one {@link Capture}. That is the whole reason the merge lives here and
 * not in the sqlite adapter.
 *
 * <h2>The trap, which is not obvious</h2>
 *
 * <p>Two ids in this schema are <b>interned per database</b>: the read-set ids that
 * {@link #leaves(int)} resolves, and the instance slots. Set 7 of one recording and set 7 of
 * the other are different sets. Concatenating rows without renumbering silently hands a
 * technique the leaves of the wrong set - it does not fail, it answers something plausible and
 * wrong. So each recording gets its set ids displaced past every id the previous one used, and
 * {@link #leaves(int)} routes each query back to the recording it came from.
 *
 * <p>Routine and memory addresses are NOT renumbered, and that is the point of merging at all:
 * it is the same binary, so {@code $8dd3} is the same routine in both.
 *
 * <h2>What this DISTORTS, said out loud</h2>
 *
 * <ul>
 *   <li><b>Cadence.</b> A cell written on every frame of a 2.000 frame session and never
 *       touched in a 16.000 frame one reads as written on 12% of frames. The dilution is real,
 *       it is what a player who stopped touching that thing would produce, and it is why
 *       cadence claims should be read against the merged {@link #frames()} and not against
 *       either session's.</li>
 *   <li><b>The before/during/after partition.</b> Each session has its own title screen, so the
 *       second one's "before" lands in the middle of the merged timeline. A technique that
 *       splits the timeline in three windows sees the seam as gameplay.</li>
 *   <li><b>Events are concatenated, never coalesced, but instances ARE.</b> The asymmetry is
 *       deliberate. An event row is an OBSERVATION - this happened this many times in this
 *       window - so two rows are two true statements and folding them would produce a range
 *       spanning the seam, covering time in which the event did not happen. An instance is an
 *       IDENTITY claim about a memory range, and the same object at the same base with the same
 *       stride is the same object in both sessions: its slot number is a per-database name and
 *       nothing more. Keeping both rows does not corroborate the object, it invents a second
 *       one at the same address - and the run says so out loud, because the contradiction
 *       invariant fires on two proven instances over the same range. Coalescing takes the hull
 *       of the two lifetimes, which is the one place this merge states something slightly
 *       stronger than what was seen: the object is claimed alive across the seam.</li>
 * </ul>
 *
 * <p><b>The trace is not merged.</b> It is taken from the first recording that has one. Traces
 * are keyed by program address and would union cleanly in structure, but their compare values
 * and their branch counts are per-session and can disagree; merging them is its own job with
 * its own verification, and pretending otherwise here would bury a second computation inside a
 * composition.
 */
public final class Merge {
  private Merge() {
  }

  /**
   * The recordings as one, in the order given: that order IS the timeline, so the first
   * argument is the session that happened first.
   */
  public static Capture of(List<Capture> captures) {
    List<Capture> parts = captures.stream().filter(java.util.Objects::nonNull).toList();
    if (parts.isEmpty())
      throw new IllegalArgumentException("there is no capture to merge");
    return parts.size() == 1 ? parts.get(0) : new Merged(parts);
  }

  public static Capture of(Capture... captures) {
    return of(List.of(captures));
  }

  /** how far each recording's frames and interned ids are displaced. */
  private record Shift(int frames, int sets, int slots) {
  }

  private static final class Merged implements Capture {
    private final List<Capture> parts;
    private final List<Shift> shifts = new ArrayList<>();
    private final int frames;
    private final Map<Integer, Profile> profiles = new LinkedHashMap<>();
    private final List<Event> events = new ArrayList<>();
    private final List<Event> pieces = new ArrayList<>();
    private final List<Access> accesses = new ArrayList<>();
    private final List<Instance> instances = new ArrayList<>();
    private final Map<String, Integer> instanceAt = new LinkedHashMap<>();
    private final List<Struct> structs = new ArrayList<>();
    private final Map<Integer, Values> values = new LinkedHashMap<>();
    private final LinkedHashSet<Canvas> canvas = new LinkedHashSet<>();
    private final Map<String, Port> ports = new LinkedHashMap<>();
    /** EL CATALOGO DE LAS DOS. Sin esto, Merged heredaba el default de Capture -- lista vacia --
     *  y unir grabaciones tiraba el catalogo de ambas EN SILENCIO. Medido en JSW: la hoja de una
     *  sola grabacion publica 346 graficos y con --and la seccion `graphic` salia en 0, con ella
     *  1.126 hechos menos, aunque veinte secciones ganaban cobertura. Unir es la forma
     *  documentada de sumar cobertura: no puede costar el catalogo.
     *  Por base: dos grabaciones del mismo juego catalogan el mismo grafico, y la primera manda
     *  igual que con las instancias -- su numeracion es la que abre la linea de tiempo unida. */
    private final Map<Integer, Graphic> graphics = new LinkedHashMap<>();
    /** las huellas y los origenes son FECHADOS: viajan corridos como los eventos. */
    private final List<Shape> shapes = new ArrayList<>();
    private final List<Origin> origins = new ArrayList<>();
    /** las refutaciones y los snapshot moves son RANGOS: no tienen fecha que correr. */
    private final LinkedHashSet<Arbitration> arbitrations = new LinkedHashSet<>();
    private final LinkedHashSet<SnapshotMove> snapshotMoves = new LinkedHashSet<>();
    private final Map<String, Integer> grain;
    private final Trace trace;
    private final Trace deaths;

    Merged(List<Capture> parts) {
      this.parts = parts;
      int frame = 0;
      int set = 0;
      int slot = 0;
      Trace found = null;
      LinkedHashSet<Struct> uniqueStructs = new LinkedHashSet<>();
      for (Capture part : parts) {
        Shift shift = new Shift(frame, set, slot);
        shifts.add(shift);
        for (Event e : part.events())
          events.add(shifted(e, shift));
        for (Event e : part.pieces())
          pieces.add(shifted(e, shift));
        for (Shape h : part.shapes())
          shapes.add(shifted(h, shift));
        for (Origin o : part.origins())
          origins.add(shifted(o, shift));
        for (Access a : part.accesses())
          accesses.add(new Access(a.base(), a.n(), a.count(), a.writes(), a.offsets(),
              a.routine(), a.frameFirst() + frame, a.frameLast() + frame));
        Map<String, Integer> seenHere = new LinkedHashMap<>();
        for (Instance i : part.instances()) {
          // the same base and stride seen AGAIN in a later recording is the same object, not a
          // second one at the same address; within one recording every row stands on its own
          String key = i.base() + ":" + i.stride() + ":"
              + seenHere.merge(i.base() + ":" + i.stride(), 1, Integer::sum);
          Instance moved = new Instance(i.slot() + slot, i.base(), i.stride(),
              i.frameFirst() + frame, i.frameLast() + frame, i.events(), i.graphics());
          Integer at = instanceAt.get(key);
          if (at == null) {
            instanceAt.put(key, instances.size());
            instances.add(moved);
          } else {
            instances.set(at, hull(instances.get(at), moved));
          }
        }
        uniqueStructs.addAll(part.structs());
        canvas.addAll(part.canvas());
        for (Port o : part.ports())
          // the same routine touching the same port in both sessions: the times add up and the
          // bits OR, because a bit that changed in either session is a bit that changes
          ports.merge(o.routine() + ":" + o.port() + ":" + o.out(), o, (a, b) ->
              new Port(a.routine(), a.port(), a.out(), a.times() + b.times(),
                  a.bitsSeen() | b.bitsSeen(), a.bitsChanging() | b.bitsChanging()));
        for (Values v : part.values())
          values.merge(v.addr(), v, Merged::union);
        for (Profile p : part.profiles())
          profiles.merge(p.addr(), shifted(p, frame), Merged::add);
        if (found == null)
          found = part.trace();
        frame += part.frames();
        set += highestSetIn(part) + 1;
        slot += highestSlotIn(part) + 1;
      }
      this.frames = frame;
      this.trace = found;
      this.structs.addAll(uniqueStructs);
      for (Capture p : parts)
        for (Graphic g : p.graphics())
          graphics.putIfAbsent(g.base(), g);
      for (Capture p : parts) {
        arbitrations.addAll(p.arbitrations());
        snapshotMoves.addAll(p.snapshotMoves());
      }
      this.deaths = parts.stream().map(Capture::deaths).filter(java.util.Objects::nonNull)
          .findFirst().orElse(null);
      this.grain = agreedGrain(parts);
    }

    /**
     * EL GRANO SOLO SOBREVIVE SI LAS PARTES COINCIDEN. Una tecnica que razona sobre el grano
     * razona sobre TODAS las filas, y dos grabaciones comprimidas distinto no tienen un grano:
     * tienen dos. La clave en la que difieren se cae, que es como Capture ya escribe "no se
     * sabe" -- y es distinto de saberlo.
     */
    private static Map<String, Integer> agreedGrain(List<Capture> parts) {
      Map<String, Integer> agreed = new LinkedHashMap<>();
      LinkedHashSet<String> disputed = new LinkedHashSet<>();
      for (Capture p : parts)
        p.grain().forEach((k, v) -> {
          Integer had = agreed.putIfAbsent(k, v);
          if (had != null && !had.equals(v))
            disputed.add(k);
        });
      disputed.forEach(agreed::remove);
      return Map.copyOf(agreed);
    }

    /**
     * The values one cell took in the two sessions, as ONE set. This is the merge at its most
     * literal: the masks are OR-ed, so {@code distinct} is the popcount of the union and not the
     * sum -a cell that took {0,1} in both sessions took two values, not four- while the change
     * counts, which ARE counts, add up.
     */
    private static Values union(Values a, Values b) {
      byte[] mask = null;
      if (a.mask() != null && a.mask().length == 32 && b.mask() != null
          && b.mask().length == 32) {
        mask = new byte[32];
        for (int i = 0; i < 32; i++)
          mask[i] = (byte) (a.mask()[i] | b.mask()[i]);
      }
      int distinct = 0;
      if (mask != null)
        for (byte x : mask)
          distinct += Integer.bitCount(x & 0xff);
      else
        // with no masks to OR there is no honest union, so the wider of the two is kept: it is
        // the only answer that never claims a cell took fewer values than it was seen taking
        distinct = Math.max(a.distinct(), b.distinct());
      return new Values(a.addr(), distinct, Math.min(a.min(), b.min()),
          Math.max(a.max(), b.max()), a.upOnes() + b.upOnes(), a.downOnes() + b.downOnes(),
          a.changes() + b.changes(), mask == null ? a.mask() : mask);
    }

    /**
     * One object seen in both sessions: its lifetime is the hull of the two and its events add
     * up. The slot kept is the FIRST recording's, because a name has to be stable and the
     * earlier session is the one whose numbering the merged timeline starts with.
     */
    private static Instance hull(Instance a, Instance b) {
      LinkedHashSet<Integer> graphics = new LinkedHashSet<>(a.graphics());
      graphics.addAll(b.graphics());
      return new Instance(a.slot(), a.base(), a.stride(),
          Math.min(a.frameFirst(), b.frameFirst()), Math.max(a.frameLast(), b.frameLast()),
          a.events() + b.events(), List.copyOf(graphics));
    }

    /**
     * The two profiles of one address, added: counts sum, and the dates are the LATEST ones in
     * the concatenated timeline - which, because the parts arrive in order, means the later
     * recording wins whenever it wrote the cell at all.
     */
    private static Profile add(Profile a, Profile b) {
      boolean laterWrote = b.writes() > 0;
      return new Profile(a.addr(), a.writes() + b.writes(), a.reads() + b.reads(),
          laterWrote ? b.lastWrite() : a.lastWrite(),
          laterWrote ? b.lastWriteInferred() : a.lastWriteInferred(),
          laterWrote ? b.lastWriter() : a.lastWriter());
    }

    /** a date of -1 means "never": it must not be dragged into the merged timeline. */
    private static Profile shifted(Profile p, int frame) {
      return new Profile(p.addr(), p.writes(), p.reads(), date(p.lastWrite(), frame),
          date(p.lastWriteInferred(), frame), p.lastWriter());
    }

    private static int date(int value, int frame) {
      return value < 0 ? value : value + frame;
    }

    private static Event shifted(Event e, Shift s) {
      return new Event(e.gfxBase(), e.bytes(), e.count(), e.screenLo(), e.dirSet() + s.sets(),
          e.coreSet() + s.sets(), e.routine(), e.parentRoutine(), e.frameFirst() + s.frames(),
          e.frameLast() + s.frames());
    }

    private static Shape shifted(Shape h, Shift s) {
      return new Shape(h.gfxBase(), h.screenLo(), h.screenHi(), h.bytes(), h.routine(),
          h.frame() + s.frames(), h.writeOrder());
    }

    private static Origin shifted(Origin o, Shift s) {
      return new Origin(o.frame() + s.frames(), o.screenLo(), o.screenHi(), o.bytes(),
          o.routine(), o.writeOrder(), o.gfxBase(), o.addrs());
    }

    private static int highestSetIn(Capture part) {
      int max = 0;
      for (Event e : part.events())
        max = Math.max(max, Math.max(e.dirSet(), e.coreSet()));
      for (Event e : part.pieces())
        max = Math.max(max, Math.max(e.dirSet(), e.coreSet()));
      return max;
    }

    private static int highestSlotIn(Capture part) {
      int max = 0;
      for (Instance i : part.instances())
        max = Math.max(max, i.slot());
      return max;
    }

    public int frames() {
      return frames;
    }

    public List<Profile> profiles() {
      return List.copyOf(profiles.values());
    }

    public Profile profile(int addr) {
      Profile p = profiles.get(addr);
      return p == null ? new Profile(addr, 0, 0, -1, -1, -1) : p;
    }

    public List<Event> events() {
      return List.copyOf(events);
    }

    /** the set id says which recording interned it, and the query goes back to that one. */
    public int[] leaves(int set) {
      for (int i = shifts.size() - 1; i >= 0; i--)
        if (set >= shifts.get(i).sets())
          return parts.get(i).leaves(set - shifts.get(i).sets());
      return new int[0];
    }

    public List<Access> accesses() {
      return List.copyOf(accesses);
    }

    public List<Instance> instances() {
      return List.copyOf(instances);
    }

    public List<Struct> structs() {
      return List.copyOf(structs);
    }

    public List<Graphic> graphics() {
      return List.copyOf(graphics.values());
    }

    public List<Shape> shapes() {
      return List.copyOf(shapes);
    }

    public List<Origin> origins() {
      return List.copyOf(origins);
    }

    public List<Arbitration> arbitrations() {
      return List.copyOf(arbitrations);
    }

    public List<SnapshotMove> snapshotMoves() {
      return List.copyOf(snapshotMoves);
    }

    public Map<String, Integer> grain() {
      return grain;
    }

    /** la primera grabacion que traiga muertes manda: la linea de tiempo la abre ella. */
    public Trace deaths() {
      return deaths;
    }

    public boolean hasPieces() {
      return parts.stream().anyMatch(Capture::hasPieces);
    }

    public List<Event> pieces() {
      return List.copyOf(pieces);
    }

    public List<Values> values() {
      return List.copyOf(values.values());
    }

    /**
     * The EARLIEST first write, not the latest: the recordings arrive in order, so the first one
     * that wrote the cell at all is the one that wrote it first. This is the mirror of the rule
     * for {@code lastWrite}, and it has to be, or a cell initialised in both sessions would
     * report having been initialised the second time.
     */
    public int firstWrite(int addr) {
      for (int i = 0; i < parts.size(); i++) {
        int at = parts.get(i).firstWrite(addr);
        if (at >= 0)
          return at + shifts.get(i).frames();
      }
      return -1;
    }

    public List<Canvas> canvas() {
      return List.copyOf(canvas);
    }

    public List<Port> ports() {
      return List.copyOf(ports.values());
    }

    public Trace trace() {
      return trace;
    }
  }
}
