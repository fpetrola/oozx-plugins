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

import com.fpetrola.oozx.api.GameDetail;
import com.fpetrola.oozx.api.Hit;
import com.fpetrola.oozx.api.Zxdb;
import com.fpetrola.oozx.games.Shelf;
import com.fpetrola.oozx.games.TheGame;
import com.fpetrola.oozx.rzx.RzxOption;
import com.fpetrola.oozx.speccy.config.OOZxConfiguration;
import com.fpetrola.oozx.speccy.devices.Desk;
import com.fpetrola.oozx.speccy.media.LocalGames;
import com.sun.net.httpserver.HttpServer;
import dev.plugdesk.app.Configuration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.fpetrola.oozx.speccy.devices.DraggedGame;
import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.net.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import java.util.*;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.IntStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/** What the browser, the favourites and the history give the desk when a game is opened. */
class OpeningHandsTheGameTest {
  private final OOZxConfiguration config = Configuration.shared().of(OOZxConfiguration.class);
  private final List<TheGame> opened = new ArrayList<>();
  private final List<String> saved = new ArrayList<>();
  private final List<String> questions = new ArrayList<>();
  @TempDir
  Path dir;
  private final Map<String, byte[]> served = new HashMap<>();
  private final BlockingQueue<String> learnt = new LinkedBlockingQueue<>();
  private final GameSearchResult.Learner before = GameSearchResult.learner;
  private final BlockingQueue<String> requested = new LinkedBlockingQueue<>();
  private boolean bringing;
  private boolean stillOpening;
  private HttpServer web;
  private String at;

  @BeforeEach
  void aDeskThatOnlyListens() throws IOException {
    assumeTrue(System.getProperty("user.home").contains("target"), "would touch the real ~/.oozx");
    config.setFavorites(new ArrayList<>());
    config.getSnapshotHistory().clear();
    web = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    web.createContext("/", exchange -> {
      requested.add(exchange.getRequestURI().getPath());
      byte[] bytes = served.get(exchange.getRequestURI().getPath());
      exchange.sendResponseHeaders(bytes == null ? 404 : 200, bytes == null ? -1 : bytes.length);
      if (bytes != null) exchange.getResponseBody().write(bytes);
      exchange.close();
    });
    web.start();
    at = "http://127.0.0.1:" + web.getAddress().getPort() + "/";
    Desk.isRunBy(new Desk() {
      public OOZxConfiguration configuration() {
        return config;
      }

      public List<String> machines() {
        return List.of("Spectrum 48K", "Spectrum 128K");
      }

      public void open(TheGame game, Runnable whenDone) {
        opened.add(game);
        if (bringing) game.fileHandedTo(file -> file);
        if (!stillOpening) whenDone.run();
      }

      /** As the app does: the entry of that file makes its own game again. */
      public void openSaved(OOZxConfiguration.SnapshotHistoryEntry entry) {
        saved.add(entry.getFilePath());
        opened.add(entry.on(Shelf.create(), parts -> ""));
      }

      public String choosePart(String label, List<String> parts) {
        questions.add(label + " " + parts);
        return parts.getLast();
      }
    });
  }

  @AfterEach
  void stop() {
    if (web != null) web.stop(0);
    Desk.isRunBy(null);
    GameSearchResult.learner = before;
  }

  @Test
  void aSearchOpensTheGameWithTheMachinePickedAndTheHistoryBringsBothBack() {
    click(new GamesFrame().menu(result("9999999", "game.z80")), "Load Game", "Play on machine", "Spectrum 128K");

    assertGame(only(opened), "9999999", "Spectrum 128K", at + "game.z80");
    config.played(only(opened), "A game");
    opened.clear();
    press(new HistoryFrame());

    assertEquals(List.of(at + "game.z80"), saved);
    assertGame(only(opened), "9999999", "Spectrum 128K", at + "game.z80");
  }

  @Test
  void theMachinePickedOnACardIsTheOneItsFavouriteBringsBack() {
    GameSearchResult result = result("9999999", "game.z80");
    GamesFrame frame = new GamesFrame();
    click(frame.menu(result), "Load Game", "Play on machine", "Spectrum 128K");
    click(frame.menu(result), "Add to Favourites");
    opened.clear();

    FavoritesFrame favorites = new FavoritesFrame();
    find(favorites, JList.class).findFirst().orElseThrow().setSelectedIndex(0);
    button(favorites, "Open this favourite again").doClick();

    assertGame(only(opened), "9999999", "Spectrum 128K", at + "game.z80");
  }

