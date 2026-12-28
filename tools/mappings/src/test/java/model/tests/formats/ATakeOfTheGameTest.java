package model.tests.formats;

import com.fpetrola.oozx.speccy.windows.MachineWindow;
import com.fpetrola.oozx.speccy.devices.Desk;
import com.fpetrola.oozx.speccy.devices.MachineDesk;
import com.fpetrola.oozx.Speccy;
import com.fpetrola.oozx.games.GameData;
import com.fpetrola.oozx.games.Shelf;
import com.fpetrola.oozx.games.TheGame;
import com.fpetrola.oozx.rzx.RzxSession;
import com.fpetrola.oozx.speccy.devices.EmulatorWindow;
import com.fpetrola.oozx.speccy.tools.rzx.RecordingTool;
import com.fpetrola.z80.ide.rzx.RzxParser;
import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.NativeLong;
import com.sun.jna.Pointer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.swing.AbstractButton;
import javax.swing.JMenuItem;
import javax.swing.SwingUtilities;
import javax.swing.event.InternalFrameAdapter;
import javax.swing.event.InternalFrameEvent;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/** A play recorded from the machine's window: kept with its game, and gone on with from where it was cut. */
class ATakeOfTheGameTest {
  @TempDir
  Path dir;

  private final Map<EmulatorWindow, TheGame> games = new ConcurrentHashMap<>();
  private final List<String> said = new CopyOnWriteArrayList<>();
  private final List<ADiskMachine> machines = new ArrayList<>();
  private volatile boolean cannotBeWritten;
  private volatile Runnable whileWritten = () -> { };
  /** The threads a machine was written down on: the sessions ask the desk what is clipped onto it. */
  private final List<String> writtenBy = new CopyOnWriteArrayList<>();
  private final File asked = new File("unused");
  private File whereToSave = asked;
  private final RecordingTool tool = new RecordingTool((over, chosen) -> chosen.accept(whereToSave));

  private interface ADesk extends Desk, MachineDesk {
  }

  private final ADesk desk = new ADesk() {
      public Optional<TheGame> gameOn(MachineWindow machine) {
        return Optional.ofNullable(games.get(machine));
      }

      public Map<com.fpetrola.oozx.speccy.devices.MachineFrame, String> equipmentOn(EmulatorWindow machine) {
        writtenBy.add(Thread.currentThread().getName());
        whileWritten.run();
        if (cannotBeWritten) throw new IllegalStateException("this machine cannot be written down");
        return Map.of();
      }

      public void say(String text) {
        said.add(text);
      }
  };

  {
    Desk.isRunBy(desk);
  }

  @AfterEach
  void theMachinesAndTheDeskGo() {
    machines.forEach(ADiskMachine::stop);
    Desk.isRunBy(null);
  }

  @Test
  void theTakeKeptReplaysFrameByFrameWhatWasPlayed() throws Exception {
    Path zip = gameZip();
    ADiskMachine machine = machine(zip);
    machine.paints();
    List<String> played = screensOf(machine.speccy);
    await(() -> played.size() > 5);
    AbstractButton button = button(machine);
    click(button);
    assertTrue(button.isSelected(), "pressed while it records");
    int from = played.size();
    await(() -> played.size() > from + 50);
    click(button);
    assertFalse(button.isSelected());

    GameData take = takes(zip, 1).getFirst();
    assertTrue(take.with("szx").isPresent(), "where it ended");
    RzxSession session = RzxSession.open(Files.write(dir.resolve("take.rzx"), take.content()).toFile()).quiet();
    List<String> replayed = screensOf(session.getSpeccy());
    while (session.playFrame()) ;
    assertTrue(replayed.size() > 40, "replayed " + replayed.size() + " frames");
    assertTrue(Collections.indexOfSubList(played, replayed.subList(0, replayed.size() - 1)) >= 0,
        "every frame replayed is one that was played, in order");
    assertTrue(replayed.stream().distinct().count() > 40, "and the game was doing something");
  }

