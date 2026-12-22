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

import com.fpetrola.z80.method.colour.Box;
import com.fpetrola.z80.method.colour.BoxesByTag;
import com.fpetrola.z80.method.colour.ZoneTag;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Optional;

/**
 * The boxes by colour of a game, kept on the disk: they cost tens of seconds and say the same every time for the same frames of
 * the same recording. A game is told by its fingerprint - the recording's starting snapshot - and the stretch by its frames, so
 * a longer recording of the same game asks only for the stretch it has not been asked. Kept here, by the map, until the game's
 * own data has a place for them (the plan "el juego", paused). A line a box: tag, frame, left, top, right, bottom.
 */
final class ColourCache {
  private final Path folder;

  ColourCache(Path folder) {
    this.folder = folder;
  }

  /** In the emulator's folder of the user. */
  ColourCache() {
    this(Path.of(System.getProperty("user.home"), ".oozx", "map", "colours"));
  }

  /** What tells a game apart: the bytes it starts from. */
  String fingerprintOf(byte[] start) {
    try {
      return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(start)).substring(0, 16);
    } catch (NoSuchAlgorithmException none) {
      throw new IllegalStateException(none);
    }
  }

  Optional<BoxesByTag<ZoneTag>> of(String game, int from, int to) {
    Path file = fileOf(game, from, to);
    if (!Files.isRegularFile(file)) return Optional.empty();
    BoxesByTag<ZoneTag> boxes = new BoxesByTag<>();
    try (BufferedReader lines = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
      for (String line = lines.readLine(); line != null; line = lines.readLine()) {
        String[] said = line.split(" ");
        boxes.add(Integer.parseInt(said[1]), ZoneTag.parse(said[0]), new Box(Integer.parseInt(said[2]), Integer.parseInt(said[3]), Integer.parseInt(said[4]), Integer.parseInt(said[5])));
      }
      return Optional.of(boxes);
    } catch (IOException | RuntimeException unreadable) {
      // asked again rather than believed
      return Optional.empty();
    }
  }

  void keep(String game, int from, int to, BoxesByTag<ZoneTag> boxes) {
    try {
      Files.createDirectories(folder);
      Path writing = Files.createTempFile(folder, "boxes-", ".part");
      try (BufferedWriter out = Files.newBufferedWriter(writing, StandardCharsets.UTF_8)) {
        IOException[] failed = {null};
        boxes.eachTrack((tag, track) -> track.eachBox((frame, box) -> {
          try {
            out.write(tag + " " + frame + " " + box.left() + " " + box.top() + " " + box.right() + " " + box.bottom() + "\n");
          } catch (IOException cannot) {
            failed[0] = cannot;
          }
        }));
        if (failed[0] != null) throw failed[0];
      }
      Files.move(writing, fileOf(game, from, to), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    } catch (IOException cannot) {
      // not kept: asked again next time
    }
  }

  /** Whether the zones of these boxes were cut already, finding parts or not: cutting is not tried twice. */
  boolean cutTried(String game, int from, int to) {
    return Files.isRegularFile(cutOf(game, from, to));
  }

  /** Kept beside the boxes, which stay as they were read before: the zones were cut. */
  void cutDone(String game, int from, int to) {
    try {
      Files.createDirectories(folder);
      Files.writeString(cutOf(game, from, to), "");
    } catch (IOException cannot) {
      // cut again next time
    }
  }

  private Path cutOf(String game, int from, int to) {
    return fileOf(game, from, to).resolveSibling(fileOf(game, from, to).getFileName() + ".cut");
  }

  private Path fileOf(String game, int from, int to) {
    return folder.resolve(game.replaceAll("[^A-Za-z0-9_-]", "_") + "-" + from + "-" + to + ".boxes");
  }
}
