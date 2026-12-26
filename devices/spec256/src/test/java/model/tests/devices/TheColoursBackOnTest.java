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

import com.fpetrola.oozx.games.Shelf;
import com.fpetrola.oozx.Speccy;
import com.fpetrola.oozx.speccy.devices.spec256.ColoursOfAGame;
import com.fpetrola.oozx.speccy.devices.spec256.Planes;
import com.fpetrola.oozx.speccy.devices.spec256.Spec256Peripheral;
import com.fpetrola.oozx.speccy.machine.Spec48;
import com.fpetrola.oozx.speccy.modules.snapshot.Snapshots;
import dev.plugdesk.app.Configuration;
import model.harness.MachineTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Colours off are never for good: on again, a file chosen or a set picked from those the game has, and the game
 * plays in them; and the sets it has are listed for the window to pick from.
 */
@ExtendWith(AHomeOfItsOwn.class)
class TheColoursBackOnTest extends MachineTest {
  @TempDir
  Path where;

  private Speccy speccy;

  private void machine() {
    speccy = silentMachine();
    select(speccy, speccy.machine.model(Spec48.class));
  }

  @AfterEach
  void backOn() {
    Configuration.shared().setValue(Spec256Peripheral.SETTINGS, "colourless", false);
    Configuration.shared().save();
    OtherCopiesAsATestSays.forget();
  }

  private String snapshot(String name) throws IOException {
    byte[] sna = new byte[27 + 0xc000];
    sna[24] = 0x40;
    sna[27 + THE_SAME_GAME] = (byte) 0xff; // what colours of the same game, and only those, say there
    Path file = where.resolve(name);
    Files.createDirectories(file.getParent());
    Files.write(file, sna);
    return file.toString();
  }

  /** An address of bank 2, away from where the planes are looked at, where a copy's colours say what the game has. */
  private static final int THE_SAME_GAME = 0x4000 + 100;

  /** Colours of another copy of the same game: they fit its memory where it is told apart from another game's. */
  private File coloursOfTheSameGame(String file, int colour) throws IOException {
    File gfx = colours(file, colour);
    byte[] bytes = Files.readAllBytes(gfx.toPath());
    java.util.Arrays.fill(bytes, THE_SAME_GAME * Planes.PLANES, (THE_SAME_GAME + 1) * Planes.PLANES, (byte) 0xff);
    Files.write(gfx.toPath(), bytes);
    return gfx;
  }

  private File colours(String file, int colour) throws IOException {
    byte[] gfx = new byte[Planes.LENGTH];
    java.util.Arrays.fill(gfx, (byte) colour);
    Path path = where.resolve(file);
    Files.createDirectories(path.getParent());
    Files.write(path, gfx);
    return path.toFile();
  }

  private void load(String url) {
    Snapshots.of(speccy).load(url);
    speccy.loop.applyWhatWasDeferred();
  }

  private Spec256Peripheral session() {
    return (Spec256Peripheral) speccy.peripheralRegistry.find(Spec256Peripheral.class);
  }

  private int colourOnThePlanes() {
    return session().files().get("gfx")[Planes.BANK_LENGTH] & 0xff;
  }

  private String aRecording() throws IOException {
    return Files.write(where.resolve("rec.rzx"), new byte[1]).toString();
  }

  @Test
  void offAndOnAgainWhileItPlaysTheColoursComeBack() throws IOException {
    machine();
    colours("game.gfx", 0x11);
    load(snapshot("game.sna"));
    session().setColourless(true);

    session().setColourless(false);

    assertFalse(session().isColourless());
    assertEquals("Spec256", speccy.processors.current());
    assertEquals(0x11, colourOnThePlanes());
  }

  @Test
  void aFileChosenWhileOffTurnsThemOnAndIsTaken() throws IOException {
    machine();
    colours("game.gfx", 0x11);
    load(snapshot("game.sna"));
    session().setColourless(true);

    session().colouredBy(colours("other/other.gfx", 0x22));

    assertFalse(session().isColourless(), "the switch says on");
    assertEquals("Spec256", speccy.processors.current());
    assertEquals(0x22, colourOnThePlanes());
  }

