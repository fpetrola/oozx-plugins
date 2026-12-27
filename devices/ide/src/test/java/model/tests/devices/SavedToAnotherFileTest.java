package model.tests.devices;

import com.fpetrola.oozx.speccy.devices.ide.IdeChannel;
import com.fpetrola.oozx.speccy.devices.ide.IdeChannel.Register;
import com.fpetrola.oozx.speccy.devices.ide.IdeInterface;
import com.fpetrola.oozx.speccy.devices.ide.MassStorage;
import com.fpetrola.oozx.speccy.devices.ide.MmcCard;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** What was written and saved to another file: the machine goes on with that file. */
class SavedToAnotherFileTest {

  @TempDir
  Path folder;

  @Test
  void theHardDiskGoesOnWithTheFileItWasSavedTo() throws Exception {
    byte[] image = new byte[128 + 4 * IdeChannel.SECTOR];
    System.arraycopy("RS-IDE".getBytes(), 0, image, 0, 6);
    image[9] = (byte) 128;
    File was = Files.write(folder.resolve("was.hdf"), image).toFile();
    File now = folder.resolve("now.hdf").toFile();
    IdeChannel channel = new IdeChannel(false);
    IdeInterface board = board(channel);
    channel.insert(IdeChannel.MASTER, was);
    assertEquals(List.of(), List.copyOf(board.unsaved().values()));

    sector(channel, 0x30);
    for (int i = 0; i < IdeChannel.SECTOR; i++) channel.write(Register.DATA, 0x42);
    assertEquals(List.of("was.hdf"), List.copyOf(board.unsaved().values()));
    assertEquals(List.of("was.hdf"), List.copyOf(board.unsaved(0).values()));
    assertEquals(List.of(), List.copyOf(board.unsaved(1).values()));

    channel.drive(IdeChannel.MASTER).commit(now);

    assertEquals(List.of(), List.copyOf(board.unsaved().values()));
    assertEquals(now.getPath(), channel.drive(IdeChannel.MASTER).filename());
    sector(channel, 0x20);
    assertEquals(0x42, channel.read(Register.DATA));
  }

  @Test
  void theCardGoesOnWithTheFileItWasSavedTo() throws Exception {
    File was = folder.resolve("was.mmc").toFile();
    File now = folder.resolve("now.mmc").toFile();
    MmcCard.createImage(was, 4);
    MmcCard card = new MmcCard();
    card.insert(was);
    command(card, 1);
    command(card, 24);
    card.write(0xfe);
    for (int i = 0; i < MmcCard.SECTOR + 2; i++) card.write(0x42);

    card.commit(now);

    assertEquals(now.getPath(), card.filename());
    command(card, 17);
    assertEquals(0x00, card.read(), "still ready, as before it was saved");
    assertEquals(0xfe, card.read());
    assertEquals(0x42, card.read());
  }

  private static void sector(IdeChannel channel, int command) {
    channel.write(Register.HEAD_DRIVE, 0xe0);
    channel.write(Register.SECTOR_COUNT, 1);
    channel.write(Register.SECTOR, 0);
    channel.write(Register.CYLINDER_LOW, 0);
    channel.write(Register.CYLINDER_HIGH, 0);
    channel.write(Register.COMMAND_STATUS, command);
  }

  private static void command(MmcCard card, int which) {
    for (int value : new int[] {0x40 | which, 0, 0, 0, 0, 0xff}) card.write(value);
    if (which != 17) card.read();
  }

  private static IdeInterface board(IdeChannel channel) {
    return new IdeInterface() {
      public int units() {
        return 2;
      }

      public MassStorage drive(int unit) {
        return channel.drive(unit);
      }

      public void insert(int unit, File image) {
      }

      public void eject(int unit) {
      }

      public boolean isPaged() {
        return false;
      }

      public String status() {
        return "";
      }
    };
  }
}
