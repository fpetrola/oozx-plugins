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

import com.fpetrola.oozx.Speccy;
import com.fpetrola.oozx.rzx.RzxSession;
import com.fpetrola.z80.method.colour.BoxesByTag;
import com.fpetrola.z80.method.colour.ColouredBoxes;
import com.fpetrola.z80.method.colour.ZoneTag;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * The boxes by colour, answered as a role for whoever does not know Spec256: the RAM in zones of 1 KB (six runs) on one thread -
 * the live map asks it in the background, beside a game being played, so one machine of nine processors at a time - each run on
 * a session of its own on the recording's file. What it says is {@link Spec256Tags}'s, each tag as a {@link ZoneTag}.
 */
public class Spec256ColouredBoxes implements ColouredBoxes {
  private final List<Zone> zones;
  private final int threads;

  public Spec256ColouredBoxes() {
    this(new Zone(0x4000, 0x10000).slices(1024), 1);
  }

  public Spec256ColouredBoxes(List<Zone> zones, int threads) {
    this.zones = List.copyOf(zones);
    this.threads = threads;
  }

  @Override
  public BoxesByTag<ZoneTag> of(File recording, int from, int to) {
    return boxesOf(zones, recording, from, to);
  }

  @Override
  public boolean cuts() {
    return true;
  }

  /** Each zone is answered as it is and complemented, whatever the complemented of the tag asked: a run follows both anyway. */
  @Override
  public BoxesByTag<ZoneTag> of(File recording, int from, int to, List<ZoneTag> asked) {
    return boxesOf(asked.stream().map(zone -> new Zone(zone.from(), zone.to(), zone.bank())).toList(), recording, from, to);
  }

  private BoxesByTag<ZoneTag> boxesOf(List<Zone> zones, File recording, int from, int to) {
    Path work;
    try {
      work = Files.createTempDirectory("coloured-boxes-");
    } catch (IOException cannot) {
      throw new UncheckedIOException(cannot);
    }
    Tagged tagged;
    try (Spec256Tags tags = new Spec256Tags(() -> new OfAFile(recording), work, threads)) {
      tagged = tags.boxesOf(zones, new Stretch(from, to));
    } finally {
      work.toFile().delete();
    }
    BoxesByTag<ZoneTag> said = new BoxesByTag<>();
    tagged.boxes().eachTrack((tag, track) -> {
      ZoneTag as = new ZoneTag(tag.zone().from(), tag.zone().to(), tag.zone().bank(), tag.complemented());
      track.eachBox((frame, box) -> said.add(frame, as, box));
    });
    return said;
  }

  /** A quiet session on the recording's file. */
  private static final class OfAFile implements Recording {
    private final RzxSession session;

    OfAFile(File recording) {
      session = RzxSession.open(recording).quiet();
    }

    @Override
    public Speccy machine() {
      return session.getSpeccy();
    }

    @Override
    public void colouredBy(Path colours) {
      session.besideOf(colours.toString());
    }

    @Override
    public boolean playFrame() {
      return session.playFrame();
    }
  }
}
