package model.tests.devices;

import com.fpetrola.oozx.Speccy;
import com.fpetrola.oozx.speccy.devices.spec256.ColoursOfAGame;
import com.fpetrola.oozx.speccy.devices.spec256.Planes;
import com.fpetrola.oozx.speccy.devices.spec256.Spec256Peripheral;
import com.fpetrola.oozx.speccy.machine.Spec48;
import com.fpetrola.oozx.speccy.modules.snapshot.Snapshots;
import dev.plugdesk.app.TellsThePerson;
import model.harness.MachineTest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

/** Colours that are somewhere else: listed without bringing them, brought when picked, never put on by themselves. */
@ExtendWith(AHomeOfItsOwn.class)
class TheColoursThatAreElsewhereTest extends MachineTest {
  @TempDir
  Path where;

  private Speccy speccy;
  private final List<String> told = new ArrayList<>();
  private final TellsThePerson.Listening listening = told::add;

  @BeforeEach
  void listen() {
    TellsThePerson.listens(listening);
    speccy = silentMachine();
    select(speccy, speccy.machine.model(Spec48.class));
  }

  @AfterEach
  void quiet() {
    TellsThePerson.stops(listening);
    AColoursSourceAsATestSays.forget();
    OtherCopiesAsATestSays.forget();
  }

  private String snapshot(String name) throws IOException {
    byte[] sna = new byte[27 + 0xc000];
    sna[24] = 0x40;
    Arrays.fill(sna, 27 + 0x8000 - 0x4000, sna.length, (byte) 0x5a);
    return Files.write(where.resolve(name + ".sna"), sna).toString();
  }

  private static byte[] colours(int colour) {
    byte[] gfx = new byte[Planes.LENGTH];
    Arrays.fill(gfx, (byte) colour);
    return gfx;
  }

  /** Colours that also say some bytes of the snapshot, as the ones of another copy of it would. */
  private static byte[] fitting(int colour) {
    byte[] gfx = colours(colour);
    for (int at = 0x5000; at < 0x5100; at++) {
      for (int pixel = 0; pixel < 8; pixel++) gfx[at * 8 + pixel] = (byte) ((0x5a >> pixel & 1) != 0 ? 0xff : 0);
    }
    return gfx;
  }

  private void load(String url) {
    Snapshots.of(speccy).load(url);
    speccy.loop.applyWhatWasDeferred();
  }

  private Spec256Peripheral session() {
    return (Spec256Peripheral) speccy.peripheralRegistry.find(Spec256Peripheral.class);
  }

  private int firstByte() {
    return session().files().get("gfx")[Planes.BANK_LENGTH] & 0xff;
  }

  private void pick(ColoursOfAGame.Elsewhere far) {
    start(far).run();
  }

  /** Picked on a machine that is running: the wait starts at once, and what is returned brings them and lays them. */
  private Runnable start(ColoursOfAGame.Elsewhere far) {
    List<Runnable> bringing = new ArrayList<>();
    session().bring(far, session().loadedGame(), Runnable::run, bringing::add);
    return bringing.get(0);
  }

  private static void run(Deque<Runnable> queue) {
    while (!queue.isEmpty()) queue.remove().run();
  }

  private ColoursOfAGame.Elsewhere elsewhere(String name) {
    return session().coloursElsewhere().stream().filter(far -> far.data().name().equals(name)).findFirst().orElseThrow();
  }

  private void pick(String said) {
    session().colouredWith(session().coloursAvailable().stream().filter(set -> set.toString().equals(said)).findFirst()
        .orElseThrow(() -> new AssertionError(session().coloursAvailable() + " has no " + said)));
  }

  private List<String> listed() {
    List<String> listed = new ArrayList<>(session().coloursAvailable().stream().map(String::valueOf).toList());
    session().coloursElsewhere().forEach(far -> listed.add(far.toString()));
    return listed;
  }

  @Test
  void openingAGameBringsNothingAndPutsNoneOn() throws IOException {
    AColoursSourceAsATestSays.Far far = AColoursSourceAsATestSays.say("Atic Atac, by somebody", colours(0x33));

    load(snapshot("game"));

    assertNotEquals("Spec256", speccy.processors.current());
    assertEquals(List.of("remote: Atic Atac, by somebody (brought when picked)"), listed());
    assertEquals(List.of(), far.brought);
  }

  @Test
  void theOnePickedIsBroughtPutOnAndRememberedEvenWithNobodyToAsk() throws IOException {
    AColoursSourceAsATestSays.Far far = AColoursSourceAsATestSays.say("Atic Atac", fitting(0x33));
    String game = snapshot("game");
    load(game);

    pick(session().coloursElsewhere().get(0));

    assertEquals("Spec256", speccy.processors.current());
    assertEquals(0x33, firstByte());
    assertEquals(List.of("remote: Atic Atac"), listed());
    far.offline = true;
    load(game);
    assertEquals(0x33, firstByte());
    AColoursSourceAsATestSays.forget();
    load(game);
    assertEquals(0x33, firstByte());
  }

