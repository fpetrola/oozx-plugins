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
package model.tests.devices;

import com.fpetrola.oozx.speccy.devices.spec256.ColoursOfAGame;
import com.fpetrola.oozx.speccy.devices.spec256.ColoursOfAGame.ColoursSet;
import com.fpetrola.oozx.speccy.devices.spec256.ColoursOfAGame.Kind;
import com.fpetrola.oozx.speccy.devices.spec256.Planes;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** The one who knows which sets of colours there are for a game, wherever they are. */
class WhichColoursAGameHasTest {
  @TempDir
  Path where;

  private final ColoursOfAGame colours = new ColoursOfAGame();

  @AfterEach
  void forget() {
    OtherCopiesAsATestSays.forget();
  }

  private File file(String name, int size) throws IOException {
    Path path = where.resolve(name);
    Files.createDirectories(path.getParent());
    Files.write(path, new byte[size]);
    return path.toFile();
  }

  private static List<Kind> kinds(List<ColoursSet> sets) {
    return sets.stream().map(ColoursSet::kind).toList();
  }

  @Test
  void nothingBesideNothingCarriedNoCopiesNothingChosen() throws IOException {
    String game = file("here/game.sna", 27 + 0xc000).toString();

    assertEquals(List.of(), colours.of(game, null));
    assertEquals(List.of(), colours.of(null, null), "and nothing loaded");
  }

  @Test
  void theFileByTheGamesNameWhateverItsLetters() throws IOException {
    File gfx = file("here/game.GFX", Planes.LENGTH);
    String game = file("here/game.sna", 27 + 0xc000).toString();

    assertEquals(List.of(new ColoursSet(gfx, Kind.BY_NAME)), colours.of(game, null));
  }

  @Test
  void carriedInTheSnapshot() throws IOException {
    Path exolon = Files.copy(Path.of("../snapshots/src/test/resources/ezx/exolon.ezx"), where.resolve("exolon.ezx"));

    assertEquals(List.of(new ColoursSet(exolon.toFile(), Kind.CARRIED)), colours.of(exolon.toString(), null));
  }

  @Test
  void otherCopiesAsWhoeverKnowsSaysWithoutTheOnesThatHaveNone() throws IOException {
    String game = file("here/game.sna", 27 + 0xc000).toString();
    String one = file("a/one.sna", 27 + 0xc000).toString();
    File ofOne = file("a/one.gfx", Planes.LENGTH);
    String bare = file("b/bare.sna", 27 + 0xc000).toString();
    OtherCopiesAsATestSays.say(game, one, bare, where.resolve("gone/gone.sna").toString());

    List<ColoursSet> sets = colours.of(game, null);

    assertEquals(List.of(new ColoursSet(ofOne, Kind.ANOTHER_COPY)), sets);
    assertTrue(sets.get(0).toString().contains("a" + File.separator + "one.gfx"), sets.get(0).toString());
  }

  @Test
  void atMostFiveCopies() throws IOException {
    String game = file("here/game.sna", 27 + 0xc000).toString();
    String[] copies = new String[7];
    for (int copy = 0; copy < copies.length; copy++) {
      copies[copy] = file("c" + copy + "/game.sna", 27 + 0xc000).toString();
      file("c" + copy + "/game.gfx", Planes.LENGTH);
    }
    OtherCopiesAsATestSays.say(game, copies);

    assertEquals(5, colours.of(game, null).size());
  }

  @Test
  void theChosenOneLastAndOnlyWhereItIsStillThere() throws IOException {
    File gfx = file("here/game.gfx", Planes.LENGTH);
    String game = file("here/game.sna", 27 + 0xc000).toString();
    File chosen = file("mine/mine.gfx", Planes.LENGTH);

    assertEquals(List.of(Kind.BY_NAME, Kind.CHOSEN), kinds(colours.of(game, chosen)));
    assertEquals(List.of(Kind.BY_NAME), kinds(colours.of(game, gfx)), "chosen and by its name is listed once");
    assertEquals(List.of(Kind.BY_NAME), kinds(colours.of(game, where.resolve("gone.gfx").toFile())));
  }

  @Test
  void onlyTheCopiesWhoseColoursFitThisGameAreListed() throws IOException {
    String game = file("here/game.sna", 27 + 0xc000).toString();
    String same = file("same/same.sna", 27 + 0xc000).toString();
    File ofSame = file("same/same.gfx", Planes.LENGTH);
    byte[] marked = new byte[Planes.LENGTH];
    marked[0] = 1;
    Files.write(ofSame.toPath(), marked);
    String other = file("other/other.sna", 27 + 0xc000).toString();
    file("other/other.gfx", Planes.LENGTH);
    OtherCopiesAsATestSays.say(game, other, same);

    List<ColoursSet> sets = colours.of(game, null, (gfx, beside) -> gfx[0] == 1 ? 0.9 : 0.2);

    assertEquals(List.of(new ColoursSet(ofSame, Kind.ANOTHER_COPY)), sets, "another game said to be the same is not offered");
  }
}
