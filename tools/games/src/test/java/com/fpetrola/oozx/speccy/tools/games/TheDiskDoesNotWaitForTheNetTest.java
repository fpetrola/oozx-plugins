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

package com.fpetrola.oozx.speccy.tools.games;

import com.fpetrola.oozx.api.Catalogues;
import com.fpetrola.oozx.api.GameEntry;
import com.fpetrola.oozx.api.Hit;
import com.fpetrola.oozx.api.KnowsTheGames;
import com.fpetrola.oozx.api.Score;
import com.fpetrola.oozx.api.ZxInfoApiHandler;
import com.fpetrola.oozx.api.Zxdb;
import com.fpetrola.oozx.speccy.config.OOZxConfiguration;
import com.fpetrola.oozx.speccy.media.LocalGames;
import dev.plugdesk.app.Configuration;
import dev.plugdesk.desk.KnowsAbout;
import dev.plugdesk.desk.Shelves;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.swing.*;
import java.awt.Component;
import java.awt.Container;
import java.awt.event.MouseEvent;
import java.io.File;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/** Everywhere shows what the disk has at once, and what the net answers when it does. */
class TheDiskDoesNotWaitForTheNetTest {
  private static final KnowsTheGames.Slice ANY = KnowsTheGames.Slice.EVERYTHING;
  private final OOZxConfiguration config = Configuration.shared().of(OOZxConfiguration.class);
  private final String id = String.valueOf(9_000_000 + new Random().nextInt(900_000));
  /** What the net was asked, by words and from where, answered when the test says. */
  private final Map<String, CompletableFuture<List<Hit>>> asked = new ConcurrentHashMap<>();
  private final List<String> questions = new CopyOnWriteArrayList<>();
  @TempDir
  Path dir;
  private Path file;
  private volatile GameSearchResult selected;
  private GamesFrame frame;
  private Shelves<GameSearchResult> shelves;

  /** Each browser asks for its filters' values, in one of the ten threads the searches of all of them share. */
  @BeforeAll
  @SuppressWarnings("unchecked")
  static void theWebServicesRest() throws Exception {
    Field refused = Catalogues.class.getDeclaredField("refused");
    refused.setAccessible(true);
    for (String service : List.of(ZxInfoApiHandler.OURS, ZxInfoApiHandler.ZXINFO))
      ((Map<String, Long>) refused.get(null)).put(new ZxInfoApiHandler(service).where(), Long.MAX_VALUE / 2);
    assertTrue(Catalogues.answeringHere());
  }

  @BeforeEach
  @SuppressWarnings("unchecked")
  void aGameOnTheDiskAndANetThatWaits() throws Exception {
    assumeTrue(System.getProperty("user.home").contains("target"), "would touch the real ~/.oozx");
    file = Files.write(dir.resolve("mine.sna"), snapshot());
    assertTrue(LocalGames.learn(file, id, "Disk game", null));
    config.getSnapshotHistory().clear();
    config.addGameFolder(dir.toString());
    LocalGames.library().scan(dir, LocalGames.CERTAINTY);
    frame = onTheWindowsThread(() -> new GamesFrame() {
      @Override
      protected List<Hit> onTheNet(String words, KnowsTheGames.Slice slice, int from) {
        String question = slice.year() == null ? words : words + slice.year();
        questions.add(question);
        return net(question, from).join();
      }

      @Override
      public Shelves.Detail detail(GameSearchResult result, KnowsAbout.About about) {
        selected = result;
        return super.detail(result, about);
      }
    });
    shelves = (Shelves<GameSearchResult>) Arrays.stream(frame.getContentPane().getComponents())
        .filter(Shelves.class::isInstance).findFirst().orElseThrow();
  }

  @AfterEach
  void forgetTheFolder() {
    asked.values().forEach(one -> one.complete(List.of()));
    config.getGameFolders().remove(dir.toString());
    config.save();
    for (File each : dir.toFile().listFiles()) LocalGames.library().forget(each.toPath());
  }

  /** Or the next run, in the same home, would find every game it can teach taught. */
  @AfterAll
  static void forgetWhatWasTaught() throws Exception {
    if (System.getProperty("user.home").contains("target")) Files.deleteIfExists(LocalGames.learntFile());
  }