  @Test
  void continuingAfterOpeningTheGameAgainFindsWhatWasWrittenOnTheDisk() throws Exception {
    Path zip = gameZip();
    ADiskMachine machine = machineWithADisk(zip);
    cut(machine, 7);

    ADiskMachine again = machine(zip);
    continueFromTheEnd(again);
    again.reads();

    await(() -> Arrays.equals(ADiskMachine.counting(7), again.readBack()));
    assertTrue(button(again).isSelected(), "a new take is running");
    click(button(again));
    takes(zip, 2);
  }

  @Test
  void continuingTakesTheLastOfTheTakes() throws Exception {
    Path zip = gameZip();
    ADiskMachine machine = machineWithADisk(zip);
    cut(machine, 7);
    cut(machine, 100);
    takes(zip, 2);

    ADiskMachine again = machine(zip);
    continueFromTheEnd(again);
    again.reads();

    await(() -> Arrays.equals(ADiskMachine.counting(100), again.readBack()));
  }

  @Test
  void aPausedMachineIsCutWhereItStoppedAndGoesOnRunning() throws Exception {
    Path zip = gameZip();
    ADiskMachine machine = machineWithADisk(zip);
    click(button(machine));
    write(machine, 7);
    machine.speccy.loop.setPaused(true);
    click(button(machine));
    takes(zip, 1);
    write(machine.speccy, machine);

    continueFromTheEnd(machine);

    assertFalse(machine.speccy.loop.isPaused());
    machine.reads();
    await(() -> Arrays.equals(ADiskMachine.counting(7), machine.readBack()));
  }

  /** Something else on the screen, so that what is read back after is what the take had. */
  private static void write(Speccy speccy, ADiskMachine machine) {
    for (int i = 0; i < 256; i++) speccy.memory.poke(0x4000 + i, (byte) 0);
    assertFalse(Arrays.equals(ADiskMachine.counting(7), machine.readBack()));
  }

  @Test
  void theTakeOfAGameThatWritesOnItsDiskReplaysFrameByFrame() throws Exception {
    Path zip = gameZip();
    ADiskMachine machine = machineWithADisk(zip);
    List<String> played = screensOf(machine.speccy);
    await(() -> played.size() > 5);
    // Paused, so that the recording is there before the game gets to its disk, however fast the frames go by.
    machine.speccy.loop.setPaused(true);
    Thread.sleep(100);
    machine.writesAndReadsInAWhile(7);
    click(button(machine));
    machine.speccy.loop.setPaused(false);
    await(() -> Arrays.equals(ADiskMachine.counting(7), machine.readBack()));
    frames(machine, 10);
    click(button(machine));

    GameData take = takes(zip, 1).getFirst();
    RzxSession session = RzxSession.open(Files.write(dir.resolve("disk.rzx"), take.content()).toFile()).quiet();
    List<String> replayed = screensOf(session.getSpeccy());
    session.playFrame();
    assertEquals(0, session.getSpeccy().memory.peek(0x4001), "the recording starts before the game has read its disk");
    while (session.playFrame()) ;
    assertArrayEquals(ADiskMachine.counting(7), Arrays.copyOf(ADiskMachine.screen(session.getSpeccy()), 256));
    assertTrue(Collections.indexOfSubList(played, replayed.subList(0, replayed.size() - 1)) >= 0,
        "every frame replayed is one that was played, in order");
    anotherProgramReads(take.content());
  }

  /** libspectrum reads the recording, and the SZX it starts from with our block in it. */
  private static void anotherProgramReads(byte[] rzx) {
    assumeTrue(Reference.present(), "libspectrum is not installed here");
    var block = new RzxParser().parseFile(written(rzx)).getSnapshotBlock();
    assertEquals("szx", block.getSnapshotExtension().trim());
    assertTrue(Reference.withSnap(block.getSnapshotData(), "szx", snap -> true).orElse(false), "the SZX inside");
    Recordings lib = Native.load("spectrum", Recordings.class);
    assertEquals(0, lib.libspectrum_rzx_read(lib.libspectrum_rzx_alloc(), rzx, new NativeLong(rzx.length)), "the RZX");
  }

