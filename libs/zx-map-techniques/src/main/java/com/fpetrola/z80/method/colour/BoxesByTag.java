package com.fpetrola.z80.method.colour;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiConsumer;

/**
 * The exact box of each tag on each frame: every pixel a tag coloured on a frame widens that tag's box for
 * the frame. The tag is whatever object the producer labels with (a zone of memory, a group of bits).
 */
public final class BoxesByTag<T> {
  private final Map<T, Track> tracks = new LinkedHashMap<>();

  public void add(int frame, T tag, Box box) {
    tracks.computeIfAbsent(tag, t -> new Track()).add(frame, box);
  }

  public Track trackOf(T tag) {
    return tracks.get(tag);
  }

  public void eachTrack(BiConsumer<T, Track> visitor) {
    tracks.forEach(visitor);
  }
}