  @Test
  void theDisksGamesAreShownWhileTheNetIsAskedAndJoinedInOneTileWhenItAnswers() throws Exception {
    shows("Disk game");
    assertTrue(asked.containsKey(" 0"), "the net was not asked meanwhile");
    GameSearchResult onDisk = selected;
    assertEquals("on disk", frame.card(onDisk).line());

    net("", 0).complete(List.of(hit(id, "Disk game", 7), hit("9999999", "Net game", 9)));

    shows("Disk game", "Net game");
    assertSame(onDisk, selected);
    assertEquals(7, onDisk.votes);
    assertTrue(onDisk.files.contains(file.toString()) && onDisk.files.size() > 1, onDisk.files.toString());
    assertTrue(frame.card(onDisk).line().endsWith("  -  on disk"), "the net's entry is not a copy here");
    assertTrue(frame.card(onDisk).chips().contains("Here"), frame.card(onDisk).chips().toString());
  }

  @Test
  void thePlaceAndTheCardChosenStayWhenTheNetArrives() throws Exception {
    for (int i = 10; i < 50; i++) Files.write(dir.resolve("mine" + i + ".sna"), snapshot());
    LocalGames.library().scan(dir, LocalGames.CERTAINTY);
    onTheWindowsThread(() -> {
      shelves.type("m");
      return null;
    });
    await(shown -> shown.size() == 41);
    settle();
    JScrollBar place = onTheWindowsThread(() -> {
      Component card = named(frame, "mine20.sna");
      card.dispatchEvent(new MouseEvent(card, MouseEvent.MOUSE_CLICKED, 0, 0, 1, 1, 1, false, MouseEvent.BUTTON1));
      return ((JScrollPane) SwingUtilities.getAncestorOfClass(JScrollPane.class, named(frame, "mine20.sna"))).getVerticalScrollBar();
    });
    GameSearchResult chosen = selected;
    assertEquals("mine20.sna", chosen.title);
    settle();
    onTheWindowsThread(() -> {
      place.setValue(300);
      return null;
    });
    assertEquals(300, onTheWindowsThread(place::getValue), "the shelves cannot be scrolled here");

    net("m", 0).complete(List.of(hit("9999999", "Net game m", 9)));
    await(shown -> shown.contains("Net game m"));
    settle();

    assertEquals(300, onTheWindowsThread(place::getValue));
    assertSame(chosen, selected);
  }

  @Test
  void aNetThatAnswersBeforeTheDisksAreLaidOutIsWhatStays() throws Exception {
    shows("Disk game");
    shelves.type("game");
    while (!asked.containsKey("game 0")) Thread.onSpinWait();
    onTheWindowsThread(() -> {
      Thread.sleep(1000);
      net("game", 0).complete(List.of(hit("9999999", "Net game", 9)));
      Thread.sleep(500);
      return null;
    });

    shows("Disk game", "Net game");
    keepsShowing("Disk game", "Net game");
  }

  @Test
  void onlyTheCopiesOnTheDiskAreCounted() throws Exception {
    Files.copy(file, dir.resolve("another.sna"));
    LocalGames.library().scan(dir, LocalGames.CERTAINTY);
    var found = onTheWindowsThread(() -> frame.on("Everywhere", "disk"));
    net("disk", 0).complete(List.of(hit(id, "Disk game", 7)));

    List<GameSearchResult> cards = found.get();

    assertEquals(1, cards.size());
    assertEquals("2 on disk", frame.card(cards.getFirst()).line());
    assertTrue(frame.card(cards.getFirst()).chips().contains("2 here"));
  }

  @Test
  void aLateAnswerOfAnOldSearchIsIgnored() throws Exception {
    shows("Disk game");
    onTheWindowsThread(() -> {
      shelves.type("game");
      return null;
    });
    await(shown -> asked.containsKey("game 0"));

    net("", 0).complete(List.of(hit("9999998", "Old answer game", 1)));
    keepsShowing("Disk game");
    net("game", 0).complete(List.of(hit("9999999", "Net game", 9)));

    shows("Disk game", "Net game");
  }

