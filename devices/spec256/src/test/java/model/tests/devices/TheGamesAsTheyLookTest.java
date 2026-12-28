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

import model.tests.devices.AGameAsItLooks.Fingerprint;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * The games of the Spec256 collection that are measured whenever the colours change: each one with its own snapshot
 * and its own colours looks, pixel for pixel, the way it looked when the fingerprints in
 * {@code spec256-games/fingerprints.txt} were taken. With {@code -Dspec256.games.record=true} the fingerprints seen
 * are written to {@code target/games/fingerprints.txt} instead of compared.
 * <p>
 * Needs the collection in {@code ~/detodo/spectrum/Spec256-Games}; elsewhere it is skipped.
 */
@Tag("games")
@ExtendWith(AHomeOfItsOwn.class)
class TheGamesAsTheyLookTest {
  private static final String START = "100,+SPACE,10,-SPACE,150";
  private static final String DIZZY = "60,+SPACE,20,-SPACE,60,+X,60,-X,+Z,160,-Z";
  private static final String GAME_OVER = "60,+THREE,10,-THREE,120,+P,80,-P,+SPACE,20,-SPACE,40";
  private static final boolean RECORDING = Boolean.getBoolean("spec256.games.record");

  private static final Path RECORDED = new File(AGameAsItLooks.TARGET, "games/fingerprints.txt").toPath();

  private static Map<String, Fingerprint> known;

  @BeforeAll
  static void theCollectionIsHere() throws IOException {
    assumeTrue(AGameAsItLooks.GAMES.isDirectory(), "needs " + AGameAsItLooks.GAMES);
    if (RECORDING) {
      Files.createDirectories(RECORDED.getParent());
      Files.deleteIfExists(RECORDED); // a recording starts afresh, not after the last one
    }
    known = new LinkedHashMap<>();
    try (InputStream in = TheGamesAsTheyLookTest.class.getResourceAsStream("/spec256-games/fingerprints.txt")) {
      if (in == null) return;
      for (String line : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\n")) {
        if (line.isBlank() || line.startsWith("#")) continue;
        int colon = line.indexOf(':');
        known.put(line.substring(0, colon), Fingerprint.parse(line.substring(colon + 1)));
      }
    }
  }

  /** The fixed set of the plan: name, its own snapshot (its colours beside it or inside it) and what is played. */
  static Stream<Arguments> theFixedSet() {
    return Stream.of(
        Arguments.of("exolon", "Exolon/EXOLON.ezx", START),
        Arguments.of("knight-lore", "Knight Lore/KNLORE.SNA", START),
        Arguments.of("bruce-lee", "Bruce Lee/brucelee256.SNA", START),
        Arguments.of("renegade", "Renegade/Rene256.sna", START),
        Arguments.of("chuckie-egg", "Chuckie Egg/CHUCKIE.sna", START),
        Arguments.of("dizzy-1", "Dizzy 1/DIZZY1.sna", DIZZY),
        Arguments.of("dizzy-2", "Dizzy 2/DIZZY2.ezx", START),
        Arguments.of("game-over-1", "Game Over 1/GAMEOV1.SNA", GAME_OVER),
        Arguments.of("game-over-2", "Game Over 2/GAMEOV2.SNA", START),
        Arguments.of("phantis", "Phantis/PHANTIS1.SNA", START),
        Arguments.of("jetpac", "Jetpac/JETPAC.SNA", START),
        Arguments.of("cybernoid-2", "Cybernoid 2/Cybernoid_II256.SNA", START));
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("theFixedSet")
  void aGameWithItsOwnColoursLooksAsItDid(String name, String snapshot, String script) throws IOException {
    assumeTrue(new File(AGameAsItLooks.GAMES, snapshot).isFile(), "needs " + snapshot);
    AGameAsItLooks game = AGameAsItLooks.played(snapshot, script);
    assertEquals("Spec256", game.processor(), "played in its colours");

    Fingerprint seen = game.looks(name);

    if (RECORDING) {
      Path file = RECORDED;
      Files.writeString(file, name + ": " + seen + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
      return;
    }
    assertTrue(known.containsKey(name), "no fingerprint for " + name + "; seen " + seen);
    assertEquals(known.get(name), seen, name + " looks as it did");
  }

  @ParameterizedTest(name = "{0}")
  @ValueSource(strings = {"Atic Atac/AticAtac.sna", "Underwurlde/UNDERW.SNA"})
  void paintingWhatChangedIsPaintingItAll(String snapshot) {
    assumeTrue(new File(AGameAsItLooks.GAMES, snapshot).isFile(), "needs " + snapshot);
    AGameAsItLooks whatChanged = AGameAsItLooks.played(snapshot, ""), all = AGameAsItLooks.played(snapshot, "");
    for (String step : NineComparedTest.KEYS.split(","))
      for (int left = step.matches("\\d+") ? Integer.parseInt(step) : 1; left > 0; left--) {
        String one = step.matches("\\d+") ? "1" : step;
        all.speccy.display.refreshAll();
        whatChanged.take(one);
        all.take(one);
        assertArrayEquals(all.speccy.picture.pixels, whatChanged.speccy.picture.pixels, step);
      }
  }

  /**
   * Colours laid where the game already is - chosen in the window, of another copy - bring the screen and the
   * "no picture" bytes of the moment the .GFX was made: the title stays over the room and about half of what the
   * machine lights has no colour (6300 of 13500 pixels in Dizzy 1). F1 of spec256-juegos-mal-plan fixes it.
   */
  @Test
  void dizzyOneColouredMidGameColoursWhatItLights() throws IOException {
    assertMostOfWhatIsLitIsColoured(AGameAsItLooks.played("Dizzy 1/DIZZY1.sna",
        "plain," + DIZZY + ",recolour=Dizzy 1/DIZZY1.GFX,+Z,60,-Z,+SPACE,20,-SPACE,40").looks("dizzy-1-mid-game"));
  }

  /** Same as Dizzy 1: the menu of the .GFX stays over the game, and the score is never coloured. */
  @Test
  void gameOverOneColouredMidGameColoursWhatItLights() throws IOException {
    assertMostOfWhatIsLitIsColoured(AGameAsItLooks.played("Game Over 1/GAMEOV1.SNA",
        "plain," + GAME_OVER + ",recolour=Game Over 1/GAMEOV1.GFX,+P,60,-P,+SPACE,20,-SPACE,40").looks("game-over-1-mid-game"));
  }

  private static void assertMostOfWhatIsLitIsColoured(Fingerprint seen) {
    assertTrue(seen.lost() * 20 < seen.set(), "less than 5% of what is lit has no colour: " + seen);
  }
}
