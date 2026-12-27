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

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Arrays;
import java.util.Map;
import java.util.function.IntUnaryOperator;

/**
 * THE GAME OVER TIME, by its own clock: one sample per TICK -a turn of the game's main loop, taken
 * at the same point of every turn- with the keys the game read during it and the cells of 4000-FFFF
 * that changed, the display file among them. It is the other observation, next to the trace: nothing
 * about instructions, only what memory held and when, which is enough to ask how a value moves, what
 * moves with it and where the screen changes.
 *
 * <p>Sampling by the game's turn and not by the video frame is measured: a turn of Jet Set Willy
 * lasts 3 to 5 frames, and looked at frame by frame the screen changes where Willy's X says in 77%
 * of its changes; looked at turn by turn, in all of them.
 */
public final class Timeline {
  public static final int FROM = 0x4000, CELLS = 0x10000 - FROM;
  private static final int MAGIC = 0x5A585435;

  private final String clock;
  private final byte[] initial;
  private final long[] keys;
  private final int[] frames, from;
  private final char[] cells;
  private final byte[] values;
  private int[][] byCell;

  private Timeline(String clock, byte[] initial, long[] keys, int[] frames, int[] from, char[] cells, byte[] values) {
    this.clock = clock;
    this.initial = initial;
    this.keys = keys;
    this.frames = frames;
    this.from = from;
    this.cells = cells;
    this.values = values;
  }

  /** what marks a tick, in words: the report says it, since everything timed hangs off it. */
  /** The timeline as it was when only so many ticks had been played: what a map made while the game was going on was made from. */
  public Timeline first(int ticks) {
    int kept = Math.min(ticks, ticks());
    return new Timeline(clock, initial, Arrays.copyOf(keys, kept), Arrays.copyOf(frames, kept), Arrays.copyOf(from, kept + 1), Arrays.copyOf(cells, from[kept]), Arrays.copyOf(values, from[kept]));
  }

  /**
   * The same game with cells that held one value all along holding others: what was worked out of it, to be looked at as what a
   * cell of the game's holds.
   *
   * @param from the first of the cells, one after another
   * @param held of each, what it holds at the end of every tick
   */
  public Timeline holding(int from, int[][] held) {
    byte[] first = initial.clone();
    for (int cell = 0; cell < held.length; cell++)
      if (changesOf(from + cell).length > 0)
        throw new IllegalArgumentException(String.format("%04X did not hold one value", from + cell));
      else if (ticks() > 0)
        first[from + cell - FROM] = (byte) held[cell][0];
    int more = Arrays.stream(held).mapToInt(its -> (int) java.util.stream.IntStream.range(1, its.length).filter(tick -> its[tick] != its[tick - 1]).count()).sum(), count = 0;
    int[] starts = new int[ticks() + 1];
    char[] all = new char[cells.length + more];
    byte[] taken = new byte[all.length];
    for (int tick = 0; tick < ticks(); tick++) {
      starts[tick] = count;
      int change = this.from[tick], end = this.from[tick + 1];
      // the changes of a tick go in the order of their cells
      for (; change < end && address(change) < from; change++, count++) {
        all[count] = cells[change];
        taken[count] = values[change];
      }
      for (int cell = 0; tick > 0 && cell < held.length; cell++)
        if (held[cell][tick] != held[cell][tick - 1]) {
          all[count] = (char) (from + cell - FROM);
          taken[count++] = (byte) held[cell][tick];
        }
      System.arraycopy(cells, change, all, count, end - change);
      System.arraycopy(values, change, taken, count, end - change);
      count += end - change;
    }
    starts[ticks()] = count;
    return new Timeline(clock, first, keys, frames, starts, all, taken);
  }

  public String clock() {
    return clock;
  }

  public int ticks() {
    return keys.length;
  }

  /** the keys the game read during this tick, as {@link Keys} bits. */
  public long keys(int tick) {
    return keys[tick];
  }

  /** the video frame the tick ended in. */
  public int frame(int tick) {
    return frames[tick];
  }

