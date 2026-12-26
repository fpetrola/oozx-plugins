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

package com.fpetrola.oozx.speccy.tools.rzx;

import com.fpetrola.oozx.games.Carrier;
import com.fpetrola.oozx.rzx.RzxSession;
import com.fpetrola.z80.ide.rzx.RzxFile;
import com.fpetrola.z80.ide.rzx.RzxParser;

import java.nio.file.Path;
import java.util.List;

/** The snapshot a recording starts from. */
public class CarriedInARecording implements Carrier {

  @Override
  public List<Path> takenOutOf(Path file) {
    if (!RzxSession.isRecording(file.toString())) return List.of();
    try {
      RzxFile recording = new RzxParser().parseFile(file.toString());
      return recording == null ? List.of() : List.of(RzxSession.snapshotFileOf(recording, file.toFile()));
    } catch (RuntimeException notTakenOut) {
      return List.of();
    }
  }
}