  @Test
  void openingACardAsItComesHasTheCataloguesMachine() {
    GameSearchResult result = result("9999999", "game.tap");
    result.machine = "ZX-Spectrum 48K/128K";

    new GamesFrame().open(result);

    assertGame(only(opened), "9999999", "Spectrum 128K", at + "game.tap");
    assertFalse(only(opened).isHere());
  }

  @Test
  void aMachinePickedForAGameOfNoCatalogueComesWithTheGameAndTheStarKeepsIt() {
    GameSearchResult result = result(null, "unknown.z80");
    GamesFrame frame = new GamesFrame();

    click(frame.menu(result), "Load Game", "Play on machine", "Spectrum 128K");
    click(frame.menu(result), "Add to Favourites");

    assertEquals(Optional.of("Spectrum 128K"), only(config.getFavorites()).on(Shelf.create(), parts -> "").machine());
    assertEquals(Optional.of("Spectrum 128K"), only(opened).machine());
    assertEquals(Optional.empty(), only(opened).inTheCatalogue());
  }

  @Test
  void aRecordingOfACardIsHandedAsItsGameAndAsksThePartOnce() throws IOException {
    GameSearchResult result = result("9999999", null);
    result.recordings = List.of(new RzxOption("a recording", zip("played.zip", "a.rzx", "b.rzx").toUri().toString()));
    GamesFrame frame = new GamesFrame();

    frame.open(result);
    click(frame.menu(result), "Play Recording", "a recording");

    assertEquals(2, opened.size());
    opened.forEach(game -> {
      assertEquals("9999999", game.inTheCatalogue().orElseThrow().id());
      assertEquals("A game", game.inTheCatalogue().orElseThrow().title());
    });
    assertEquals("b.rzx", nameOf(opened.getFirst()));
    assertEquals("b.rzx", nameOf(opened.getFirst()));
    assertEquals(List.of("A game [a.rzx, b.rzx]"), questions);
  }

  @Test
  void aRecordingOfTheGameCardIsHandedAsItsGame() throws IOException {
    GameDetail known = known("9999999");

    Desk.theOne().open(GameCard.card(known, null).game(at + "played.rzx"), () -> { });

    assertEquals("9999999", only(opened).inTheCatalogue().orElseThrow().id());
    assertEquals(at + "played.rzx", only(opened).origin());
  }

  @Test
  void aFavouriteWithNoPartNotedAsksWhichOne() throws IOException {
    config.addFavorite(new OOZxConfiguration.Favorite(zip("sides.zip", "a.tap", "b.tap").toString(), "Sides", "GAME", null));
    FavoritesFrame favorites = new FavoritesFrame();
    find(favorites, JList.class).findFirst().orElseThrow().setSelectedIndex(0);

    button(favorites, "Open this favourite again").doClick();

    assertEquals("b.tap", nameOf(only(opened)));
    assertEquals(List.of("Sides [a.tap, b.tap]"), questions);
  }

  @Test
  void theStarStaysWhenAnotherVersionIsLoaded() {
    GameSearchResult result = result("9999999", "game.z80");
    result.files = List.of(at + "game.z80", at + "game.tap");
    GamesFrame frame = new GamesFrame();
    click(frame.menu(result), "Add to Favourites");

    click(frame.menu(result), "Load Version", "game.tap", "Play default");

    assertEquals(at + "game.tap", only(opened).origin());
    click(frame.menu(result), "Remove from Favourites");
    assertEquals(List.of(), config.getFavorites());
  }

  @Test
  void aFavouriteOfNoCatalogueDoesNotTakeThePartOfItsZipForAnId() {
    config.addFavorite(new OOZxConfiguration.Favorite(at + "games.zip", "Side B", "GAME", null, "b.tap"));
    GamesFrame frame = new GamesFrame();

    GameSearchResult card = only(frame.on(GamesFrame.FAVOURITES, "").get());

    assertNull(card.id);
    frame.open(card);
    assertEquals(Optional.empty(), only(opened).inTheCatalogue());
    assertEquals(at + "games.zip", only(opened).origin());
  }