  @Test
  void onceBroughtItStillIsNeverPutOnByItself() throws IOException {
    AColoursSourceAsATestSays.say("Atic Atac", colours(0x33)).here = true;
    String game = snapshot("game");

    load(game);
    assertNotEquals("Spec256", speccy.processors.current());
    assertEquals(List.of("remote: Atic Atac"), listed());

    pick("remote: Atic Atac");
    session().colouredBy((File) null);
    load(game);
    assertNotEquals("Spec256", speccy.processors.current());

    String other = snapshot("other");
    OtherCopiesAsATestSays.say(game, other);
    load(game);
    assertNotEquals("Spec256", speccy.processors.current());
  }

  @Test
  void theOnesHereAndTheOneElsewhereArePickedInTurnAndTheLastOneStays() throws IOException {
    AColoursSourceAsATestSays.Far far = AColoursSourceAsATestSays.say("Atic Atac", fitting(0x33));
    String game = snapshot("game");
    Path copy = Files.createDirectories(where.resolve("elsewhere"));
    Files.write(copy.resolve("copy.gfx"), fitting(0x22));
    OtherCopiesAsATestSays.say(game, Files.copy(Path.of(game), copy.resolve("copy.sna")).toString());
    load(game);
    String theCopys = "another copy: elsewhere/copy.sna";
    assertTrue(listed().containsAll(List.of(theCopys, "remote: Atic Atac (brought when picked)")), listed().toString());

    pick(session().coloursElsewhere().get(0));
    assertEquals(0x33, firstByte());
    pick(theCopys);
    assertEquals(0x22, firstByte());
    pick("remote: Atic Atac");
    assertEquals(0x33, firstByte());

    far.offline = true;
    load(game);
    assertEquals(0x33, firstByte());
    assertEquals(1, far.brought.size());
  }

  @Test
  void theSameColoursBesideTheGameAndElsewhereAreListedOnce() throws IOException {
    AColoursSourceAsATestSays.say("Atic Atac", colours(0x33)).here = true;
    Files.write(where.resolve("game.gfx"), colours(0x33));

    load(snapshot("game"));

    assertEquals(List.of("beside: game.gfx"), listed());
    assertEquals(0x33, firstByte());
  }

  @Test
  void onesThatCannotBeBroughtAreToldAndNothingChanges() throws IOException {
    AColoursSourceAsATestSays.say("Atic Atac", colours(0x33)).offline = true;
    Files.write(where.resolve("game.gfx"), colours(0x11));
    String game = snapshot("game");
    load(game);

    pick(session().coloursElsewhere().get(0));

    assertEquals(0x11, firstByte());
    assertNull(session().colouredBy());
    assertEquals(1, told.size(), told.toString());
    assertTrue(told.get(0).contains("nobody answers"), told.get(0));
  }

  @Test
  void onesThatDoNotFitTheGameAreToldAndPutOnAllTheSame() throws IOException {
    AColoursSourceAsATestSays.say("Another edition", colours(0x33));
    load(snapshot("game"));

    pick(session().coloursElsewhere().get(0));

    assertEquals(0x33, firstByte());
    assertTrue(told.stream().anyMatch(said -> said.contains("Another edition")), told.toString());
  }

  @Test
  void theOnePickedLastIsTheOnePutOnWhicheverArrivesLast() throws IOException {
    AColoursSourceAsATestSays.say("Slow", colours(0x33));
    AColoursSourceAsATestSays.say("Quick", fitting(0x22));
    String game = snapshot("game");
    load(game);

    Runnable slow = start(elsewhere("Slow")), quick = start(elsewhere("Quick"));
    quick.run();
    slow.run();

    assertEquals(0x22, firstByte());
    load(game);
    assertEquals(0x22, firstByte());
  }

  @Test
  void whateverElseIsPickedWhileTheyComeStays() throws IOException {
    Files.write(where.resolve("game.gfx"), colours(0x11));
    File other = Files.write(where.resolve("other.gfx"), colours(0x22)).toFile();
    List<Consumer<Spec256Peripheral>> picks = List.of(
        session -> session.setColourless(true),
        session -> session.setColourless(false),
        session -> session.colouredBy((File) null),
        session -> session.colouredBy(other),
        session -> session.colouredWith(session.coloursAvailable().get(0)));
    String game = snapshot("game");
    for (Consumer<Spec256Peripheral> pick : picks) {
      AColoursSourceAsATestSays.forget();
      AColoursSourceAsATestSays.say("Atic Atac", colours(0x33));
      load(game);
      session().setColourless(false);
      session().colouredBy((File) null);
      Runnable coming = start(elsewhere("Atic Atac"));

      pick.accept(session());
      String said = session().coloursSaid();
      coming.run();

      assertEquals(said, session().coloursSaid(), "pick " + picks.indexOf(pick));
    }
  }