  public interface Recordings extends Library {
    Pointer libspectrum_rzx_alloc();

    int libspectrum_rzx_read(Pointer rzx, byte[] buffer, NativeLong length);
  }

  private static String written(byte[] rzx) {
    try {
      Path file = Files.createTempFile("read", ".rzx");
      file.toFile().deleteOnExit();
      return Files.write(file, rzx).toString();
    } catch (IOException e) {
      throw new java.io.UncheckedIOException(e);
    }
  }

  @Test
  void aMachineSlowToTakeItIsStillWrittenOnItsOwnThread() throws Exception {
    Path zip = gameZip();
    ADiskMachine machine = machineWithADisk(zip);
    click(button(machine));
    write(machine, 7);
    writtenBy.clear();
    machine.speccy.loop.later(() -> sleep(1500));

    click(button(machine));

    assertEquals(List.of("machine"), writtenBy);
    assertTrue(takes(zip, 1).getFirst().with("szx").isPresent());
  }

  @Test
  void aMachineNobodyRunsAndIsNotPausedIsNotRecordedAndSaysSo() throws Exception {
    ADiskMachine machine = new ADiskMachine(desk);
    games.put(machine, Shelf.create().of(gameZip().toString()));
    AbstractButton button = button(machine);

    click(button);

    assertFalse(button.isSelected());
    assertTrue(writtenBy.isEmpty());
    await(() -> !said.isEmpty());
  }

  /** As the desk closes a machine's window: its tools are told while it is whole. */
  @Test
  void closingTheMachineWhileItRecordsKeepsTheTake() throws Exception {
    Path zip = gameZip();
    ADiskMachine machine = machineWithADisk(zip);
    machine.addInternalFrameListener(new InternalFrameAdapter() {
      @Override
      public void internalFrameClosed(InternalFrameEvent closed) {
        tool.closed(machine);
      }
    });
    click(button(machine));
    write(machine, 7);
    SwingUtilities.invokeAndWait(machine::dispose);

    takes(zip, 1);
    ADiskMachine again = machine(zip);
    continueFromTheEnd(again);
    again.reads();
    await(() -> Arrays.equals(ADiskMachine.counting(7), again.readBack()));
  }

  @Test
  void aMachineThatCannotBeWrittenWhenCutStillKeepsTheRecording() throws Exception {
    Path zip = gameZip();
    ADiskMachine machine = machineWithADisk(zip);
    click(button(machine));
    write(machine, 7);
    cannotBeWritten = true;

    click(button(machine));

    assertFalse(takes(zip, 1).getFirst().with("szx").isPresent());
    await(() -> !said.isEmpty());
  }

  /** A desk that tells its tools after ending the machine has nothing left to write down, and writes no broken one. */
  @Test
  void toldAfterTheMachineEndedItKeepsTheRecordingAndNoMachine() throws Exception {
    Path zip = gameZip();
    ADiskMachine machine = machineWithADisk(zip);
    click(button(machine));
    write(machine, 7);
    machine.stop();

    SwingUtilities.invokeAndWait(() -> tool.closed(machine));

    assertFalse(takes(zip, 1).getFirst().with("szx").isPresent());
  }

  @Test
  void aTakeThatDoesNotLoadSaysSoAndLeavesNothingBehind() throws Exception {
    Path zip = gameZip();
    Shelf.create().of(zip.toString()).keep("rzx", "take-2000-01-01", Map.of("rzx", new byte[]{1}, "szx", new byte[]{2}));
    ADiskMachine machine = machine(zip);

    continueFrom(button(machine));

    await(() -> !said.isEmpty());
    assertFalse(button(machine).isSelected());
    try (var files = Files.list(Path.of(System.getProperty("java.io.tmpdir")))) {
      assertEquals(List.of(), files.filter(file -> file.getFileName().toString().matches("take.*\\.szx")).toList());
    }
  }

