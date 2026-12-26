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

package com.fpetrola.oozx.speccy.tools.map;

import com.fpetrola.oozx.games.GameData;
import com.fpetrola.oozx.games.TheGame;
import com.fpetrola.z80.method.colour.Box;
import com.fpetrola.z80.method.colour.BoxesByTag;
import com.fpetrola.z80.method.colour.ZoneTag;

import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * The boxes by colour, kept with their game: they cost tens of seconds and say the same every time for the same frames of the
 * same recording, so they are told by where it starts - its snapshot - and by the stretch: they are no good for another copy
 * of the game starting elsewhere. With no game, or one that cannot keep, they are asked again. A line a box: tag, frame, left,
 * top, right, bottom.
 */
record ColourCache(Optional<TheGame> game, String start) {
  private static final String KIND = "colourboxes", CUT = "cut";

  static ColourCache of(Optional<TheGame> game, byte[] start) {
    try {
      return new ColourCache(game, HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(start)).substring(0, 16));
    } catch (NoSuchAlgorithmException none) {
      throw new IllegalStateException(none);
    }
  }

  Optional<BoxesByTag<ZoneTag>> of(int from, int to) {
    return kept(from, to, kept -> {
      BoxesByTag<ZoneTag> boxes = new BoxesByTag<>();
      new String(kept.content(), StandardCharsets.UTF_8).lines().map(line -> line.split(" ")).forEach(said -> boxes.add(Integer.parseInt(said[1]), ZoneTag.parse(said[0]),
          new Box(Integer.parseInt(said[2]), Integer.parseInt(said[3]), Integer.parseInt(said[4]), Integer.parseInt(said[5]))));
      return boxes;
    });
  }

  /** @param cut whether their zones were cut already, finding parts or not: cutting is not tried twice */
  void keep(int from, int to, BoxesByTag<ZoneTag> boxes, boolean cut) {
    StringBuilder lines = new StringBuilder();
    boxes.eachTrack((tag, track) -> track.eachBox((frame, box) ->
        lines.append(tag + " " + frame + " " + box.left() + " " + box.top() + " " + box.right() + " " + box.bottom() + "\n")));
    Map<String, byte[]> set = new HashMap<>(Map.of(KIND, lines.toString().getBytes(StandardCharsets.UTF_8)));
    if (cut) set.put(CUT, new byte[0]);
    try {
      game.ifPresent(it -> it.keep(KIND, name(from, to), set));
    } catch (RuntimeException cannot) {
      // not kept: asked again next time
    }
  }

  boolean cutTried(int from, int to) {
    return kept(from, to, kept -> kept.companions().contains(CUT)).orElse(false);
  }

  /** Nothing when the game or what was kept cannot be read: it is asked again rather than believed. */
  private <T> Optional<T> kept(int from, int to, Function<GameData, T> read) {
    try {
      return game.flatMap(it -> it.dataOf(KIND).stream().filter(data -> data.name().equals(name(from, to))).findFirst()).map(read);
    } catch (UncheckedIOException | IllegalArgumentException | IndexOutOfBoundsException unreadable) {
      return Optional.empty();
    }
  }

  private String name(int from, int to) {
    return start + "-" + from + "-" + to;
  }
}
