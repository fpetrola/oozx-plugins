package com.fpetrola.z80.scenario;

import com.fpetrola.z80.method.Capture;
import com.fpetrola.z80.method.Trace;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NavigableSet;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * A TRACE WRITTEN BY HAND, for the techniques that read the recording: the sites that read and write
 * memory, the dataflow edges with their role, the control flow with its counts, what each site is
 * (its equation), what a compare compares against, and the loaded image. Only what a test declares
 * exists; everything else is empty.
 */
final class TraceStub implements Trace {
  private final List<Site> reads = new ArrayList<>();
  private final Map<Integer, Site> writes = new TreeMap<>();
  private final Map<Integer, List<Edge>> edges = new TreeMap<>(), cfg = new TreeMap<>();
  private final Map<Integer, String> equations = new TreeMap<>(), routines = new TreeMap<>();
  private final Map<Integer, Integer> compares = new TreeMap<>(), bytes = new TreeMap<>();
  private final List<Bulk> bulks = new ArrayList<>();
  private final TreeSet<Integer> written = new TreeSet<>();
  private final Map<Integer, Sample> samples = new TreeMap<>();

  TraceStub read(int pc, int lo, int hi, long count) {
    reads.add(new Site(pc, lo, hi, count, 0, 255));
    return this;
  }

  /** a read site whose values matter, not only where it read */
  TraceStub read(int pc, int lo, int hi, long count, int valMin, int valMax) {
    reads.add(new Site(pc, lo, hi, count, valMin, valMax));
    return this;
  }

  TraceStub write(int pc, int lo, int hi, long count) {
    writes.put(pc, new Site(pc, lo, hi, count, 0, 255));
    return this;
  }

  TraceStub edge(int src, int dst, String role) {
    edges.computeIfAbsent(src, k -> new ArrayList<>()).add(new Edge(src, dst, role, 1, "A:" + role));
    return this;
  }

  /** control flow from one site to the next, taken {@code count} times */
  TraceStub flow(int src, int dst, long count) {
    cfg.computeIfAbsent(src, k -> new ArrayList<>()).add(new Edge(src, dst, "CFG", count));
    return this;
  }

  TraceStub is(int pc, String equation) {
    equations.put(pc, equation);
    return this;
  }

  TraceStub in(int pc, String routine) {
    routines.put(pc, routine);
    return this;
  }

  TraceStub compares(int pc, int value) {
    compares.put(pc, value);
    return this;
  }

  TraceStub bulk(int pc, int src, int dst, int length) {
    bulks.add(new Bulk(pc, 1, src, src, dst, dst, length, length));
    return this;
  }

  /** a copy run {@code count} times whose source travelled over [srcMin..srcMax] */
  TraceStub copies(int pc, long count, int srcMin, int srcMax, int dstMin, int dstMax, int length) {
    bulks.add(new Bulk(pc, count, srcMin, srcMax, dstMin, dstMax, length, length));
    return this;
  }

  /** the loaded image: these bytes from {@code at} on, never written by the run */
  TraceStub image(int at, int... values) {
    for (int i = 0; i < values.length; i++) bytes.put(at + i, values[i]);
    return this;
  }

  /** the addresses a read site touched, one by one, as the capture's sample keeps them */
  TraceStub sampled(int pc, int... addresses) {
    List<int[]> pairs = new ArrayList<>();
    for (int a : addresses) pairs.add(new int[] {a, 0});
    samples.put(pc, new Sample(pc, pairs, false));
    return this;
  }

  /** a sample whose VALUES matter: one pair per value, all at the same address */
  TraceStub valued(int pc, int... values) {
    List<int[]> pairs = new ArrayList<>();
    for (int v : values) pairs.add(new int[] {pc, v});
    samples.put(pc, new Sample(pc, pairs, false));
    return this;
  }

  /** a provenance edge carried on a channel (a register, or MEM) */
  TraceStub edge(int src, int dst, String channel, String role) {
    edges.computeIfAbsent(src, k -> new ArrayList<>()).add(new Edge(src, dst, role, 1, channel + ":" + role));
    return this;
  }

  /** a sample the capture truncated: the addresses it kept, and the mark that there were more */
  TraceStub sampledPartly(int pc, int... addresses) {
    List<int[]> pairs = new ArrayList<>();
    for (int a : addresses) pairs.add(new int[] {a, 0});
    samples.put(pc, new Sample(pc, pairs, true));
    return this;
  }

  public Sample readSample(int pc) {
    return samples.get(pc);
  }

  TraceStub writtenAt(int address) {
    written.add(address);
    return this;
  }

  public List<Site> reads() {
    return reads;
  }

  public Site readAt(int pc) {
    return reads.stream().filter(r -> r.pc() == pc).findFirst().orElse(null);
  }

  public Site writeAt(int pc) {
    return writes.get(pc);
  }

  public List<Site> writes() {
    return List.copyOf(writes.values());
  }

  public List<Edge> edgesOut(int pc) {
    return edges.getOrDefault(pc, List.of());
  }

  public List<Edge> edgesIn(int pc) {
    return edges.values().stream().flatMap(List::stream).filter(e -> e.dst() == pc).toList();
  }

  public List<Edge> cfgOut(int pc) {
    return cfg.getOrDefault(pc, List.of());
  }

  public String routineOf(int pc) {
    return routines.getOrDefault(pc, "$1");
  }

  public String equationOf(int pc) {
    return equations.getOrDefault(pc, "");
  }

  public Integer compareValue(int pc) {
    return compares.get(pc);
  }

  public List<Bulk> bulks() {
    return bulks;
  }

  public NavigableSet<Integer> sites() {
    TreeSet<Integer> all = new TreeSet<>(equations.keySet());
    reads.forEach(r -> all.add(r.pc()));
    all.addAll(writes.keySet());
    all.addAll(cfg.keySet());
    return all;
  }

  public Image image() {
    return new Image() {
      public boolean present() {
        return true;
      }

      public boolean written(int a) {
        return written.contains(a);
      }

      public int byteAt(int a) {
        return bytes.getOrDefault(a, 0);
      }
    };
  }

  Capture capture() {
    Trace t = this;
    return new Capture() {
      public int frames() {
        return 1000;
      }

      public List<Profile> profiles() {
        return List.of();
      }

      public Profile profile(int addr) {
        return null;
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

      public Trace trace() {
        return t;
      }
    };
  }
}
