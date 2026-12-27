package model.tests.devices;

import com.fpetrola.oozx.speccy.devices.MachineDesk;
import com.fpetrola.oozx.Speccy;
import com.fpetrola.oozx.games.Shelf;
import com.fpetrola.oozx.games.TheGame;
import com.fpetrola.oozx.rzx.RzxSession;
import com.fpetrola.oozx.speccy.devices.spec256.Planes;
import com.fpetrola.oozx.speccy.devices.spec256.Spec256Peripheral;
import com.fpetrola.oozx.speccy.tools.rzx.RzxEquipment;
import com.fpetrola.oozx.speccy.tools.rzx.RzxFrame;
import com.fpetrola.z80.ide.rzx.InputRecordingBlock;
import com.fpetrola.z80.ide.rzx.RzxWriter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import javax.swing.SwingUtilities;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.IntStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.jupiter.api.Assertions.*;

/** A recording with colours of its own, loose or zipped, with whoever takes its snapshot out plugged in. */
@ExtendWith(AHomeOfItsOwn.class)
class TheColoursOfARecordingTest {
  @TempDir
  Path where;

  @Test
  void looseItsColoursAreTheOnesByItsNameAndThePlanesCatchUpWhenTurnedOnAgain() throws IOException {
    colours("rec.gfx");

    itPlaysInTheColoursOf(recording(), "rec.gfx");
  }

  @Test
  void zippedToo() throws IOException {
    colours("rec.gfx");

    itPlaysInTheColoursOf(zipped("rec.zip"), "rec.gfx");
  }

  @Test
  void thePlayerHandsTheDevicesTheWholeGameSoTheColoursByTheZipsNameAreFound() throws Exception {
    colours("pack.gfx");
    Path chosen = zipped("pack.zip");
    TheGame game = Shelf.create().of(chosen.toString());
    AtomicReference<Speccy> shown = new AtomicReference<>();
    MachineDesk desk = (MachineDesk) Proxy.newProxyInstance(MachineDesk.class.getClassLoader(), new Class<?>[]{MachineDesk.class}, (proxy, method, said) -> {
      if (method.getName().equals("show")) shown.set((Speccy) said[0]);
      return method.isDefault() ? InvocationHandler.invokeDefault(proxy, method, said) : null;
    });
    RzxFrame player = new RzxFrame();
    player.openedBy(desk);
    try {
      SwingUtilities.invokeAndWait(() -> player.open(game, taken(game), null, null));

      assertEquals("colours beside: pack.gfx", spec256(shown.get()).coloursSaid());
    } finally {
      SwingUtilities.invokeAndWait(player::dispose);
    }
  }

  @Test
  void colouringItWithAZipThatCannotBeReadLeavesTheSessionAsItWas() throws IOException {
    colours("rec.gfx");
    RzxSession session = RzxSession.open(recording().toFile()).quiet();

    assertThrows(RuntimeException.class, () -> session.besideOf(Files.writeString(where.resolve("damaged.zip"), "not a zip").toString()));

    session.rewind();
    assertTrue(session.playFrame());
    assertEquals("colours beside: rec.gfx", spec256(session.getSpeccy()).coloursSaid());
    session.release();
  }

  private void itPlaysInTheColoursOf(Path chosen, String name) {
    TheGame game = Shelf.create().of(chosen.toString());
    File taken = taken(game);
    RzxSession session = RzxSession.open(game, taken).quiet();
    Spec256Peripheral spec256 = spec256(session.getSpeccy());

    assertEquals("colours beside: " + name, spec256.coloursSaid());
    assertEquals(name, new String(spec256.files().get("name")));
    assertEquals(taken, spec256.coloursCameFrom());
    assertEquals(taken.getParentFile(), spec256.loadedFrom());

    assertTrue(session.playFrame());
    assertEquals(0x11, spec256.files().get("gfx")[0], "made at the recording's start, they are taken as they are");
    spec256.setColourless(true);
    assertTrue(session.playFrame());
    spec256.setColourless(false);
    assertEquals(0, spec256.files().get("gfx")[0], "half way through, the screen agrees with the machine as it is now");
    session.release();
  }

  private static File taken(TheGame game) {
    return game.offeredTo(step -> Optional.of(step.toFile()).filter(file -> new RzxEquipment().opens(file))).orElseThrow();
  }

  private static Spec256Peripheral spec256(Speccy speccy) {
    return (Spec256Peripheral) speccy.peripheralRegistry.find(Spec256Peripheral.class);
  }

  private void colours(String name) throws IOException {
    byte[] gfx = new byte[Planes.LENGTH];
    Arrays.fill(gfx, (byte) 0x11);
    Files.write(where.resolve(name), gfx);
  }

  /** A 48K waiting at 0x9000 with its interrupts off and a blank screen, played for a few frames. */
  private Path recording() throws IOException {
    byte[] sna = new byte[27 + 0xc000];
    sna[24] = (byte) 0x80;
    sna[27 + 0x4000 + 1] = (byte) 0x90;
    sna[27 + 0x5000] = 0x18;
    sna[27 + 0x5001] = (byte) 0xfe;
    List<InputRecordingBlock.Frame> frames = IntStream.range(0, 10).mapToObj(at -> {
      InputRecordingBlock.Frame frame = new InputRecordingBlock.Frame();
      frame.fetchCounter = 1000;
      frame.returnValues = new byte[0];
      return frame;
    }).toList();
    Path recording = where.resolve("rec.rzx");
    RzxWriter.write(sna, "sna", frames, recording);
    return recording;
  }

  private Path zipped(String name) throws IOException {
    Path recording = recording(), zip = where.resolve(name);
    try (ZipOutputStream out = new ZipOutputStream(Files.newOutputStream(zip))) {
      out.putNextEntry(new ZipEntry("rec.rzx"));
      Files.copy(recording, out);
    }
    Files.delete(recording);
    return zip;
  }
}
