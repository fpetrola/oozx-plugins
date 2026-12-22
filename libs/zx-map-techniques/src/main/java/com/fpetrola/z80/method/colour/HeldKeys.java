package com.fpetrola.z80.method.colour;

import com.fpetrola.z80.method.Keys;

import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;

/**
 * The keys held on each frame, from the recording's port reads only: a frame where the game read nothing
 * keeps what it read last (a game that reads the joystick every 8 frames still holds it in between). The
 * reads of one frame add up, each telling the rows it selected; the decoding is {@link Keys#seen}'s.
 *
 * <p>The last read carries over every frame until the next one, on purpose: the prototype only filled the
 * frames that had a port line in the recording, and a joystick read every 8 frames left holes in it.
 * Limit: the carry is of the whole last frame that had a read, so a game that reads one keyboard row on a
 * frame and another row on the next only keeps the second; the first row's keys are not added back.
 */
public final class HeldKeys {
  private final NavigableMap<Integer, Long> reads = new TreeMap<>();

  public void read(int frame, int port, int value) {
    if (Keys.ofThePlayer(port) && Keys.read(port, value))
      reads.merge(frame, Keys.seen(port, value), (a, b) -> a | b);
  }

  /** The keys held on the frame, as {@link Keys} bits. */
  public long at(int frame) {
    Map.Entry<Integer, Long> last = reads.floorEntry(frame);
    return last == null ? 0 : last.getValue();
  }

  /** Every key held on some frame of [from, to). */
  public long during(int from, int to) {
    long held = 0;
    for (int f = from; f < to; f++) held |= at(f);
    return held;
  }
}
