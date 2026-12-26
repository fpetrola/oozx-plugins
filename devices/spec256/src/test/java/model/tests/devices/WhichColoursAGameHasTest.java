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

import com.fpetrola.oozx.games.GameData;
import com.fpetrola.oozx.games.Shelf;
import com.fpetrola.oozx.games.TheGame;
import com.fpetrola.oozx.speccy.devices.spec256.ColoursOfAGame;
import com.fpetrola.oozx.speccy.devices.spec256.ColoursOfAGame.ColoursSet;
import com.fpetrola.oozx.speccy.devices.spec256.Planes;
import dev.plugdesk.app.TellsThePerson;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** The one who knows which sets of colours there are for a game. */
@ExtendWith(AHomeOfItsOwn.class)
class WhichColoursAGameHasTest {
  @TempDir
  Path where;

  private final ColoursOfAGame colours = new ColoursOfAGame();

  @AfterEach
  void forget() {
    OtherCopiesAsATestSays.forget();
  }

  private File file(String name, int size) throws IOException {
    return file(name, size, 0);
  }

  private File file(String name, int size, int mark) throws IOException {
    Path path = where.resolve(name);
    Files.createDirectories(path.getParent());
    byte[] bytes = new byte[size];
    bytes[0] = (byte) mark;
    Files.write(path, bytes);
    return path.toFile();
  }

  private List<ColoursSet> of(String game) {
    return colours.of(Shelf.create().of(game), set -> set.colours()[0] == 9 ? 0.2 : 0.9);
  }

  private List<String> listed(String game) {
    return of(game).stream().map(String::valueOf).toList();
  }

  @Test
  void nothingBesideNothingCarriedNoCopiesNothingChosen() throws IOException {
    String game = file("here/game.sna", 27 + 0xc000).toString();

    assertEquals(List.of(), of(game));
  }

  @Test
  void theFileByTheGamesNameWhateverItsLetters() throws IOException {
    file("here/game.GFX", Planes.LENGTH);
    String game = file("here/game.sna", 27 + 0xc000).toString();

    assertEquals(List.of("beside: game.GFX"), listed(game));
  }

  @Test
  void coloursGoneBetweenBeingFoundAndReadAreToldAndLeftOut() throws IOException {
    File gfx = file("here/game.gfx", Planes.LENGTH);
    TheGame game = new AGameThatCountsWhatItIsAsked(file("here/game.sna", 27 + 0xc000).toString()) {
      @Override
      public List<GameData> dataOf(String kind) {
        List<GameData> found = super.dataOf(kind);
        gfx.delete();
        return found;
      }
    };
    List<String> said = new ArrayList<>();
    TellsThePerson.Listening listening = said::add;
    TellsThePerson.listens(listening);
    try {
      assertEquals(List.of(), colours.own(game));
      assertTrue(said.stream().anyMatch(told -> told.contains("cannot be read")), said.toString());
    } finally {
      TellsThePerson.stops(listening);
    }
  }

  @Test
  void carriedInTheSnapshot() throws IOException {
    Path exolon = Files.copy(Path.of("../snapshots/src/test/resources/ezx/exolon.ezx"), where.resolve("exolon.ezx"));

    assertEquals(List.of("inside: exolon.gfx"), listed(exolon.toString()));
  }

  @Test
  void otherCopiesAsWhoeverKnowsSaysWithoutTheOnesThatHaveNone() throws IOException {
    String game = file("here/game.sna", 27 + 0xc000).toString();
    String one = file("a/one.sna", 27 + 0xc000).toString();
    file("a/one.gfx", Planes.LENGTH);
    String bare = file("b/bare.sna", 27 + 0xc000).toString();
    OtherCopiesAsATestSays.say(game, one, bare, where.resolve("gone/gone.sna").toString());

    assertEquals(List.of("another copy: a" + File.separator + "one.sna"), listed(game));
    assertEquals(new File(one), of(game).get(0).from());
  }

  @Test
  void atMostFiveCopies() throws IOException {
    String game = file("here/game.sna", 27 + 0xc000).toString();
    String[] copies = new String[7];
    for (int copy = 0; copy < copies.length; copy++) {
      copies[copy] = file("c" + copy + "/game.sna", 27 + 0xc000).toString();
      file("c" + copy + "/game.gfx", Planes.LENGTH, copy + 1);
    }
    OtherCopiesAsATestSays.say(game, copies);

    assertEquals(5, of(game).size());
  }

  @Test
  void theChosenOneLastAndOnlyOnceWhereItIsAlsoTheGamesOwn() throws IOException {
    File gfx = file("here/game.gfx", Planes.LENGTH, 1);
    String game = file("here/game.sna", 27 + 0xc000).toString();

    colours.choose(Shelf.create().of(game), colours.in(file("mine/mine.gfx", Planes.LENGTH, 2)).orElseThrow());
    assertEquals(List.of("beside: game.gfx", "chosen before: mine.gfx"), listed(game));

    colours.choose(Shelf.create().of(game), colours.in(gfx).orElseThrow());
    assertEquals(List.of("beside: game.gfx"), listed(game), "chosen and its own is listed once");
  }

  @Test
  void onlyTheCopiesWhoseColoursFitThisGameAreListed() throws IOException {
    String game = file("here/game.sna", 27 + 0xc000).toString();
    String same = file("same/same.sna", 27 + 0xc000).toString();
    file("same/same.gfx", Planes.LENGTH, 1);
    String other = file("other/other.sna", 27 + 0xc000).toString();
    file("other/other.gfx", Planes.LENGTH, 9);
    OtherCopiesAsATestSays.say(game, other, same);

    assertEquals(List.of("another copy: same" + File.separator + "same.sna"), listed(game),
        "another game said to be the same is not offered");
  }
}