  @Test
  void aLateAnswerDoesNotLandOnAnotherShelfAskedTheSameWords() throws Exception {
    onTheWindowsThread(() -> {
      shelves.type("game");
      return null;
    });
    shows("Disk game");
    onTheWindowsThread(() -> {
      shelves.shelf(GamesFrame.PLAYED);
      return null;
    });
    shows();

    net("game", 0).complete(List.of(hit("9999999", "Net game", 9)));

    keepsShowing();
  }

  @Test
  void aLateAnswerDoesNotLandOnTheSameWordsWithAnotherFilter() throws Exception {
    shows("Disk game");
    onTheWindowsThread(() -> {
      net("", 0).complete(List.of(hit("9999998", "Of any year", 1)));
      Thread.sleep(300);
      frame.search(of1984(null, null));
      return null;
    });

    keepsShowing("Disk game");
    net("1984", 0).complete(List.of(hit("9999999", "Of 1984", 9)));
    shows("Of 1984");
  }

  @Test
  void whatIsChosenInOneGoIsLookedForOnce() throws Exception {
    shows("Disk game");
    onTheWindowsThread(() -> {
      frame.search(of1984("a", "On this machine"));
      shelves.shelf("Everywhere");
      shelves.type("ab");
      frame.search(of1984(null, null));
      return null;
    });
    await(shown -> asked.containsKey("ab1984 0"));
    Thread.sleep(500);

    assertEquals(List.of("", "ab1984"), questions);
  }

  @Test
  void clearingTheFiltersStaysOnTheFolder() throws Exception {
    onTheWindowsThread(() -> {
      frame.search(of1984("game", dir.toString()));
      ((JButton) Arrays.stream(((Container) shelves.getComponent(0)).getComponents()).flatMap(part -> Arrays.stream(((Container) part).getComponents()))
          .filter(part -> part instanceof JButton button && button.getText().equals("Clear filters")).findFirst().orElseThrow()).doClick();
      return null;
    });

    assertEquals(dir.toString(), onTheWindowsThread(shelves::shelf));
    assertEquals("game", onTheWindowsThread(shelves::words));
    assertEquals(ANY, onTheWindowsThread(frame::search).slice());
  }

  private static GamesFrame.Search of1984(String words, String where) {
    return new GamesFrame.Search(words, where, "As found", new KnowsTheGames.Slice(1984, null, null), false, false, true, false, false);
  }

  @Test
  void aCancelledSearchDoesNotWaitForASilentNet() throws Exception {
    var finding = onTheWindowsThread(() -> frame.on("Everywhere", "nothing here"));
    Thread worker = Thread.ofPlatform().start(() -> assertThrows(RuntimeException.class, finding::get));
    await(shown -> asked.containsKey("nothing here 0"));
    Thread.sleep(500);

    worker.interrupt();

    assertTrue(worker.join(java.time.Duration.ofSeconds(5)), "still waiting for the net");
  }

  @Test
  void aFirstPageWithNothingToShowStillGoesOn() throws Exception {
    shows("Disk game");
    Hit book = hit("9999998", "A book", 1);
    book._source.contentType = "BOOK";
    net("", 0).complete(List.of(book));
    net("", 1).complete(List.of(hit("9999999", "Next game", 1)));
    await(shown -> frame.more("Everywhere", "", List.of()) != null);

    var more = onTheWindowsThread(() -> frame.more("Everywhere", "", List.of()));

    assertEquals(List.of("Next game"), more.get().stream().map(one -> one.title).toList());
  }

  @Test
  void aNetThatFailsLeavesTheDisksGames() throws Exception {
    shows("Disk game");

    net("", 0).completeExceptionally(new IllegalStateException("no net"));

    keepsShowing("Disk game");
  }

  @Test
  void withNothingOnTheDiskToShowTheNetIsWaitedFor() throws Exception {
    look("disk", "As found", true);
    var finding = CompletableFuture.supplyAsync(onTheWindowsThread(() -> frame.on("Everywhere", "disk")));
    Thread.sleep(500);
    assertFalse(finding.isDone());

    net("disk", 0).complete(List.of(hit(id, "Disk game", 7)));

    assertEquals(List.of("Disk game"), finding.get(10, TimeUnit.SECONDS).stream().map(one -> one.title).toList());
  }