  public int initial(int address) {
    return initial[address - FROM] & 0xff;
  }

  /** the changes of a tick are those numbered from this, up to the next tick's. */
  public int firstChange(int tick) {
    return from[tick];
  }

  public int changes() {
    return cells.length;
  }

  public int address(int change) {
    return FROM + cells[change];
  }

  public int value(int change) {
    return values[change] & 0xff;
  }

  /**
   * Every change of the cell, in order, each as {@code tick << 8 | value}. The index of all the
   * cells is made the first time any is asked for.
   */
  public int[] changesOf(int address) {
    if (byCell == null) {
      int[] counts = new int[CELLS];
      for (char cell : cells)
        counts[cell]++;
      int[][] index = new int[CELLS][];
      for (int cell = 0; cell < CELLS; cell++)
        index[cell] = new int[counts[cell]];
      Arrays.fill(counts, 0);
      for (int tick = 0; tick < ticks(); tick++)
        for (int change = from[tick]; change < from[tick + 1]; change++)
          index[cells[change]][counts[cells[change]]++] = tick << 8 | value(change);
      byCell = index;
    }
    return byCell[address - FROM];
  }

  /** what the cell held at the end of the tick. */
  public int heldAt(int address, int tick) {
    int[] changes = changesOf(address);
    int low = 0, high = changes.length;
    while (low < high) {
      int middle = (low + high) >>> 1;
      if (changes[middle] >>> 8 <= tick)
        low = middle + 1;
      else
        high = middle;
    }
    return low == 0 ? initial(address) : changes[low - 1] & 0xff;
  }

  /** what the cell held at the end of every tick. */
  public int[] trail(int address) {
    int[] trail = new int[ticks()];
    int held = initial(address), tick = 0;
    for (int change : changesOf(address)) {
      Arrays.fill(trail, tick, change >>> 8, held);
      tick = change >>> 8;
      held = change & 0xff;
    }
    Arrays.fill(trail, tick, trail.length, held);
    return trail;
  }

  public void write(OutputStream to) throws IOException {
    DataOutputStream out = new DataOutputStream(to);
    out.writeInt(MAGIC);
    out.writeUTF(clock);
    out.write(initial);
    out.writeInt(ticks());
    out.writeInt(changes());
    for (int tick = 0; tick < ticks(); tick++) {
      out.writeLong(keys[tick]);
      out.writeInt(frames[tick]);
      out.writeInt(from[tick]);
    }
    for (char cell : cells)
      out.writeChar(cell);
    out.write(values);
    out.flush();
  }

  public static Timeline read(InputStream from) throws IOException {
    DataInputStream in = new DataInputStream(from);
    if (in.readInt() != MAGIC)
      throw new IOException("not a timeline, or one written in another format");
    String clock = in.readUTF();
    byte[] initial = in.readNBytes(CELLS);
    int ticks = in.readInt(), changes = in.readInt();
    long[] keys = new long[ticks];
    int[] frames = new int[ticks], starts = new int[ticks + 1];
    for (int tick = 0; tick < ticks; tick++) {
      keys[tick] = in.readLong();
      frames[tick] = in.readInt();
      starts[tick] = in.readInt();
    }
    starts[ticks] = changes;
    char[] cells = new char[changes];
    for (int change = 0; change < changes; change++)
      cells[change] = in.readChar();
    return new Timeline(clock, initial, keys, frames, starts, cells, in.readNBytes(changes));
  }

  /**
   * Builds a timeline sample by sample: it keeps what memory held at the last one and writes down
   * only what differs. A sample where nothing differs is no tick -the turn it closes left no mark,
   * so there is nothing to tell it from the one before-.
   */
  public static final class Builder {
    private final String clock;
    private final byte[] initial = new byte[CELLS], held = new byte[CELLS];
    private long[] keys = new long[1024];
    private int[] frames = new int[1024], from = new int[1025];
    private char[] cells = new char[1 << 16];
    private byte[] values = new byte[1 << 16];
    private int ticks, changes;

