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

import com.fpetrola.oozx.games.Shelf;
import com.fpetrola.z80.method.colour.Box;
import com.fpetrola.z80.method.colour.BoxesByTag;
import com.fpetrola.z80.method.colour.ColouredBoxes;
import com.fpetrola.z80.method.colour.HeldKeys;
import com.fpetrola.z80.method.colour.PlayerCells;
import com.fpetrola.z80.method.colour.ZoneTag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The boxes by colour are one more source for the map: asked of whoever answers the role, kept for the game so they are not
 * asked twice, read against the memory and the keys as played, and what they say of the player's cells is only told beside
 * what the map holds, agreeing or not - never taken instead.
 */
class TheColoursAreOneMoreSourceTest {
  private static final int FRAMES = 320, X = 0x6000, Y = 0x6001, X_COPY = 0x7000, Y_COPY = 0x7001;
  private static final File RECORDING = new File("game.rzx");
  private static final ZoneTag PLAYER = new ZoneTag(0xB700, 0xBB00, ZoneTag.AT_THE_START, true);

  @TempDir
  Path kept;

  private final AtomicInteger asked = new AtomicInteger(), played = new AtomicInteger();

  private static int x(int frame) {
    return 10 + 3 * (Math.max(frame, 0) / 16);
  }

  private static int y(int frame) {
    return 20 + 2 * ((Math.max(frame, 0) + 8) / 24 % 5);
  }

  /** The player walks right with the joystick, drawn a frame after its cells change; their copies go a frame behind. */
  private final ColouredBoxes answerer = (recording, from, to) -> {
    asked.incrementAndGet();
    BoxesByTag<ZoneTag> boxes = new BoxesByTag<>();
    for (int f = from; f < to; f++) boxes.add(f, PLAYER, new Box(x(f - 1), y(f - 1), x(f - 1) + 15, y(f - 1) + 15));
    return boxes;
  };

  private final ByColour.Replays replays = (recording, from, to) -> {
    played.incrementAndGet();
    HeldKeys keys = new HeldKeys();
    for (int f = from; f < to; f++) keys.read(f, 0x1F, 1);
    return new ByColour.Played() {
      @Override
      public int valueAt(int cell, int frame) {
        return switch (cell) {
          case X -> x(frame);
          case Y -> y(frame);
          case X_COPY -> x(frame - 1);
          case Y_COPY -> y(frame - 1);
          default -> 0;
        };
      }

      @Override
      public HeldKeys keys() {
        return keys;
      }

      @Override
      public int[] cells() {
        return new int[]{X_COPY, Y_COPY, X, Y};
      }
    };
  };

  /** The boxes of a start, kept with a game of this test's own, taken from the shelf anew each time. */
  private ColourCache kept(String start) {
    return keptIn(kept, start);
  }

  static ColourCache keptIn(Path folder, String start) {
    try {
      Path file = Files.writeString(folder.resolve("game.z80"), folder.toString());
      return new ColourCache(Optional.of(Shelf.create().of(file.toString())), start);
    } catch (IOException cannot) {
      throw new UncheckedIOException(cannot);
    }
  }

  private ByColour colours(List<ColouredBoxes> answerers) {
    return new ByColour(() -> answerers, replays);
  }

  private Optional<PlayerCells.Answer<ZoneTag>> find(List<ColouredBoxes> answerers, Set<Integer> keyWritten) {
    return colours(answerers).find(RECORDING, kept("a game"), 0, FRAMES, keyWritten);
  }

  @Test
  void withNobodyToAnswerNothingIsSaidAndNothingPlayed() {
    assertTrue(find(List.of(), Set.of()).isEmpty());
    assertEquals(0, played.get());
  }

  @Test
  void theCellsOfThePlayerAreTheOriginalsOverTheirCopies() {
    PlayerCells.Answer<ZoneTag> answer = find(List.of(answerer), Set.of()).orElseThrow();
    assertEquals(PLAYER, answer.tag());
    assertEquals(X, answer.x(), answer.toString());
    assertEquals(Y, answer.y(), answer.toString());
  }

  @Test
  void theCellsTheKeysWriteBreakTheTie() {
    PlayerCells.Answer<ZoneTag> answer = find(List.of(answerer), Set.of(X_COPY, Y_COPY)).orElseThrow();
    assertEquals(X_COPY, answer.x());
    assertEquals(Y_COPY, answer.y());
  }

