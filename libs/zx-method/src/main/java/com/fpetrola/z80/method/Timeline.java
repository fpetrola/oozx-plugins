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
}