  @Test
  void aPlayedAddressIsNotShownAsAFileOfThisMachine() {
    config.played(Shelf.create().of(at + "game.z80", parts -> "", TheGame.InTheCatalogue.of("9999999", "A game",
        Optional.of("Spectrum 128K"))), "A game");
    GamesFrame frame = new GamesFrame();

    GameSearchResult card = only(frame.on(GamesFrame.PLAYED, "").get());

    assertFalse(card.onThisMachine());
    assertEquals("9999999", card.id);
    frame.open(card);
    assertEquals(List.of(), saved);
    assertGame(only(opened), "9999999", "Spectrum 128K", at + "game.z80");
  }

  @Test
  void removingThePartOfAZipLeavesTheOtherPartsAndFavourites() {
    part(at + "games.zip", "a.tap", null);
    config.addFavorite(new OOZxConfiguration.Favorite(at + "other.z80", "other", "GAME", null));
    part(at + "games.zip", "b.tap", null);
    part(at + "games.zip", "c.tap", null);
    FavoritesFrame favorites = new FavoritesFrame();
    find(favorites, JList.class).findFirst().orElseThrow().setSelectedIndex(2);
    button(favorites, "Forget this favourite").doClick();

    assertEquals(List.of("a.tap", "other", "c.tap"), titles());

    GamesFrame frame = new GamesFrame();
    click(frame.menu(only(frame.on(GamesFrame.FAVOURITES, "c.tap").get())), "Remove from Favourites");

    assertEquals(List.of("a.tap", "other"), titles());
  }

  @Test
  void pickingAMachineKeepsThePartOfTheFavouriteAndItsStarOnlyForgetsThatOne() throws IOException {
    Path zip = zip("games.zip", "a.tap", "b.tap");
    part(zip.toString(), "a.tap", "9999999");
    part(zip.toString(), "b.tap", "9999999");
    GamesFrame frame = new GamesFrame();
    GameSearchResult b = only(frame.on(GamesFrame.FAVOURITES, "b.tap").get());

    click(frame.menu(b), "Load Game", "Play on machine", "Spectrum 128K");
    frame.open(b);

    for (TheGame game : opened) {
      assertEquals("b.tap", game.fileHandedTo(file -> file.getFileName().toString()));
      assertEquals(Optional.of("Spectrum 128K"), game.machine());
    }
    assertEquals(2, opened.size());
    click(frame.menu(b), "Remove from Favourites");
    assertEquals(List.of("a.tap"), titles());
  }

  @Test
  void aRecordingKeptFromAFolderWithSpacesOpensAndIsKnownAsKept() throws IOException {
    Path recording = Files.createFile(Files.createDirectories(dir.resolve("my games")).resolve("played.rzx"));
    config.addFavorite(new OOZxConfiguration.Favorite(recording.toString(), "A recording", "RECORDING", null));
    GamesFrame frame = new GamesFrame();
    GameSearchResult card = only(frame.on(GamesFrame.FAVOURITES, "").get());

    frame.open(card);

    assertEquals(recording.toString(), only(opened).origin());
    click(frame.menu(card), "Remove from Favourites");
    assertEquals(List.of(), config.getFavorites());
  }

  @Test
  void zxdbDoesNotReplaceTheMachineAFavouriteWasKeptWith() {
    Hit manicMiner = new Zxdb().games(List.of("3012")).getFirst();
    assertNotEquals("Spectrum 128K", GamesFrame.emulated(manicMiner._source.machineType));
    config.keep(Shelf.create().of(at + "mm.z80", parts -> "", TheGame.InTheCatalogue.of(manicMiner._id, "Manic Miner",
        Optional.of("Spectrum 128K"))), "Manic Miner");
    GamesFrame frame = new GamesFrame();

    GameSearchResult card = only(frame.on(GamesFrame.FAVOURITES, "").get());

    assertEquals(Optional.of("Spectrum 128K"), card.game(card.filename).machine());
  }