  @Test
  void theBoxesAreAskedOnceForAGameAndAStretch() {
    find(List.of(answerer), Set.of()).orElseThrow();
    PlayerCells.Answer<ZoneTag> again = find(List.of(answerer), Set.of()).orElseThrow();
    assertEquals(1, asked.get(), "kept on the disk, not asked again");
    assertEquals(X, again.x());
  }

  /** Another copy starting from another snapshot is another recording: its boxes are its own. */
  @Test
  void anotherStartOfTheSameGameIsAskedAgain() {
    find(List.of(answerer), Set.of()).orElseThrow();
    colours(List.of(answerer)).find(RECORDING, kept("another start"), 0, FRAMES, Set.of()).orElseThrow();
    assertEquals(2, asked.get());
  }

  @Test
  void twoGamesStartingAlikeDoNotShareTheirBoxes() throws IOException {
    find(List.of(answerer), Set.of()).orElseThrow();
    Path other = Files.createDirectory(kept.resolve("other"));
    colours(List.of(answerer)).find(RECORDING, keptIn(other, "a game"), 0, FRAMES, Set.of()).orElseThrow();
    assertEquals(2, asked.get());
  }

  @Test
  void aGameWhoseFileCannotBeReadAnyMoreIsSearchedAllTheSame() throws IOException {
    Path file = Files.writeString(kept.resolve("moved.z80"), "gone");
    ColourCache cache = new ColourCache(Optional.of(Shelf.create().of(file.toString())), "a game");
    Files.delete(file);
    assertEquals(X, colours(List.of(answerer)).find(RECORDING, cache, 0, FRAMES, Set.of()).orElseThrow().x());
  }

  @Test
  void withoutAGameNothingIsKeptAndItAnswersTheSame() {
    for (int twice = 0; twice < 2; twice++)
      assertEquals(X, colours(List.of(answerer)).find(RECORDING, new ColourCache(Optional.empty(), "a game"), 0, FRAMES, Set.of()).orElseThrow().x());
    assertEquals(2, asked.get());
  }

  @Test
  void whatTheColoursSayIsToldBesideTheMapsPickAgreeingOrNot() {
    ByColour colours = colours(List.of(answerer));
    colours.find(RECORDING, kept("a game"), 0, FRAMES, Set.of()).orElseThrow();
    String agrees = colours.told(X, Y), differs = colours.told(X_COPY, Y);
    assertTrue(agrees.contains("6000") && agrees.contains("6001") && agrees.contains("agrees"), agrees);
    assertTrue(differs.contains("differs") && differs.contains("7000"), differs);
  }

  @Test
  void aLiveMapAsksTheColoursOnlyWhenItsWindowSaysWhoAnswers() {
    assertTrue(new LiveMap.Twins() {
    }.colouredBoxes().isEmpty(), "a map made by a test plays no colours unless it says so");
  }

  /** Stopped while it reads -the map was closed, a new game began-, whatever it was reading is neither kept nor told. */
  @Test
  void stoppedWhileItReadsItKeepsAndTellsNothing() throws Exception {
    java.util.concurrent.CountDownLatch asking = new java.util.concurrent.CountDownLatch(1), answering = new java.util.concurrent.CountDownLatch(1);
    ColouredBoxes slow = (recording, from, to) -> {
      asking.countDown();
      try {
        answering.await();
      } catch (InterruptedException stopped) {
        // answers all the same, as a run of Spec256 that does not hear it would
      }
      return answerer.of(recording, from, to);
    };
    ByColour colours = colours(List.of(slow));
    Thread reading = colours.inBackground(() -> new ByColour.Recorded(RECORDING, kept("a game"), false), 0, FRAMES, Set.of());
    asking.await();
    colours.stop();
    answering.countDown();
    reading.join(10_000);
    assertTrue(colours.answer() == null, "no answer told");
    assertEquals("", colours.told(X, Y));
    assertEquals(0, played.get(), "nothing played after it was stopped");
    assertTrue(kept("a game").of(0, FRAMES).isEmpty(), "nothing kept");
  }