  @Test
  void theOrderAskedForHoldsOnceTheNetAnswers() throws Exception {
    look("game qq", "Most known", false);
    await(shown -> asked.containsKey("game qq 0"));
    net("game qq", 0).complete(List.of(hit("9999998", "Few voted", 1), hit("9999999", "Many voted", 9)));

    shows("Many voted", "Few voted");
  }

  @Test
  void whatComesAfterIsAskedForOnlyOnceTheFirstOfTheNetIsShown() throws Exception {
    shows("Disk game");
    assertNull(onTheWindowsThread(() -> frame.more("Everywhere", "", List.of())));

    net("", 0).complete(List.of(hit("9999999", "Net game", 9)));
    shows("Disk game", "Net game");

    net("", 1).complete(List.of(hit("9999998", "Next game", 1)));
    var more = onTheWindowsThread(() -> frame.more("Everywhere", "", List.of()));
    assertNotNull(more);
    assertEquals(List.of("Next game"), more.get().stream().map(one -> one.title).toList());
  }

  /** The disk's game comes again in the second page, with one of the first: neither is shown twice, and it ends. */
  @Test
  void thePagesFollowOneAnotherWithNoGameTwiceUntilTheyEnd() throws Exception {
    shows("Disk game");
    net("", 0).complete(List.of(hit("9999991", "Game 1", 9), hit("9999992", "Game 2", 8)));
    shows("Disk game", "Game 1", "Game 2");
    net("", 2).complete(List.of(hit("9999992", "Game 2", 8), hit(id, "Disk game", 7), hit("9999993", "Game 3", 6)));
    net("", 5).complete(List.of(hit("9999993", "Game 3", 6), hit("9999994", "Game 4", 5)));
    net("", 7).complete(List.of());
    List<GameSearchResult> shown = new ArrayList<>(java.util.stream.Stream.of(id, "9999991", "9999992")
        .map(known -> new GameSearchResult(known, known, null, null, null, null)).toList());

    for (List<String> next : List.of(List.of("Game 3"), List.of("Game 4"), List.<String>of())) {
      List<GameSearchResult> page = onTheWindowsThread(() -> frame.more("Everywhere", "", List.copyOf(shown))).get();
      assertEquals(next, page.stream().map(one -> one.title).toList());
      shown.addAll(page);
    }
  }

  /** Thousands of games are listed by name; what ZXDB says of them is asked of the few whose cards are seen. */
  @Test
  void whatOnlyACardShowsIsAskedWhenItIsGoingToBeSeen() throws Exception {
    Path named = Files.write(dir.resolve("another.sna"), snapshot());
    GameEntry known = new Zxdb().search("jack", ANY).stream().map(hit -> hit._source)
        .filter(game -> game.originalYearOfRelease != null && LocalGames.learn(named, game.id, game.title, null)).findFirst().orElseThrow();
    LocalGames.library().scan(dir, LocalGames.CERTAINTY);

    GameSearchResult listed = onTheWindowsThread(() -> frame.on("On this machine", known.title)).get().getFirst();
    assertNull(listed.subtitle);
    frame.aboutToShow(List.of(listed));
    assertEquals(known.originalYearOfRelease, listed.year, listed.id + " " + listed.title + " for " + known.id + " " + known.title);
    assertTrue(listed.subtitle.startsWith(String.valueOf(known.originalYearOfRelease)), listed.subtitle);

    for (int year : new int[]{known.originalYearOfRelease, known.originalYearOfRelease - 1}) {
      onTheWindowsThread(() -> {
        frame.search(new GamesFrame.Search(known.title, "On this machine", "As found", new KnowsTheGames.Slice(year, null, null), false, false, true, false, false));
        return null;
      });
      shows(year == known.originalYearOfRelease ? new String[]{known.title} : new String[0]);
    }
  }

  /** What the filters leave out page after page is not asked for to the end of a catalogue of forty thousand. */
  @Test
  void aFilterNothingPassesStopsAsking() throws Exception {
    GameSearchResult leftOut = endless(true);

    assertNull(leftOut);
    assertEquals(11, questions.stream().filter("disk"::equals).count(), "the first page and ten more");
  }

  @Test
  void theOnesAlreadyHereAreNotTakenForTheEnd() throws Exception {
    assertEquals("Game 700", endless(false).title);
  }