  @Test
  void twoHundredSearchResultsAskTheNetForNothing() {
    GamesFrame frame = new GamesFrame();
    List<Hit> hits = new Zxdb().games(IntStream.range(1, 1000).mapToObj(String::valueOf).toList()).stream()
        .filter(hit -> "SOFTWARE".equals(hit._source.contentType)).limit(200).toList();
    ProxySelector before = ProxySelector.getDefault();
    Thread here = Thread.currentThread();
    List<URI> wanted = new ArrayList<>();
    ProxySelector.setDefault(new ProxySelector() {
      public List<Proxy> select(URI uri) {
        if (Thread.currentThread() != here) return before.select(uri);
        wanted.add(uri);
        return List.of(new Proxy(Proxy.Type.HTTP, web.getAddress()));
      }

      public void connectFailed(URI uri, SocketAddress address, IOException failed) {
      }
    });
    try {
      List<GameSearchResult> cards = frame.fromTheCatalogue(hits);
      cards.stream().filter(card -> card.filename != null).forEach(card -> {
        TheGame game = card.game(card.filename);
        assertEquals(card.id, game.inTheCatalogue().orElseThrow().id());
        game.isHere();
        assertNotNull(game.origin());
      });
      assertEquals(200, cards.size());
    } finally {
      ProxySelector.setDefault(before);
    }
    assertEquals(List.of(), wanted);
  }

  @Test
  void aFavouriteOfNoCatalogueKeepsItsPartWhenAMachineIsPicked() throws IOException {
    part(zip("games.zip", "a.tap", "b.tap").toString(), "a.tap", null);
    GamesFrame frame = new GamesFrame();

    click(frame.menu(only(frame.on(GamesFrame.FAVOURITES, "").get())), "Load Game", "Play on machine", "Spectrum 128K");

    assertEquals("a.tap", nameOf(only(opened)));
    assertEquals(Optional.of("Spectrum 128K"), only(opened).machine());
  }

  @Test
  void theStarOfAPlayedCardSpeaksOfItsPartAlone() throws IOException {
    Path zip = zip("games.zip", "a.tap", "b.tap");
    part(zip.toString(), "a.tap", "9999999");
    config.addFavorite(new OOZxConfiguration.Favorite(at + "other.z80", "other", "GAME", null));
    playedPart(zip, "b.tap");
    GamesFrame frame = new GamesFrame();
    GameSearchResult card = only(frame.on(GamesFrame.PLAYED, "").get());

    click(frame.menu(card), "Add to Favourites");

    assertEquals(List.of("a.tap", "other", "b.tap"), titles());
    assertEquals("b.tap", config.getFavorites().getLast().getEntry());
    part(zip.toString(), "c.tap", "9999999");
    click(frame.menu(card), "Remove from Favourites");
    assertEquals(List.of("a.tap", "other", "c.tap"), titles());
    assertEquals(List.of(), opened);
  }

  @Test
  void pickingAMachineOnAPlayedCardKeepsItsPartAlsoAsAFavourite() throws IOException {
    playedPart(zip("games.zip", "a.tap", "b.tap"), "a.tap");
    GamesFrame frame = new GamesFrame();
    GameSearchResult card = only(frame.on(GamesFrame.PLAYED, "").get());

    click(frame.menu(card), "Load Game", "Play on machine", "Spectrum 128K");
    click(frame.menu(card), "Add to Favourites");

    assertEquals("a.tap", nameOf(only(opened)));
    assertEquals(Optional.of("Spectrum 128K"), only(opened).machine());
    assertFavourite("a.tap", "Spectrum 128K");
    assertEquals(List.of(), questions);
  }

  @Test
  void theMachinePickedOnAFavouriteCardIsKeptWithItsPart() throws IOException {
    part(zip("games.zip", "a.tap", "b.tap").toString(), "b.tap", "9999999");
    GamesFrame frame = new GamesFrame();
    GameSearchResult card = only(frame.on(GamesFrame.FAVOURITES, "").get());
    click(frame.menu(card), "Load Game", "Play on machine", "Spectrum 128K");

    click(frame.menu(card), "Remove from Favourites");
    click(frame.menu(card), "Add to Favourites");

    assertEquals("b.tap", nameOf(only(opened)));
    assertFavourite("b.tap", "Spectrum 128K");
  }

  @Test
  void aMachinePickedForAKeptFileOfNoCatalogueComesWithTheGame() {
    config.addFavorite(new OOZxConfiguration.Favorite(at + "unknown.z80", "unknown", "GAME", null));
    GamesFrame frame = new GamesFrame();

    click(frame.menu(only(frame.on(GamesFrame.FAVOURITES, "").get())), "Load Game", "Play on machine", "Spectrum 128K");

    assertEquals(Optional.of("Spectrum 128K"), only(opened).machine());
  }