  @Test
  void aFileChosenWhileOffWithNothingLoadedTurnsThemOnForTheNext() throws IOException {
    machine();
    session().setColourless(true);

    session().colouredBy(colours("other/other.gfx", 0x22));
    colours("plain.gfx", 0x11);
    load(snapshot("plain.sna"));

    assertFalse(session().isColourless());
    assertEquals("Spec256", speccy.processors.current());
    assertEquals(0x11, colourOnThePlanes(), "what was picked with no game is nobody's");
  }

  @Test
  void onAgainHalfWayThroughARecordingTheColoursComeBack() throws IOException {
    machine();
    colours("rec.gfx", 0x11);
    session().beside(Shelf.create().of(aRecording()));
    session().setColourless(true);

    session().setColourless(false);

    assertEquals("Spec256", speccy.processors.current(), "a recording is not a reason to stay without them");
    assertFalse(session().isColourless());
    assertEquals(0, session().files().get("gfx")[0] & 0xff, "made at the recording's start, the screen agrees with the machine where it is now");
  }

  @Test
  void theSetsAGameHasAreListedWithTheOneInUse() throws IOException {
    machine();
    colours("here/game.gfx", 0x11);
    snapshot("elsewhere/copy.sna");
    coloursOfTheSameGame("elsewhere/copy.gfx", 0x33);
    String game = snapshot("here/game.sna");
    OtherCopiesAsATestSays.say(game, where.resolve("elsewhere/copy.sna").toString());
    File chosen = colours("mine/mine.gfx", 0x44);
    load(game);
    session().colouredBy(chosen);

    List<ColoursOfAGame.ColoursSet> sets = session().coloursAvailable();

    assertEquals(List.of("beside: game.gfx", "another copy: elsewhere" + File.separator + "copy.sna", "chosen before: mine.gfx"),
        sets.stream().map(String::valueOf).toList());
    assertEquals("chosen before: mine.gfx", String.valueOf(session().coloursInUse()), "the one in use, for the window to show");
  }

  @Test
  void aSetPickedFromTheListIsTakenAsAChosenFileIs() throws IOException {
    machine();
    colours("here/game.gfx", 0x11);
    snapshot("elsewhere/copy.sna");
    coloursOfTheSameGame("elsewhere/copy.gfx", 0x33);
    String game = snapshot("here/game.sna");
    OtherCopiesAsATestSays.say(game, where.resolve("elsewhere/copy.sna").toString());
    load(game);
    session().setColourless(true);

    session().colouredWith(session().coloursAvailable().get(1));

    assertFalse(session().isColourless());
    assertEquals(0x33, colourOnThePlanes());

    session().colouredWith(session().coloursAvailable().get(0));

    assertNull(session().colouredBy(), "the first of its own lets the game decide: nothing chosen");
    assertEquals(0x11, colourOnThePlanes());
    assertEquals("colours beside: game.gfx", session().coloursSaid());
  }

  @Test
  void theSetsAreLookedForOnceForEveryGameNotEveryTimeTheyAreAskedFor() throws IOException {
    machine();
    colours("here/game.gfx", 0x11);
    String game = snapshot("here/game.sna");
    load(game);
    session().coloursAvailable();
    int asked = OtherCopiesAsATestSays.asked().size();

    for (int time = 0; time < 5; time++) session().coloursAvailable();

    assertEquals(asked, OtherCopiesAsATestSays.asked().size(), "a window asking four times a second asks nobody");
    session().colouredBy(colours("mine/mine.gfx", 0x22));
    assertEquals(2, session().coloursAvailable().size(), "looked for again once what is chosen changes");
    assertEquals(asked + 1, OtherCopiesAsATestSays.asked().size());
  }

  @Test
  void aFileChosenHalfWayThroughARecordingIsTakenThere() throws IOException {
    machine();
    colours("rec.gfx", 0x11);
    session().beside(Shelf.create().of(aRecording()));

    session().colouredBy(colours("other/other.gfx", 0x22));

    assertEquals("Spec256", speccy.processors.current());
    assertEquals("colours from other.gfx", session().coloursSaid());
    assertEquals("other.gfx", session().playing(), "taken at once, not kept for the start");
  }
}