  private ByColour colours(List<ColouredBoxes> answerers, long freeMegabytes) {
    return new ByColour(() -> answerers, replays, () -> freeMegabytes << 20);
  }

  @Test
  void whyItIsNotAskedIsAlwaysTold() {
    assertEquals("colours: nobody answers", told(colours(List.of(), 2000), 5000));
    assertEquals("colours: waiting for frames (700/1500)", told(colours(List.of(answerer), 2000), 700));
    assertEquals("colours: not enough memory (free 300 MB, needs 600)", told(colours(List.of(answerer), 300), 5000));
  }

  private static String told(ByColour colours, int played) {
    assertTrue(!colours.worthAsking(played));
    return colours.told(X, Y);
  }

  /** The replay is the long part: while it goes, how far it went is told, so whoever watches sees it move. */
  @Test
  void whileItReplaysItTellsHowFarItWent() throws Exception {
    java.util.concurrent.CountDownLatch halfway = new java.util.concurrent.CountDownLatch(1), goOn = new java.util.concurrent.CountDownLatch(1);
    ByColour.Replays counting = new ByColour.Replays() {
      @Override
      public ByColour.Played of(File recording, int from, int to) {
        return replays.of(recording, from, to);
      }

      @Override
      public ByColour.Played of(File recording, int from, int to, java.util.function.IntConsumer played) {
        played.accept(100);
        halfway.countDown();
        try {
          goOn.await();
        } catch (InterruptedException ignored) {
        }
        played.accept(to);
        return replays.of(recording, from, to);
      }
    };
    ByColour colours = new ByColour(() -> List.of(answerer), counting);
    Thread reading = colours.inBackground(() -> new ByColour.Recorded(RECORDING, kept("a game"), false), 0, FRAMES, Set.of());
    halfway.await();
    assertEquals("colours: searching\u2026 replaying 100/320 frames", colours.told(X, Y));
    goOn.countDown();
    reading.join(10_000);
    assertTrue(colours.answer() != null);
  }

  @Test
  void whileItSearchesAndWhenItFailsItSaysSo() throws Exception {
    java.util.concurrent.CountDownLatch asking = new java.util.concurrent.CountDownLatch(1), answering = new java.util.concurrent.CountDownLatch(1);
    ColouredBoxes broken = (recording, from, to) -> {
      asking.countDown();
      try {
        answering.await();
      } catch (InterruptedException ignored) {
      }
      throw new IllegalStateException("no machine");
    };
    ByColour colours = colours(List.of(broken), 2000);
    assertTrue(colours.worthAsking(5000));
    Thread reading = colours.inBackground(() -> new ByColour.Recorded(RECORDING, kept("a game"), false), 0, FRAMES, Set.of());
    asking.await();
    assertEquals("colours: searching\u2026 reading the boxes by colour", colours.told(X, Y));
    answering.countDown();
    reading.join(10_000);
    String failed = colours.told(X, Y);
    assertTrue(failed.startsWith("colours: failed: ") && failed.contains("no machine"), failed);
  }

  @Test
  void theAnswerIsToldAsTheColours() {
    ByColour colours = colours(List.of(answerer));
    colours.find(RECORDING, kept("a game"), 0, FRAMES, Set.of()).orElseThrow();
    assertTrue(colours.told(X, Y).startsWith("colours: "), colours.told(X, Y));
  }

  @Test
  void offTheMapsOwnPickStays() {
    ByColour colours = colours(List.of(answerer));
    colours.find(RECORDING, kept("a game"), 0, FRAMES, Set.of()).orElseThrow();
    assertEquals("the map's", colours.preferred(false, "the map's", (x, y) -> String.format("%04X %04X", x, y)));
  }

  @Test
  void onThePlayersCellsAreTheColours() {
    ByColour colours = colours(List.of(answerer));
    assertEquals("the map's", colours.preferred(true, "the map's", (x, y) -> "colours"), "no answer yet: the map's");
    colours.find(RECORDING, kept("a game"), 0, FRAMES, Set.of()).orElseThrow();
    assertEquals("6000 6001", colours.preferred(true, "the map's", (x, y) -> String.format("%04X %04X", x, y)));
    assertEquals("the map's", colours.preferred(true, "the map's", (x, y) -> null), "the colours' cells keep nobody: the map's");
  }
}