  @Test
  void aStartThatCannotBeWrittenIsSaidOnceAndReleasesTheButton() throws Exception {
    ADiskMachine machine = machineWithADisk(gameZip());
    cannotBeWritten = true;
    AbstractButton button = button(machine);
    click(button);

    frames(machine, 10);
    await(() -> !button.isSelected());

    assertEquals(1, writtenBy.size(), "asked once");
    assertEquals(1, said.size(), said.toString());
  }

  @Test
  void aMachineClosingDoesNotWaitForAnothersContinue() throws Exception {
    ADiskMachine waiting = machine(gameZip());
    TheGame game = games.get(waiting);
    CountDownLatch looked = new CountDownLatch(1);
    games.put(waiting, (TheGame) Proxy.newProxyInstance(TheGame.class.getClassLoader(), new Class<?>[]{TheGame.class},
        (proxy, method, arguments) -> {
          if (method.getName().equals("dataOf")) looked.await();
          return method.invoke(game, arguments);
        }));
    ADiskMachine closing = machine(gameZip());
    button(closing);
    continueFrom(button(waiting));

    CountDownLatch closed = new CountDownLatch(1);
    SwingUtilities.invokeLater(() -> {
      tool.closed(closing);
      closed.countDown();
    });

    try {
      assertTrue(closed.await(5, TimeUnit.SECONDS), "closing waits for another window");
    } finally {
      looked.countDown();
    }
  }

  @Test
  void aResetCutsTheTakeThereAndKeepsTheMachineAsItWas() throws Exception {
    cutByTheMachine(speccy -> speccy.loop.later(() -> speccy.machine.reset(true)));
  }

  @Test
  void theResetOfTheMenuCutsTheTakeToo() throws Exception {
    cutByTheMachine(Speccy::reset);
  }

  @Test
  void anotherModelCutsTheTake() throws Exception {
    cutByTheMachine(speccy -> speccy.select(speccy.machine.forShortName("128")
        .or(() -> speccy.machine.forName("Spectrum 128K")).orElseThrow()));
  }

  @Test
  void aPausedMachineResetFromTheScreenIsCutAtOnce() throws Exception {
    cutByTheMachine(speccy -> {
      speccy.loop.setPaused(true);
      sleep(100);
      try {
        SwingUtilities.invokeAndWait(() -> speccy.machine.reset(true));
      } catch (Exception failed) {
        throw new IllegalStateException(failed);
      }
      speccy.loop.setPaused(false);
    });
  }

  private void cutByTheMachine(Consumer<Speccy> change) throws Exception {
    Path zip = gameZip();
    ADiskMachine machine = machine(zip);
    machine.paints();
    List<String> played = screensOf(machine.speccy);
    await(() -> played.size() > 5);
    AbstractButton button = button(machine);
    click(button);
    frames(machine, 30);

    long asked = System.currentTimeMillis();
    change.accept(machine.speccy);
    await(() -> !button.isSelected());

    assertTrue(System.currentTimeMillis() - asked < 4_000, "the cut waited for itself");
    await(() -> !said.isEmpty());
    assertEquals(1, said.size(), said.toString());
    GameData take = takes(zip, 1).getFirst();
    RzxSession session = RzxSession.open(Files.write(dir.resolve("cut.rzx"), take.content()).toFile()).quiet();
    List<String> replayed = screensOf(session.getSpeccy());
    while (session.playFrame()) ;
    assertTrue(replayed.size() > 20, "replayed " + replayed.size() + " frames");
    assertTrue(Collections.indexOfSubList(played, replayed.subList(0, replayed.size() - 1)) >= 0,
        "every frame replayed is one that was played, in order");

    ADiskMachine again = machine(zip);
    continueFromTheEnd(again);
    frames(again, 10);
    int pc = again.speccy.cpu.getOoz80().getState().getPc().read();
    assertTrue(pc >= 0x8000 && pc < 0x8020, "gone on from before the change, not at " + Integer.toHexString(pc));
  }

