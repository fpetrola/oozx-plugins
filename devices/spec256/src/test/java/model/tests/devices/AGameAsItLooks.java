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

import com.fpetrola.oozx.Speccy;
import com.fpetrola.oozx.speccy.devices.spec256.Planes;
import com.fpetrola.oozx.speccy.devices.spec256.Spec256Peripheral;
import com.fpetrola.oozx.speccy.machine.Spec48;
import com.fpetrola.oozx.speccy.modules.display.Picture;
import com.fpetrola.oozx.speccy.modules.keyboard.SpectrumKey;
import com.fpetrola.oozx.speccy.modules.snapshot.Snapshots;
import model.harness.MachineTest;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.zip.CRC32;

/**
 * A game of the Spec256 collection played headless on a 48K, following a little script, and how it looks at the end:
 * how many pixels the machine lights, how many of those have no colour, and a CRC of the coloured picture.
 * <p>
 * The script is the one of the probe in {@code investigacion/tools/spec256-juegos/Juegos.java}, comma separated:
 * {@code N} runs N frames, {@code +KEY}/{@code -KEY} press and release, {@code plain} moves the machine to its ordinary
 * processor, {@code recolour=FILE} lays those colours where the game is now.
 */
final class AGameAsItLooks {
  static final File GAMES = new File(System.getenv("HOME"), "detodo/spectrum/Spec256-Games");

  /** What a picture is: pixels the machine lights, of them the ones with no colour, and the coloured picture's CRC. */
  record Fingerprint(int set, int lost, long crc) {
    static Fingerprint parse(String said) {
      String[] p = said.trim().split(" ");
      return new Fingerprint(Integer.parseInt(p[0].substring(4)), Integer.parseInt(p[1].substring(5)), Long.parseLong(p[2].substring(4), 16));
    }

    @Override
    public String toString() {
      return String.format("set=%d lost=%d crc=%08x", set, lost, crc);
    }
  }

  private final Speccy speccy;
  private final Spec256Peripheral game;
  private final String ordinary;

  private AGameAsItLooks(String snapshot) {
    speccy = MachineTest.silentMachine();
    MachineTest.select(speccy, speccy.machine.model(Spec48.class));
    speccy.picture.active = true;
    ordinary = speccy.processors.current();
    Snapshots.of(speccy).load(new File(GAMES, snapshot).getPath());
    speccy.loop.applyWhatWasDeferred();
    game = (Spec256Peripheral) speccy.peripheralRegistry.find(Spec256Peripheral.class);
  }

  static AGameAsItLooks played(String snapshot, String script) {
    AGameAsItLooks it = new AGameAsItLooks(snapshot);
    for (String step : script.split(",")) it.take(step.trim());
    return it;
  }

  private void take(String step) {
    if (step.isEmpty()) return;
    if (step.startsWith("+")) speccy.keys.press(SpectrumKey.valueOf(step.substring(1)));
    else if (step.startsWith("-")) speccy.keys.release(SpectrumKey.valueOf(step.substring(1)));
    else if (step.equals("plain")) {
      speccy.processors.use(ordinary);
      speccy.loop.applyWhatWasDeferred();
    } else if (step.startsWith("recolour=")) {
      game.colouredBy(new File(GAMES, step.substring(9)));
      speccy.loop.applyWhatWasDeferred();
    } else MachineTest.runFrames(speccy, Integer.parseInt(step));
  }

  String processor() {
    return speccy.processors.current();
  }

  /** Paints the whole screen once more and measures it; with a name, leaves the picture in target/games to look at. */
  Fingerprint looks(String name) throws IOException {
    speccy.display.refreshAll();
    MachineTest.runFrames(speccy, 1);
    int width = speccy.picture.width();
    CRC32 crc = new CRC32();
    BufferedImage image = new BufferedImage(width, Picture.HEIGHT, BufferedImage.TYPE_INT_RGB);
    for (int y = 0; y < Picture.HEIGHT; y++)
      for (int x = 0; x < width; x++) {
        int rgb = speccy.picture.pixels[y * Picture.STRIDE + x];
        image.setRGB(x, y, rgb);
        crc.update(rgb >> 16);
        crc.update(rgb >> 8);
        crc.update(rgb);
      }
    if (name != null) {
      File png = new File("target/games/" + name + ".png");
      png.getParentFile().mkdirs();
      ImageIO.write(image, "png", png);
    }
    Planes planes = planes();
    byte[] shown = speccy.banks.shown().bytes;
    int bank = speccy.banks.shown().pageNum;
    int set = 0, lost = 0;
    for (int at = 0; at < 6144; at++)
      for (int pixel = 0; pixel < 8; pixel++)
        if ((shown[at] & (0x80 >> pixel)) != 0) {
          set++;
          if (planes.colourIn(bank, at, pixel) == 0) lost++;
        }
    return new Fingerprint(set, lost, crc.getValue());
  }

  private Planes planes() {
    try {
      Field field = Spec256Peripheral.class.getDeclaredField("planes");
      field.setAccessible(true);
      return (Planes) field.get(game);
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException(e);
    }
  }
}