  @Test
  void aKeptOrPlayedFileTheLibraryKnowsIsOpenedOnTheMachinePicked() throws IOException {
    byte[] bytes = new byte[49179];
    new Random().nextBytes(bytes);
    Path file = Files.write(dir.resolve("known.sna"), bytes);
    String id = String.valueOf(9_000_000 + new Random().nextInt(900_000));
    assertTrue(LocalGames.learn(file, id, "A game", null));
    assertNotNull(LocalGames.whoIs(file));
    config.addFavorite(new OOZxConfiguration.Favorite(file.toString(), "known", "GAME", null));
    config.played(Shelf.create().of(file.toString()), "known");
    GamesFrame frame = new GamesFrame();

    for (String shelf : List.of(GamesFrame.FAVOURITES, GamesFrame.PLAYED)) {
      GameSearchResult card = only(frame.on(shelf, "").get());
      assertEquals(id, card.id);
      click(frame.menu(card), "Load Game", "Play on machine", "Spectrum 128K");
    }

    assertEquals(2, opened.size());
    opened.forEach(game -> assertEquals(Optional.of("Spectrum 128K"), game.machine()));
  }

  @Test
  void aPlayedCardClickedTwiceWhileItComesIsOpenedOnce() {
    config.played(Shelf.create().of(at + "game.z80"), "A game");
    GamesFrame frame = new GamesFrame();
    GameSearchResult card = only(frame.on(GamesFrame.PLAYED, "").get());
    stillOpening = true;

    frame.open(card);
    frame.open(card);

    assertEquals(1, opened.size() + saved.size());
  }

  @Test
  void aCardWithOnlyARecordingClickedTwiceWhileItComesIsOpenedOnce() {
    GameSearchResult result = result("9999999", null);
    result.recordings = List.of(new RzxOption("a recording", at + "played.rzx"));
    GamesFrame frame = new GamesFrame();
    stillOpening = true;

    frame.open(result);
    frame.open(result);

    assertEquals(1, opened.size());
  }

  @Test
  void aCardDraggedCarriesWhatItCanStartWithAndBringsNothing() throws Exception {
    GameSearchResult result = result("9999999", "game.z80");
    result.files = List.of(at + "game.z80", at + "denied/game.tap");
    result.recordings = List.of(new RzxOption("a recording", at + "played.rzx"));
    GamesFrame frame = new GamesFrame();

    DraggedGame card = frame.carried(result);

    List<String> offered = new ArrayList<>();
    card.offer((title, files, recordings) -> {
      offered.add(title);
      Stream.concat(files.stream(), recordings.stream()).map(TheGame::origin).forEach(offered::add);
    });
    assertEquals(List.of("A game", at + "game.z80", at + "played.rzx"), offered);
    assertNull(requested.poll(1, TimeUnit.SECONDS));
    card.doubleClicked();
    assertEquals(1, opened.size());
    assertNull(frame.carried(result("9999999", null)));
  }

  @Test
  void theFavouritesStopSayingTheyAreOpeningOnceDone() {
    config.addFavorite(new OOZxConfiguration.Favorite(at + "game.z80", "A game", "GAME", null));
    FavoritesFrame favorites = new FavoritesFrame();
    find(favorites, JList.class).findFirst().orElseThrow().setSelectedIndex(0);

    button(favorites, "Open this favourite again").doClick();

    assertEquals(List.of("1 favourite"), find(favorites, JLabel.class).map(JLabel::getText)
        .filter(text -> text.contains("favourite") || text.startsWith("Opening")).toList());
  }

  @Test
  void theStarOfASearchCardForgetsItsOnlyFavouriteWithoutAsking() {
    assertEquals(List.of(), titlesAfterTheStar(List.of("game.tap"), false));
    assertEquals(List.of(), questions);
  }

  @Test
  void theStarOfASearchCardAsksBeforeForgettingSeveralVersions() {
    assertEquals(List.of(), titlesAfterTheStar(List.of("game.tap", "game.z80"), true));
    assertEquals(1, questions.size());
    assertTrue(questions.getFirst().contains("2"), questions.getFirst());
  }