    public Builder(String clock, IntUnaryOperator memory) {
      this.clock = clock;
      for (int cell = 0; cell < CELLS; cell++)
        initial[cell] = held[cell] = (byte) memory.applyAsInt(FROM + cell);
    }

    /** One more sample: memory as it is now, with the keys read since the last. Whether it made a tick. */
    public boolean sample(long keysRead, int frame, IntUnaryOperator memory) {
      int before = changes;
      for (int cell = 0; cell < CELLS; cell++) {
        byte now = (byte) memory.applyAsInt(FROM + cell);
        if (now == held[cell])
          continue;
        held[cell] = now;
        if (changes == cells.length) {
          cells = Arrays.copyOf(cells, changes * 2);
          values = Arrays.copyOf(values, changes * 2);
        }
        cells[changes] = (char) cell;
        values[changes++] = now;
      }
      if (changes == before)
        return false;
      if (ticks == keys.length) {
        keys = Arrays.copyOf(keys, ticks * 2);
        frames = Arrays.copyOf(frames, ticks * 2);
        from = Arrays.copyOf(from, ticks * 2 + 1);
      }
      keys[ticks] = keysRead;
      frames[ticks] = frame;
      from[ticks++] = before;
      return true;
    }

    public Timeline build() {
      int[] starts = Arrays.copyOf(from, ticks + 1);
      starts[ticks] = changes;
      return new Timeline(clock, initial, Arrays.copyOf(keys, ticks), Arrays.copyOf(frames, ticks), starts,
          Arrays.copyOf(cells, changes), Arrays.copyOf(values, changes));
    }
  }

  /**
   * The timeline of a game as it is played, ticking each time the game comes back to the controls read
   * of its main loop: of the places in RAM that read the controls, the one that does so in the most
   * frames -a menu polls far more often, but only while it shows-, the lowest when several tie. A game
   * that only reads the controls from the ROM has no such place, and its tick is the video frame.
   *
   * <p>Which place wins can change while the game is played, so every place sampled keeps its ticks,
   * all of them counted from memory as it was when this began. They share one record of what memory did -each sample writes what
   * differs from the one before, whichever place took it-, and a place's timeline is drawn from it when
   * asked: between two of its ticks, the last value each cell took, when it differs from what the place
   * last saw.
   */
  public static final class Clocks {
    private final IntUnaryOperator memory;
    private final java.util.function.IntPredicate sampled;
    private final byte[] initial = new byte[CELLS], held = new byte[CELLS];
    private char[] cells = new char[1 << 16];
    private byte[] values = new byte[1 << 16];
    private int changes;
    private final java.util.TreeMap<Integer, Clock> bySite = new java.util.TreeMap<>();
    private Clock everyFrame;

    private final class Clock {
      final String name;
      final byte[] seen = initial.clone();
      int frames, lastFrame = -1, tickedAt = -1, ticks;
      long keys;
      long[] keysOf = new long[256];
      int[] frameOf = new int[256], at = new int[256];

      Clock(String name) {
        this.name = name;
      }

      /** A sample at this clock's moment: a tick when memory differs from what it last saw. */
      boolean sample(int frame) {
        record();
        if (Arrays.equals(seen, held))
          return false;
        System.arraycopy(held, 0, seen, 0, CELLS);
        if (ticks == at.length) {
          keysOf = Arrays.copyOf(keysOf, ticks * 2);
          frameOf = Arrays.copyOf(frameOf, ticks * 2);
          at = Arrays.copyOf(at, ticks * 2);
        }
        keysOf[ticks] = keys;
        frameOf[ticks] = frame;
        at[ticks++] = changes;
        keys = 0;
        tickedAt = frame;
        return true;
      }