  @Test
  void continuingWhileItRecordsCutsOnceAndSaysNothing() throws Exception {
    Path zip = gameZip();
    ADiskMachine machine = machineWithADisk(zip);
    cut(machine, 7);
    takes(zip, 1);
    AbstractButton button = button(machine);
    click(button);
    frames(machine, 5);

    continueFromTheEnd(machine);
    frames(machine, 10);

    assertTrue(button.isSelected(), "the new take is not cut by the loading");
    takes(zip, 2);
    assertTrue(said.isEmpty(), said.toString());
  }

  @Test
  void closingWhileTheMachineCutsTheTakeStillKeepsIt() throws Exception {
    Path zip = gameZip();
    ADiskMachine machine = machineWithADisk(zip);
    click(button(machine));
    write(machine, 7);
    CountDownLatch writing = new CountDownLatch(1), go = new CountDownLatch(1), closed = new CountDownLatch(1);
    whileWritten = () -> {
      writing.countDown();
      try {
        go.await(10, TimeUnit.SECONDS);
      } catch (InterruptedException e) {
        throw new IllegalStateException(e);
      }
    };
    machine.speccy.loop.later(() -> machine.speccy.machine.reset(true));
    assertTrue(writing.await(5, TimeUnit.SECONDS), "the reset cuts the take");

    SwingUtilities.invokeLater(() -> {
      tool.closed(machine);
      closed.countDown();
    });
    sleep(500);
    go.countDown();

    assertTrue(closed.await(10, TimeUnit.SECONDS), "closing never ends");
    List<GameData> kept = Shelf.create().of(zip.toString()).dataOf("rzx");
    assertEquals(1, kept.size(), "kept by the time closing returns");
    assertTrue(kept.getFirst().with("szx").isPresent());
  }

  private static void sleep(int millis) {
    try {
      Thread.sleep(millis);
    } catch (InterruptedException e) {
      throw new IllegalStateException(e);
    }
  }

  /** As the desk leaving: it ends the program as soon as its tools have been told, with no window closed. */
  @Test
  void toldTheMachineIsGoneTheTakeIsAlreadyKeptWhenItReturns() throws Exception {
    Path zip = gameZip();
    ADiskMachine machine = machineWithADisk(zip);
    click(button(machine));
    write(machine, 7);

    SwingUtilities.invokeAndWait(() -> tool.closed(machine));

    assertEquals(1, Shelf.create().of(zip.toString()).dataOf("rzx").size());
  }

  @Test
  void withNoGameItAsksWhereAndOffersNothingToContinue() throws Exception {
    ADiskMachine machine = new ADiskMachine(desk).running();
    machines.add(machine);
    machine.paints();
    whereToSave = dir.resolve("mine.rzx").toFile();
    AbstractButton button = button(machine);
    assertNull(button.getComponentPopupMenu());

    click(button);
    frames(machine, 10);
    click(button);

    await(() -> whereToSave.isFile() && whereToSave.length() > 0);
    Thread.sleep(200);
    RzxSession session = RzxSession.open(whereToSave).quiet();
    assertTrue(session.playFrame());
  }

  @Test
  void aRecordingThatCameWithTheGameIsNotATake() throws Exception {
    Path zip = zip(Map.of("game.z80", gameFile(), "take.rzx", new byte[]{1}, "take.szx", new byte[]{2}));
    ADiskMachine machine = machine(zip);
    AbstractButton button = button(machine);

    continueFrom(button);

    await(() -> !said.isEmpty());
    assertFalse(button.isSelected(), said.toString());
  }

  private void cut(ADiskMachine machine, int from) throws Exception {
    click(button(machine));
    write(machine, from);
    click(button(machine));
  }