  @Test
  void theStarOfASearchCardLeavesSeveralVersionsWhenToldNo() {
    assertEquals(List.of("game.tap", "game.z80"), titlesAfterTheStar(List.of("game.tap", "game.z80"), false));
  }

  private List<String> titlesAfterTheStar(List<String> kept, boolean yes) {
    kept.forEach(file -> config.addFavorite(new OOZxConfiguration.Favorite(at + file, file, "GAME", "9999999")));
    GameSearchResult result = result("9999999", "game.z80");
    result.files = List.of(at + "game.z80", at + "game.tap");
    GamesFrame frame = new GamesFrame() {
      @Override
      boolean confirms(String question) {
        questions.add(question);
        return yes;
      }
    };

    click(frame.menu(result), "Remove from Favourites");

    return titles();
  }

  @Test
  void aZipOfAGameChosenInTheBrowserOrItsCardAsksNothing() throws IOException {
    served.put("/sides.zip", Files.readAllBytes(zip("sides.zip", "a.tap", "b.tap")));
    bringing = true;

    new GamesFrame().open(result("9999999", "sides.zip"));
    GameCard.card(known("9999999"), at + "sides.zip").open(() -> { });

    assertEquals(2, opened.size());
    opened.forEach(OpeningHandsTheGameTest::nameOf);
    assertEquals(List.of(), questions);
  }

  @Test
  void aGameOfTheCatalogueBroughtFromTheNetIsLearntWithItsIdAndTitle() throws Exception {
    served.put("/game.sna", new byte[]{1, 2, 3});
    bringing = true;
    GameSearchResult.learner = (file, id, title, kind) -> learnt.add(id + " " + title + " " + file.getFileName() + " " + kind);

    new GamesFrame().open(result("9999999", "game.sna"));
    assertEquals("9999999 A game game.sna null", learnt.poll(10, TimeUnit.SECONDS));

    GameDetail pack = known("8888888");
    pack.genreType = "Compilation";
    GameCard.card(pack, at + "game.sna").open(() -> { });
    assertEquals("8888888 A game game.sna Compilation", learnt.poll(10, TimeUnit.SECONDS));
  }

  @Test
  void aRecordingAFileOfThisMachineAndAKeptGameAreNotLearnt() throws Exception {
    served.put("/game.sna", new byte[]{2});
    served.put("/played.rzx", new byte[]{4});
    bringing = true;
    GameSearchResult.learner = (file, id, title, kind) -> learnt.add(file.toString());
    GameSearchResult recording = result("9999999", null);
    recording.recordings = List.of(new RzxOption("a recording", at + "played.rzx"));
    GameSearchResult local = result("9999999", null);
    local.filename = Files.write(dir.resolve("mine.sna"), new byte[]{3}).toString();
    local.available = true;
    config.addFavorite(new OOZxConfiguration.Favorite(at + "game.sna", "kept", "GAME", "9999999"));
    GamesFrame frame = new GamesFrame();

    frame.open(recording);
    frame.open(local);
    frame.open(only(frame.on(GamesFrame.FAVOURITES, "").get()));

    assertEquals(3, opened.size());
    assertNull(learnt.poll(1, TimeUnit.SECONDS));
  }

  @Test
  void aGameThatCouldNotBeBroughtIsNotAskedForAgainToLearnIt() throws InterruptedException {
    GameSearchResult.learner = (file, id, title, kind) -> learnt.add(file.toString());

    new GamesFrame().open(result("9999999", "missing.sna"));

    assertEquals(1, opened.size());
    assertNull(requested.poll(1, TimeUnit.SECONDS));
  }

  @Test
  void learningThatTakesLongOrFailsDoesNotHoldTheOpening() throws Exception {
    served.put("/game.sna", new byte[]{1});
    bringing = true;
    CountDownLatch held = new CountDownLatch(1);
    GameSearchResult.learner = (file, id, title, kind) -> {
      try {
        held.await();
      } catch (InterruptedException stopped) {
        throw new IllegalStateException(stopped);
      }
      learnt.add("failing");
      throw new IllegalStateException("cannot learn");
    };
    GamesFrame frame = new GamesFrame();

    frame.open(result("9999999", "game.sna"));
    frame.open(result("9999999", "game.sna"));

    assertEquals(2, opened.size());
    held.countDown();
    assertEquals("failing", learnt.poll(10, TimeUnit.SECONDS));
  }

