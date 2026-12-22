/*
 * Copyright (c) 2023-2026 Fernando Damian Petrola
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package com.fpetrola.oozx.speccy.devices.spec256.tags;

import com.fpetrola.z80.method.colour.Box;
import com.fpetrola.z80.method.colour.BoxesByTag;
import com.fpetrola.z80.method.colour.Track;

import java.util.Collections;
import java.util.NavigableMap;
import java.util.TreeMap;

/**
 * What the tags of a stretch made: the boxes by tag, as {@code libs/zx-map-techniques} takes them - a {@link Zone} and
 * its {@link Complemented} are two tags - and, by frame, the pixels that could not be read: five or six of the eight
 * bits set, which is either that many zones together or a complement of two or three, and is given to none.
 */
public final class Tagged {
  private final BoxesByTag<Tag> boxes = new BoxesByTag<>();
  private final NavigableMap<Integer, Integer> unread = new TreeMap<>();

  public BoxesByTag<Tag> boxes() {
    return boxes;
  }

  /** The track of a tag, or null where it never was on the screen. */
  public Track of(Tag tag) {
    return boxes.trackOf(tag);
  }

  /** How many pixels of each frame said no tag for certain; frames with none are not in it. */
  public NavigableMap<Integer, Integer> unread() {
    return Collections.unmodifiableNavigableMap(unread);
  }

  void seen(int frame, Tag tag, Box box) {
    boxes.add(frame, tag, box);
  }

  void unread(int frame, int pixels) {
    if (pixels > 0) unread.merge(frame, pixels, Integer::sum);
  }

  /** Those of another run, into these. */
  void take(Tagged those) {
    those.boxes.eachTrack((tag, track) -> track.eachBox((frame, box) -> boxes.add(frame, tag, box)));
    those.unread.forEach(this::unread);
  }
}
