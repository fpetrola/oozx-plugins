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
import com.fpetrola.z80.method.colour.ColouredBoxes;
import com.fpetrola.z80.method.colour.HeldKeys;
import com.fpetrola.z80.method.colour.PlayerCells;
import com.fpetrola.z80.method.colour.ZoneTag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A zone of 1 KB that holds the player's drawing and an enemy's moving on its own follows neither: the map cuts it, asking the
 * answerer for its parts, until the player's drawing is alone - and the cut boxes are kept, so they are not cut again.
 */
class TheColoursCutMixedZonesTest {
  private static final int FRAMES = 400, X = 0x6000, Y = 0x6001, PLAYER_AT = 0x9010, ENEMY_AT = 0x9300;
  private static final File RECORDING = new File("game.rzx");
  private static final ZoneTag MIXED = new ZoneTag(0x9000, 0x9400, ZoneTag.AT_THE_START, false);

  @TempDir
  Path kept;

  private final AtomicInteger cut = new AtomicInteger();

  private static int way(int frame) {
    return frame / 20 % 2 == 0 ? 1 : 2;
  }

  private static int x(int frame) {
    int x = 100;
    for (int f = 0; f < frame; f++) x += way(f) == 1 ? 2 : -2;
    return x;
  }

  private static int enemy(int frame) {
    return 50 + (frame / 7 % 2 == 0 ? 3 * (frame % 7) : 21 - 3 * (frame % 7));
  }

  private static void colour(BoxesByTag<ZoneTag> boxes, ZoneTag zone, int from, int to) {
    for (int f = from; f < to; f++) {
      if (zone.from() <= PLAYER_AT && PLAYER_AT < zone.to()) boxes.add(f, zone, new Box(x(f), 80, x(f) + 15, 95));
      if (zone.from() <= ENEMY_AT && ENEMY_AT < zone.to()) boxes.add(f, zone, new Box(enemy(f), 40, enemy(f) + 15, 55));
    }
  }

  private final ColouredBoxes answerer = new ColouredBoxes() {
    @Override
    public BoxesByTag<ZoneTag> of(File recording, int from, int to) {
      BoxesByTag<ZoneTag> boxes = new BoxesByTag<>();
      colour(boxes, MIXED, from, to);
      return boxes;
    }

    @Override
    public boolean cuts() {
      return true;
    }

    @Override
    public BoxesByTag<ZoneTag> of(File recording, int from, int to, List<ZoneTag> zones) {
      cut.incrementAndGet();
      BoxesByTag<ZoneTag> boxes = new BoxesByTag<>();
      for (ZoneTag zone : zones) colour(boxes, zone, from, to);
      return boxes;
    }
  };

  private final ByColour.Replays replays = (recording, from, to) -> {
    HeldKeys keys = new HeldKeys();
    for (int f = from; f < to; f++) keys.read(f, 0x1F, way(f));
    return new ByColour.Played() {
      @Override
      public int valueAt(int cell, int frame) {
        return cell == X ? x(frame) : cell == Y ? frame / 30 % 6 : 0;
      }

      @Override
      public HeldKeys keys() {
        return keys;
      }

      @Override
      public int[] cells() {
        return new int[]{X, Y};
      }
    };
  };

  /** Cuts, but its parts colour nothing. */
  private final ColouredBoxes cutsNothing = new ColouredBoxes() {
    @Override
    public BoxesByTag<ZoneTag> of(File recording, int from, int to) {
      return answerer.of(recording, from, to);
    }

    @Override
    public boolean cuts() {
      return true;
    }

    @Override
    public BoxesByTag<ZoneTag> of(File recording, int from, int to, List<ZoneTag> zones) {
      cut.incrementAndGet();
      return new BoxesByTag<>();
    }
  };

  /** Cannot be asked for zones of its choosing. */
  private final ColouredBoxes cannotCut = new ColouredBoxes() {
    @Override
    public BoxesByTag<ZoneTag> of(File recording, int from, int to) {
      return answerer.of(recording, from, to);
    }

    @Override
    public BoxesByTag<ZoneTag> of(File recording, int from, int to, List<ZoneTag> zones) {
      cut.incrementAndGet();
      return new BoxesByTag<>();
    }
  };

  private Optional<PlayerCells.Answer<ZoneTag>> find() {
    return find(answerer);
  }

  private Optional<PlayerCells.Answer<ZoneTag>> find(ColouredBoxes who) {
    return new ByColour(() -> List.of(who), replays).find(RECORDING, TheColoursAreOneMoreSourceTest.keptIn(kept, "a game"), 0, FRAMES, Set.of());
  }

  @Test
  void aCutThatFoundNothingIsNotTriedAgain() {
    find(cutsNothing);
    int once = cut.get();
    assertTrue(once > 0);
    find(cutsNothing);
    assertEquals(once, cut.get());
  }

  @Test
  void whoCannotCutIsNotAskedToCut() {
    find(cannotCut);
    assertEquals(0, cut.get());
  }

  @Test
  void thePlayersDrawingIsCutFromTheEnemysAndItsCellsFound() {
    PlayerCells.Answer<ZoneTag> answer = find().orElseThrow();
    ZoneTag tag = answer.tag();
    assertTrue(tag.from() <= PLAYER_AT && PLAYER_AT < tag.to() && tag.to() <= ENEMY_AT, tag.toString());
    assertEquals(X, answer.x(), answer.toString());
  }

  @Test
  void theCutBoxesAreKeptAndNotCutAgain() {
    find().orElseThrow();
    int once = cut.get();
    find().orElseThrow();
    assertEquals(once, cut.get());
  }
}