  @Test
  void theLibraryOfThisMachineEndsUpKnowingIt() throws Exception {
    byte[] unlike = new byte[49179];
    new Random().nextBytes(unlike);
    String id = String.valueOf(9_000_000 + new Random().nextInt(900_000));
    // a name of its own: what was brought from an address is kept, whatever the port
    served.put("/new-" + id + ".sna", unlike);
    bringing = true;

    new GamesFrame().open(result(id, "new-" + id + ".sna"));

    for (int i = 0; i < 100 && !(Files.exists(LocalGames.learntFile()) && Files.readString(LocalGames.learntFile()).contains(id)); i++) {
      Thread.sleep(100);
    }
    assertTrue(Files.readString(LocalGames.learntFile()).contains(id));
  }

  private static GameDetail known(String id) {
    GameDetail known = new GameDetail();
    known.id = id;
    known.title = "A game";
    return known;
  }

  private void assertFavourite(String part, String machine) {
    OOZxConfiguration.Favorite favourite = only(config.getFavorites());
    assertEquals(part, favourite.getEntry());
    assertEquals(Optional.of(machine), favourite.on(Shelf.create(), parts -> "").machine());
  }

  private void playedPart(Path zip, String part) {
    TheGame game = Shelf.create().of(zip.toString(), parts -> part,
        TheGame.InTheCatalogue.of("9999999", "A game", Optional.of("Spectrum 48K")));
    game.fileHandedTo(file -> file);
    config.played(game, "b.tap".equals(part) ? part : "A game");
  }

  private Path zip(String name, String... entries) throws IOException {
    Path zip = dir.resolve(name);
    try (ZipOutputStream out = new ZipOutputStream(Files.newOutputStream(zip))) {
      for (String entry : entries) {
        out.putNextEntry(new ZipEntry(entry));
        out.write((name + entry).getBytes());
      }
    }
    return zip;
  }

  private static String nameOf(TheGame game) {
    return game.fileHandedTo(file -> file.getFileName().toString());
  }

  private void part(String zip, String part, String id) {
    config.addFavorite(new OOZxConfiguration.Favorite(zip, part, "GAME", id, part));
  }

  private List<String> titles() {
    return config.getFavorites().stream().map(OOZxConfiguration.Favorite::getTitle).toList();
  }

  private GameSearchResult result(String id, String file) {
    GameSearchResult result = new GameSearchResult(id, "A game", null, null, null, file == null ? null : at + file);
    result.available = file != null;
    if (file != null) result.files = List.of(result.filename);
    return result;
  }

  private static void assertGame(TheGame game, String id, String machine, String origin) {
    TheGame.InTheCatalogue known = game.inTheCatalogue().orElseThrow();
    assertEquals(id, known.id());
    assertEquals(Optional.of(machine), game.machine());
    assertEquals(origin, game.origin());
  }

  private static <T> T only(List<T> list) {
    assertEquals(1, list.size(), list.toString());
    return list.getFirst();
  }

  private static void click(JPopupMenu menu, String... path) {
    Component[] items = menu.getComponents();
    JMenuItem chosen = null;
    for (String text : path) {
      chosen = Arrays.stream(items).filter(one -> one instanceof JMenuItem item && item.getText().startsWith(text))
          .map(JMenuItem.class::cast).findFirst().orElseThrow(() -> new AssertionError("no " + text));
      if (chosen instanceof JMenu inner) items = inner.getMenuComponents();
    }
    chosen.doClick();
  }

  private static <T> java.util.stream.Stream<T> find(Container in, Class<T> kind) {
    return Arrays.stream(in.getComponents()).flatMap(each -> java.util.stream.Stream.concat(
        java.util.stream.Stream.of(each).filter(kind::isInstance).map(kind::cast),
        each instanceof Container inside ? find(inside, kind) : java.util.stream.Stream.empty()));
  }

  private static AbstractButton button(Container in, String tipOrText) {
    return find(in, AbstractButton.class)
        .filter(one -> tipOrText.equals(one.getText()) || tipOrText.equals(one.getToolTipText())).findFirst()
        .orElseThrow(() -> new AssertionError("no button " + tipOrText));
  }

  private static void press(HistoryFrame history) {
    find(history, JTable.class).findFirst().orElseThrow().setRowSelectionInterval(0, 0);
    button(history, "Load").doClick();
  }
}
