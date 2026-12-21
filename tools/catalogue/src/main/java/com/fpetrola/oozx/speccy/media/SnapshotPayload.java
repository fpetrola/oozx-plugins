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

package com.fpetrola.oozx.speccy.media;

import com.fpetrola.emulation.helpers.snapshots.SnapshotFactory;
import com.fpetrola.oozx.formats.SnapshotFormat;
import dev.plugdesk.app.Plugins;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;

/**
 * The game's own bytes inside a file: the RAM of a snapshot, bank after bank, and anything else as
 * it came. A format says the RAM it reads without a machine; a file only the old readers know goes to them.
 */
public final class SnapshotPayload {

  private SnapshotPayload() {
  }

  public static byte[] of(File file) throws IOException {
    return of(file, SnapshotFormat::ram);
  }

  /** The part of them a processor has in front of it. */
  public static byte[] inSight(File file) throws IOException {
    return of(file, SnapshotFormat::ramInSight);
  }

  private static byte[] of(File file, BiFunction<SnapshotFormat, byte[], Optional<byte[]>> ram) throws IOException {
    for (SnapshotFormat format : Plugins.found(SnapshotFormat.class)) {
      if (format.reads(file)) {
        byte[] bytes = Files.readAllBytes(file.toPath());
        // A snapshot that cannot be opened is still a file somebody has, and its bytes are a worse
        // fingerprint than its RAM but a better one than nothing.
        return ram.apply(format, bytes).orElse(bytes);
      }
    }
    return SnapshotFactory.payloadOf(file);
  }

  /** Whether a file a snapshot format answers to by its name is one it can open; any other file is not its business. */
  public static boolean opens(File file) {
    List<SnapshotFormat> readers = Plugins.found(SnapshotFormat.class).stream().filter(format -> format.reads(file)).toList();
    if (readers.isEmpty()) return true;
    byte[] bytes;
    try {
      bytes = Files.readAllBytes(file.toPath());
    } catch (IOException unreadable) {
      return false;
    }
    for (SnapshotFormat format : readers) {
      try {
        if (format.ram(bytes).isPresent()) return true;
      } catch (RuntimeException refused) {
        // not one of its files after all
      }
    }
    return false;
  }
}
