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
import com.fpetrola.oozx.rzx.RzxSession;
import com.fpetrola.oozx.speccy.devices.spec256.Spec256Peripheral;
import com.fpetrola.oozx.speccy.modules.display.Picture;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Three Weeks in Paradise, a 128K game, recorded and played back with the colours Spec256 has for it: they are
 * named after the snapshot they were made with and not after the recording, so they are chosen. Neither is in the
 * repository; without them this says nothing. With {@code -Dthreeweeks.pictures=<folder>} it leaves what it saw there.
 */
class AGameFor128KPlaysInItsColoursTest {
  private static final File GAME = new File("/home/fernando/detodo/spectrum/Spec256-Games/TreeWeeks128k/ThreeWeeks128k.SNA");
  private static final File RECORDING = new File("/home/fernando/detodo/spectrum/rzx-top/5239/threeweeks.rzx");
  /** Well into the game, past the title and the menu, which it reaches at about frame 2000. */
  private static final int[] SEEN_AT = {2000, 2250, 2500, 3000};

  private static RzxSession opened() {
    RzxSession session = RzxSession.open(RECORDING);
    session.getSpeccy().sound.output.enabled = false;
    session.getSpeccy().sound.setCard(new com.fpetrola.oozx.speccy.modules.sound.SilentSoundDevice());
    return session;
  }

  private static void playTo(RzxSession session, int frame) {
    while (session.getPlayback().getFrameIndex() < frame) assertTrue(session.playFrame(), "the recording goes on");
  }

  /** How many colours of the picture are not the sixteen a Spectrum has. */
  private static int notSinclairs(Speccy speccy) {
    Set<Integer> sinclair = new HashSet<>();
    for (int rgb : Picture.SINCLAIR) sinclair.add(rgb & 0xffffff);
    Set<Integer> others = new HashSet<>();
    for (int rgb : speccy.picture.pixels) if (!sinclair.contains(rgb & 0xffffff)) others.add(rgb & 0xffffff);
    return others.size();
  }

  @Test
  void threeWeeksInParadisePlaysInItsColours() throws Exception {
    assumeTrue(GAME.exists() && RECORDING.exists(), "the game's colours and its recording are not on this machine");
    RzxSession plain = opened();
    RzxSession coloured = opened();
    assertTrue(coloured.besideOf(GAME.getPath()), "the colours are found beside the game's snapshot");
    Speccy speccy = coloured.getSpeccy();
    Spec256Peripheral spec256 = (Spec256Peripheral) speccy.peripheralRegistry.find(Spec256Peripheral.class);
    String pictures = System.getProperty("threeweeks.pictures");

    for (int frame : SEEN_AT) {
      playTo(plain, frame);
      playTo(coloured, frame);
      int others = notSinclairs(speccy), without = spec256.cellsWithNoColours();
      System.out.printf("== frame %d: %d colours that are not Sinclair's, %d cells with no colours%n", frame, others, without);
      if (pictures != null) {
        BufferedImage image = new BufferedImage(Picture.STRIDE, speccy.picture.pixels.length / Picture.STRIDE, BufferedImage.TYPE_INT_RGB);
        image.setRGB(0, 0, image.getWidth(), image.getHeight(), speccy.picture.pixels, 0, image.getWidth());
        ImageIO.write(image, "png", Path.of(pictures, "threeweeks-" + frame + ".png").toFile());
      }
      assertEquals("Spec256", speccy.processors.current());
      assertTrue(others > 50, "the game's own colours on the screen, sixty-odd of them when this was written: " + others);
      assertTrue(without < 80, "and few cells with none, the fifty-five of the panel's letters when this was written: " + without);
      for (int bank = 0; bank < 8; bank++) {
        assertArrayEquals(plain.getSpeccy().banks.ram(bank).bytes, speccy.banks.ram(bank).bytes,
            "the same frames make the same machine, bank " + bank + " at frame " + frame);
      }
    }
  }
}