  /** The next to show of a net of pages of sixty: of games with no map when those are to be left out, or else the first seven hundred here. */
  private GameSearchResult endless(boolean withAMap) throws Exception {
    onTheWindowsThread(() -> {
      frame.search(new GamesFrame.Search("disk", "Everywhere", "As found", ANY, false, withAMap, false, false, false));
      return null;
    });
    await(shown -> asked.containsKey("disk 0"));
    net("disk", 0).complete(List.of(plain(0)));
    await(shown -> frame.more("Everywhere", "disk", List.of()) != null);
    List<GameSearchResult> here = java.util.stream.IntStream.range(0, withAMap ? 0 : 700)
        .mapToObj(each -> new GameSearchResult(plain(each)._id, "", null, null, null, null)).toList();
    for (int from = 1; from < 1500; from += 60)
      net("disk", from).complete(java.util.stream.IntStream.range(from, from + 60).mapToObj(TheDiskDoesNotWaitForTheNetTest::plain).toList());
    return onTheWindowsThread(() -> frame.more("Everywhere", "disk", here)).get().stream().findFirst().orElse(null);
  }

  private static Hit plain(int number) {
    Hit hit = new Hit();
    hit._id = String.valueOf(8_000_000 + number);
    hit._source = new GameEntry();
    hit._source.title = "Game " + number;
    hit._source.contentType = "SOFTWARE";
    hit._source.releases = List.of();
    return hit;
  }

  /** Unlike any other, with a header it can be read by: interrupts in mode 1 and the stack in memory. */
  private static byte[] snapshot() {
    byte[] unlike = new byte[49179];
    new Random().nextBytes(unlike);
    System.arraycopy(new byte[]{0, (byte) 0x80, 1, 0}, 0, unlike, 23, 4);
    return unlike;
  }

  /** Laid out until nothing is left to answer to: each size it takes lays it out again. */
  private void settle() throws Exception {
    for (int i = 0; i < 5; i++) onTheWindowsThread(() -> {
      layOut(frame);
      return null;
    });
  }

  /** As a window on a screen would be: here there is none to do it. */
  private static void layOut(Container of) {
    of.doLayout();
    for (Component each : of.getComponents()) if (each instanceof Container inside) layOut(inside);
  }

  private static Component named(Container in, String name) {
    for (Component each : in.getComponents()) {
      Component found = name.equals(each.getName()) ? each : each instanceof Container inside ? named(inside, name) : null;
      if (found != null) return found;
    }
    return null;
  }

  private CompletableFuture<List<Hit>> net(String words, int from) {
    return asked.computeIfAbsent(words + " " + from, any -> new CompletableFuture<>());
  }

  private void look(String words, String order, boolean withAMap) throws Exception {
    onTheWindowsThread(() -> {
      frame.search(new GamesFrame.Search(words, "Everywhere", order, ANY, false, withAMap, true, false, false));
      return null;
    });
  }

  private static Hit hit(String id, String title, int votes) {
    Hit hit = new Hit();
    hit._id = id;
    hit._source = new Zxdb().game("0003012");
    hit._source.title = title;
    hit._source.score = new Score();
    hit._source.score.score = 8.0;
    hit._source.score.votes = votes;
    return hit;
  }

  private void shows(String... titles) throws Exception {
    await(shown -> shown.equals(List.of(titles)));
  }

  private void keepsShowing(String... titles) throws Exception {
    for (int i = 0; i < 10; i++) {
      assertEquals(List.of(titles), onTheWindowsThread(shelves::shown));
      Thread.sleep(50);
    }
  }

  private void await(Predicate<List<String>> so) throws Exception {
    List<String> shown = List.of();
    for (int i = 0; i < 200; i++) {
      shown = onTheWindowsThread(shelves::shown);
      if (so.test(shown)) return;
      Thread.sleep(50);
    }
    throw new AssertionError("shows " + shown + ", the net asked for " + asked.keySet());
  }

  private static <T> T onTheWindowsThread(Callable<T> asking) throws Exception {
    FutureTask<T> task = new FutureTask<>(asking);
    SwingUtilities.invokeAndWait(task);
    return task.get();
  }
}