  @Test
  void whatIsBeingBroughtIsSaidUntilItComesOrFails() throws IOException {
    AColoursSourceAsATestSays.say("Atic Atac", colours(0x33));
    AColoursSourceAsATestSays.say("Nowhere", colours(0x22)).offline = true;
    load(snapshot("game"));
    String before = session().coloursSaid();

    Runnable failing = start(elsewhere("Nowhere"));
    assertEquals("bringing Nowhere...", session().coloursSaid());
    failing.run();
    assertEquals(before, session().coloursSaid());

    Runnable coming = start(elsewhere("Atic Atac"));
    assertEquals("bringing Atic Atac...", session().coloursSaid());
    coming.run();
    assertEquals("colours from Atic Atac", session().coloursSaid());
  }

  @Test
  void ofAnotherGameByTheTimeTheyComeTheyAreNotPutOn() throws IOException {
    AColoursSourceAsATestSays.say("Atic Atac", colours(0x33));
    load(snapshot("game"));
    Runnable coming = start(elsewhere("Atic Atac"));
    Files.write(where.resolve("next.gfx"), colours(0x11));
    byte[] next = Files.readAllBytes(Path.of(snapshot("next")));
    next[next.length - 1] = 1;
    load(Files.write(where.resolve("next.sna"), next).toString());

    coming.run();

    assertEquals(0x11, firstByte());
    assertNull(session().colouredBy());
  }

  @Test
  void onesWhoseListOfCompanionsIsWrongAreToldAndTheOthersStay() throws IOException {
    AColoursSourceAsATestSays.Far wrong = AColoursSourceAsATestSays.say("Atic Atac", colours(0x33));
    wrong.companions = Set.of("gfx", "cfg");
    Files.write(where.resolve("game.gfx"), colours(0x11));
    load(snapshot("game"));

    pick(elsewhere("Atic Atac"));

    assertEquals(0x11, firstByte());
    assertEquals(1, told.size(), told.toString());
    assertTrue(told.get(0).contains("Atic Atac"), told.get(0));
    assertEquals(List.of("beside: game.gfx"), listed());
  }

  @Test
  void pickedWhilePausedAfterAnotherChoiceTheyStillComeOn() throws IOException {
    Files.write(where.resolve("game.gfx"), colours(0x11));
    File other = Files.write(where.resolve("other.gfx"), colours(0x22)).toFile();
    List<Consumer<Spec256Peripheral>> picks = List.of(
        session -> session.setColourless(true),
        session -> session.colouredBy((File) null),
        session -> session.colouredBy(other),
        session -> session.colouredWith(session.coloursAvailable().get(0)));
    String game = snapshot("game");
    for (Consumer<Spec256Peripheral> pick : picks) {
      AColoursSourceAsATestSays.forget();
      AColoursSourceAsATestSays.say("Atic Atac", colours(0x33));
      load(game);
      session().setColourless(false);
      session().colouredBy((File) null);
      Deque<Runnable> paused = new ArrayDeque<>();

      paused.add(() -> pick.accept(session()));
      session().bring(elsewhere("Atic Atac"), session().loadedGame(), paused::add, Runnable::run);
      run(paused);

      assertEquals("colours from Atic Atac", session().coloursSaid(), "pick " + picks.indexOf(pick));
    }
  }

  @Test
  void theSameOnePickedAgainWhileItComesIsBroughtOnce() throws IOException {
    AColoursSourceAsATestSays.say("Atic Atac", colours(0x33));
    load(snapshot("game"));
    Deque<Runnable> paused = new ArrayDeque<>();
    List<Runnable> bringing = new ArrayList<>();
    ColoursOfAGame.Elsewhere far = elsewhere("Atic Atac");

    session().bring(far, session().loadedGame(), paused::add, bringing::add);
    session().bring(far, session().loadedGame(), paused::add, bringing::add);
    run(paused);
    assertEquals(1, bringing.size());

    bringing.get(0).run();
    run(paused);
    assertEquals(0x33, firstByte());
  }

  @Test
  void whateverBreaksWhileTheyComeIsToldAndTheWaitEnds() throws IOException {
    AColoursSourceAsATestSays.say("Atic Atac", colours(0x33)).broken = true;
    load(snapshot("game"));
    String before = session().coloursSaid();

    pick(elsewhere("Atic Atac"));

    assertEquals(before, session().coloursSaid());
    assertEquals(1, told.size(), told.toString());
    assertTrue(told.get(0).contains("broken"), told.get(0));
  }

  @Test
  void aResetWhileTheyAreBeingLookedForIsNotMindedByTheLooking() throws IOException {
    AColoursSourceAsATestSays.say("Atic Atac", colours(0x33));
    load(snapshot("game"));
    AColoursSourceAsATestSays.whenAsked(() -> session().machineWasReset(true));

    assertDoesNotThrow(() -> session().coloursElsewhere());
  }
}