  private void write(ADiskMachine machine, int from) throws Exception {
    machine.writesAndReads(from);
    await(() -> Arrays.equals(ADiskMachine.counting(from), machine.readBack()));
    frames(machine, 3);
  }

  private static void frames(ADiskMachine machine, int count) throws Exception {
    long from = machine.speccy.machine.current.frameCount();
    await(() -> machine.speccy.machine.current.frameCount() >= from + count);
  }

  private final Map<ADiskMachine, AbstractButton> buttons = new ConcurrentHashMap<>();

  private AbstractButton button(ADiskMachine machine) throws Exception {
    if (!buttons.containsKey(machine))
      SwingUtilities.invokeAndWait(() -> buttons.put(machine, tool.button(machine)));
    return buttons.get(machine);
  }

  private static void click(AbstractButton button) throws Exception {
    SwingUtilities.invokeAndWait(button::doClick);
  }

  private void continueFromTheEnd(ADiskMachine machine) throws Exception {
    AbstractButton button = button(machine);
    continueFrom(button);
    await(button::isSelected);
  }

  private static void continueFrom(AbstractButton button) throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      JMenuItem item = (JMenuItem) button.getComponentPopupMenu().getComponent(0);
      assertEquals("Continue from the end", item.getText());
      item.doClick();
    });
  }

  private ADiskMachine machine(Path zip) {
    return opened(zip, new ADiskMachine(desk));
  }

  /** Plugged before it runs: nobody but its own thread touches a running machine. */
  private ADiskMachine machineWithADisk(Path zip) throws IOException {
    return opened(zip, new ADiskMachine(desk).withADisk(dir));
  }

  private ADiskMachine opened(Path zip, ADiskMachine machine) {
    machines.add(machine.running());
    TheGame game = Shelf.create().of(zip.toString());
    game.dataOf("rzx"); // who it is, read now: each opening unpacks the zip again over the same copy
    games.put(machine, game);
    return machine;
  }

  private static List<String> screensOf(Speccy speccy) {
    List<String> seen = new CopyOnWriteArrayList<>();
    long[] frame = {-1};
    // Taken by the thread of a live machine; a session nobody runs takes it in its first frame.
    speccy.loop.later(() -> speccy.cpu.beforeFetch().watch(0x0000, 0xffff, pc -> {
      long now = speccy.machine.current.frameCount();
      if (now == frame[0]) return;
      frame[0] = now;
      seen.add(Arrays.toString(ADiskMachine.screen(speccy)));
    }));
    return seen;
  }

  private static List<GameData> takes(Path zip, int count) throws Exception {
    TheGame game = Shelf.create().of(zip.toString()); // one opening: polling with new ones unpacks under the take's feet
    java.util.function.Supplier<List<GameData>> takes = () -> game.dataOf("rzx").stream()
        .filter(data -> data.name().startsWith("take-")).toList();
    await(() -> takes.get().size() == count);
    return takes.get();
  }

  /** Contents of its own, so that no other test's takes are its takes. */
  private static byte[] gameFile() {
    return UUID.randomUUID().toString().getBytes();
  }

  private Path gameZip() throws IOException {
    return zip(Map.of("game.z80", gameFile()));
  }

  private Path zip(Map<String, byte[]> entries) throws IOException {
    assertTrue(System.getProperty("user.home").contains("target"), "what is kept stays in the build");
    Path zip = Files.createTempFile(dir, "game", ".zip");
    try (ZipOutputStream out = new ZipOutputStream(Files.newOutputStream(zip))) {
      for (Map.Entry<String, byte[]> entry : entries.entrySet()) {
        out.putNextEntry(new ZipEntry(entry.getKey()));
        out.write(entry.getValue());
      }
    }
    return zip;
  }

  private static void await(BooleanSupplier condition) throws Exception {
    long until = System.currentTimeMillis() + 20_000;
    while (!condition.getAsBoolean()) {
      assertTrue(System.currentTimeMillis() < until, "it did not happen");
      Thread.sleep(20);
    }
  }
}
