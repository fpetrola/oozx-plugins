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

package com.fpetrola.oozx.rzx;

import com.fpetrola.z80.ide.rzx.SnapshotBlock;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

/**
 * The snapshot a recording leaves out, naming instead the file it was in: a path on the disk the
 * recording was made on, often a Windows one. That path is somebody else's data and is never
 * opened as given; only its file name is kept, looked for beside the recording, in any case.
 */
public final class SnapshotBeside {
  private SnapshotBeside() {
  }

  /** The file name the block names, whatever the separators of the disk it was recorded on. */
  public static String nameIn(SnapshotBlock block) {
    String recorded = new String(block.getSnapshotData(), StandardCharsets.ISO_8859_1).trim();
    String name = recorded.substring(Math.max(recorded.lastIndexOf('\\'), recorded.lastIndexOf('/')) + 1);
    if (name.isEmpty() || name.equals(".") || name.equals(".."))
      throw new IllegalArgumentException("the recording names no snapshot file, only \"" + recorded + "\"");
    return name;
  }

  /** The snapshot beside the recording, or an error naming the file that is missing. */
  public static Path of(SnapshotBlock block, File recording) {
    String name = nameIn(block);
    File folder = recording == null ? null : recording.getAbsoluteFile().getParentFile();
    File[] files = folder == null ? null : folder.listFiles();
    if (files != null)
      for (File file : files)
        if (file.isFile() && file.getName().equalsIgnoreCase(name)) return file.toPath();
    throw new IllegalArgumentException("the recording starts from " + name
        + ", a snapshot it does not carry; put " + name + " beside "
        + (recording == null ? "the recording" : recording.getName()));
  }
}
