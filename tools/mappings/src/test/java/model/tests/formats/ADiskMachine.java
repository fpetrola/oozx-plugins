package model.tests.formats;

import com.fpetrola.oozx.Speccy;
import com.fpetrola.oozx.speccy.devices.EmulatorWindow;
import com.fpetrola.oozx.speccy.devices.MachineDesk;
import com.fpetrola.oozx.speccy.devices.beta128.PluggedBeta128Peripheral;
import com.fpetrola.oozx.speccy.devices.disk.Beta128Peripheral;
import com.fpetrola.oozx.speccy.devices.disk.Disk;
import com.fpetrola.oozx.speccy.machine.Spec48;
import com.fpetrola.oozx.speccy.modules.display.Picture;
import com.fpetrola.oozx.speccy.modules.sound.SilentSoundDevice;
import com.fpetrola.oozx.speccy.modules.sound.SoundCard;
import com.fpetrola.oozx.speccy.modules.z80.SpectrumZ80Clock;
import com.fpetrola.oozx.speccy.peripherals.MockEmulatorCore;
import com.fpetrola.oozx.speccy.screen.SpeccyScreen;

import javax.swing.JInternalFrame;
import javax.swing.JPanel;
import javax.swing.event.InternalFrameAdapter;
import javax.swing.event.InternalFrameEvent;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HexFormat;

/**
 * A 48K with a Beta 128 whose ROM is two routines, to write sector 5 of track 0 from 0x9000 and to read it back into
 * the screen, so that a disk is written by a game without anybody's TR-DOS.
 */
final class ADiskMachine extends JInternalFrame implements EmulatorWindow {
  private static final int WRITE = 0x3d00, READ = 0x3d80;

  final Speccy speccy = silent();
  private final SpeccyScreen screen = new SpeccyScreen(speccy.picture.pixels, Picture.STRIDE);

  static Speccy silent() {
    Speccy speccy = Speccy.create(new SpectrumZ80Clock(), binder -> binder.bind(SoundCard.class).to(SilentSoundDevice.class));
    speccy.init();
    speccy.picture.active = false;
    return speccy;
  }

  private final MachineDesk desk;

  ADiskMachine(MachineDesk desk) {
    this.desk = desk;
  }

  @Override
  public MachineDesk desk() {
    return desk;
  }

  public SpeccyScreen picture() {
    return screen;
  }

  public Speccy machine() {
    return speccy;
  }

  Beta128Peripheral beta() {
    return (Beta128Peripheral) speccy.peripheralRegistry.find(PluggedBeta128Peripheral.class);
  }

  /** The interface plugged in, with a blank TR-DOS disk in its first drive. */
  ADiskMachine withADisk(Path folder) throws IOException {
    byte[] rom = new byte[Beta128Peripheral.ROM_SIZE];
    put(rom, WRITE, "3E3CD3FF3E08D31FDB1FE60120FA3E05D35F3EA0D31F210090DBFFCB7F200BCB7728F67ED37F2318F000C9");
    put(rom, READ, "3E3CD3FF3E05D35F3E80D31F210040DBFFCB7F200ACB7728F6DB7F772318F0C9");
    speccy.machine.select(speccy.machine.model(Spec48.class));
    speccy.roms.choose("Beta128Peripheral", Files.write(folder.resolve("routines.rom"), rom).toString());
    beta().plugIn(true);
    speccy.peripheralRegistry.update();
    speccy.machine.reset(true);
    byte[] image = new byte[2 * 80 * 16 * 256];
    image[8 * 256 + 227] = 0x16;
    image[8 * 256 + 231] = 0x10;
    beta().insert(0, Disk.openBuffer("blank.trd", image));
    return this;
  }

  private static void put(byte[] memory, int at, String code) {
    byte[] bytes = HexFormat.of().parseHex(code);
    System.arraycopy(bytes, 0, memory, at, bytes.length);
  }

  private void run(int at, String code) {
    byte[] bytes = HexFormat.of().parseHex(code);
    speccy.loop.later(() -> {
      for (int i = 0; i < bytes.length; i++) speccy.memory.poke(at + i, bytes[i]);
      speccy.cpu.jump(at);
    });
  }

  /** Writes 256 bytes counting from that one to the disk and reads them back into the screen, then stays. */
  void writesAndReads(int from) {
    run(0x8000, "F3" + writing(from));
  }

  /** The same, after half a second: what a recording started meanwhile has to play by itself. */
  void writesAndReadsInAWhile(int from) {
    run(0x8000, "F30100000B78B120FB" + writing(from));
  }

  private static String writing(int from) {
    return "2100903E%02X0600773C2310FBCD003DCD803D18FE".formatted(from);
  }

  /** Reads the sector back into the screen, then stays. */
  void reads() {
    run(0x8000, "F3CD803D18FE");
  }

  /** Run by its own thread, as the desk runs a machine; ended as the desk ends one when its window closes. */
  ADiskMachine running() {
    speccy.control = new MockEmulatorCore(new JPanel()) {
      @Override
      public void setGeneralOption(String option, Object value) {
        if (option.equals("pause")) speccy.loop.setPaused((boolean) value);
      }
    };
    speccy.session.looping();
    Thread thread = new Thread(() -> {
      while (speccy.isAlive()) {
        speccy.loop.doOpcodes();
        speccy.scheduler.runDue();
      }
      speccy.end();
      speccy.session.outOfTheLoop();
    }, "machine");
    thread.setDaemon(true);
    thread.start();
    addInternalFrameListener(new InternalFrameAdapter() {
      @Override
      public void internalFrameClosed(InternalFrameEvent closed) {
        stop();
      }
    });
    return this;
  }

  void stop() {
    speccy.session.finish();
    speccy.session.awaitOutOfTheLoop();
  }

  /** Those bytes at that address, run from there, by the machine's thread. */

  /** A screen that changes all the time, with what the keyboard port answers in it. */
  void paints() {
    run(0x8000, "F311000013ED530040DBFE320240C30480");
  }

  static byte[] screen(Speccy of) {
    byte[] bytes = new byte[6912];
    for (int i = 0; i < bytes.length; i++) bytes[i] = (byte) of.memory.peek(0x4000 + i);
    return bytes;
  }

  static byte[] counting(int from) {
    byte[] bytes = new byte[256];
    for (int i = 0; i < 256; i++) bytes[i] = (byte) (from + i);
    return bytes;
  }

  byte[] readBack() {
    return Arrays.copyOf(screen(speccy), 256);
  }
}