      Timeline timeline() {
        byte[] last = initial.clone(), pending = new byte[CELLS];
        boolean[] touched = new boolean[CELLS];
        int[] touchedCells = new int[CELLS], from = new int[ticks + 1];
        java.io.ByteArrayOutputStream ownValues = new java.io.ByteArrayOutputStream();
        StringBuilder ownCells = new StringBuilder();
        int change = 0;
        for (int tick = 0; tick < ticks; tick++) {
          int count = 0;
          for (; change < at[tick]; change++) {
            int cell = cells[change];
            if (!touched[cell]) {
              touched[cell] = true;
              touchedCells[count++] = cell;
            }
            pending[cell] = values[change];
          }
          Arrays.sort(touchedCells, 0, count);
          from[tick] = ownCells.length();
          for (int i = 0; i < count; i++) {
            int cell = touchedCells[i];
            touched[cell] = false;
            if (pending[cell] != last[cell]) {
              last[cell] = pending[cell];
              ownCells.append((char) cell);
              ownValues.write(pending[cell]);
            }
          }
        }
        from[ticks] = ownCells.length();
        char[] tickCells = new char[ownCells.length()];
        ownCells.getChars(0, tickCells.length, tickCells, 0);
        return new Timeline(name, initial, Arrays.copyOf(keysOf, ticks), Arrays.copyOf(frameOf, ticks), from, tickCells, ownValues.toByteArray());
      }
    }

    /**
     * Sampling only the places said -all, or the one a first play found to win, which is far cheaper-
     * and by the video frame too while no read of the controls of the game's own is seen, when asked.
     */
    public Clocks(IntUnaryOperator memory, boolean byFrameMeanwhile, java.util.function.IntPredicate sampled) {
      this.memory = memory;
      this.sampled = sampled;
      for (int cell = 0; cell < CELLS; cell++)
        initial[cell] = held[cell] = (byte) memory.applyAsInt(FROM + cell);
      everyFrame = byFrameMeanwhile ? new Clock("every video frame") : null;
    }

    /** What memory did since the last sample, whichever place took it. */
    private void record() {
      for (int cell = 0; cell < CELLS; cell++) {
        byte now = (byte) memory.applyAsInt(FROM + cell);
        if (now == held[cell])
          continue;
        held[cell] = now;
        if (changes == cells.length) {
          cells = Arrays.copyOf(cells, changes * 2);
          values = Arrays.copyOf(values, changes * 2);
        }
        cells[changes] = (char) cell;
        values[changes++] = now;
      }
    }

    /** The game read a port, in a frame, and was told a value; where it read it from is asked only when it matters, as asking can cost. */
    public synchronized void heard(java.util.function.IntSupplier from, int port, int value, int frame) {
      int pc;
      if (Keys.ofThePlayer(port) && (pc = from.getAsInt()) >= FROM) {
        Clock clock = bySite.computeIfAbsent(pc, site -> new Clock(String.format("the controls read at %04X, once a frame at most", site)));
        everyFrame = null;
        if (clock.lastFrame != frame) {
          clock.lastFrame = frame;
          clock.frames++;
        }
        if (clock.tickedAt != frame && sampled.test(pc))
          clock.sample(frame);
      }
      long seen = Keys.seen(port, value);
      if (everyFrame != null)
        everyFrame.keys |= seen;
      for (Clock clock : bySite.values())
        clock.keys |= seen;
    }

    /** A video frame ended: a game with no read of the controls of its own ticks with it. */
    public synchronized void frameEnded(int frame) {
      if (everyFrame != null)
        everyFrame.sample(frame);
    }

    /** The place that wins so far: the one read in the most frames, the lowest when several tie; -1 when there is none. */
    public synchronized int winner() {
      int best = -1;
      for (Map.Entry<Integer, Clock> site : bySite.entrySet())
        if (best < 0 || site.getValue().frames > bySite.get(best).frames)
          best = site.getKey();
      return best;
    }

    /** The timeline by the clock that wins so far; null when there is none -no read of the controls of the game's own, and no frames asked for-. */
    public synchronized Timeline build() {
      int best = winner();
      Clock clock = best >= 0 ? bySite.get(best) : everyFrame;
      return clock == null ? null : clock.timeline();
    }
  }
}
