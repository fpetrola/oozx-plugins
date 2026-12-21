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

package model.tests.formats;

import com.fpetrola.oozx.Speccy;
import com.fpetrola.oozx.snapshots.EzxFormat;
import com.fpetrola.oozx.speccy.modules.snapshot.Snapshots;
import com.fpetrola.oozx.speccy.modules.sound.SilentSoundDevice;
import com.fpetrola.oozx.speccy.modules.sound.SoundCard;
import com.fpetrola.oozx.speccy.modules.z80.SpectrumZ80Clock;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Exolon as the Spec256 games keep it, an EZX packed in two NRV2E blocks. What it should hold was
 * taken from unpacking it by hand: the processor where it stopped, and the RAM a 48K has.
 */
class AnEzxFromEmuZWinIsReadTest {

  static final Path EXOLON = Path.of("src/test/resources/ezx/exolon.ezx");

  @Test
  void itsProcessorAndItsRamAreThoseItWasSavedWith() throws Exception {
    byte[] bytes = Files.readAllBytes(EXOLON);
    byte[] ram = new EzxFormat().ram(bytes).orElseThrow();
    assertEquals("9f38429e5de45306d3d26a03326cd5f6373cca71a435500c01216068938f088e",
        HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(ram)), "banks 0, 2 and 5");
  }

  @Test
  void itCarriesTheColoursASpec256GameKeepsInFilesBesideIt() throws Exception {
    java.util.Map<String, byte[]> carried = new EzxFormat().carried(Files.readAllBytes(EXOLON));
    assertEquals(3 * 8 * 16384, carried.get("gfx").length, "a colour for each bit from 0x4000 to the top");
    assertTrue(new String(carried.get("cfg"), java.nio.charset.StandardCharsets.ISO_8859_1).contains("UpColorsMixed="),
        "and the rules it is painted by");
  }

  @Test
  void itBecomesTheFortyEightItWasLockedToWhereItStopped() {
    Speccy speccy = Speccy.create(new SpectrumZ80Clock(), binder -> binder.bind(SoundCard.class).to(SilentSoundDevice.class));
    speccy.init();
    speccy.picture.active = false;
    try {
      Snapshots.of(speccy).load(EXOLON.toString());
      String machine = MachineDescription.of(speccy);
      assertTrue(machine.contains("machine = SPECTRUM48K"), machine);
      assertTrue(machine.contains("pc = 0xb7b4") && machine.contains("sp = 0xffde"), machine);
    } finally {
      speccy.end();
    }
  }

  static final Path SPEC256_GAMES = new java.io.File(System.getenv("HOME") /* the build moves user.home */, "detodo/spectrum/Spec256-Games").toPath();

  /**
   * Head Over Heels, a 128K, keeps colours for banks 0, 1 and 7: every bank but 5 and 2 comes out as a file of its own,
   * the one at the top too, as the peripheral writes them.
   */
  @Test
  void theColoursOfTheBanksOfA128kComeAsTheirOwn() throws Exception {
    Path ezx = SPEC256_GAMES.resolve("Head Over Heels/Head Over Heels.ezx");
    org.junit.jupiter.api.Assumptions.assumeTrue(Files.exists(ezx), "needs the Spec256 games");
    java.util.Map<String, byte[]> carried = new EzxFormat().carried(Files.readAllBytes(ezx));
    assertEquals(java.util.List.of("gf0", "gf1", "gf7"), carried.keySet().stream().filter(k -> k.matches("gf\\d")).sorted().toList());
    assertTrue(java.util.Arrays.equals(java.util.Arrays.copyOfRange(carried.get("gfx"), 2 * 8 * 16384, 3 * 8 * 16384), carried.get("gf0")),
        "bank 0 is the one at the top, the third part of the gfx");
    org.junit.jupiter.api.Assertions.assertFalse(java.util.Arrays.equals(carried.get("gf1"), carried.get("gf7")));
  }

  /** A 48K carries no bank of its own, whatever GFXM it keeps. */
  @Test
  void aFortyEightCarriesNoBankOfItsOwn() throws Exception {
    java.util.Map<String, byte[]> carried = new EzxFormat().carried(Files.readAllBytes(EXOLON));
    assertTrue(carried.keySet().stream().noneMatch(k -> k.matches("gf\\d")), carried.keySet().toString());
  }

  /** Bruce Lee keeps its background in a GFXB a little longer than the picture: it still comes out as b00. */
  @Test
  void aBackgroundWithMoreThanThePictureStillComesOut() throws Exception {
    Path ezx = SPEC256_GAMES.resolve("Bruce Lee/brucelee256.ezx");
    org.junit.jupiter.api.Assumptions.assumeTrue(Files.exists(ezx), "needs the Spec256 games");
    java.util.Map<String, byte[]> carried = new EzxFormat().carried(Files.readAllBytes(ezx));
    assertTrue(carried.containsKey("b00"), "the background was dropped: " + carried.keySet());
    assertEquals(320 * 200, carried.get("b00").length);
    assertTrue(java.util.Arrays.equals(Files.readAllBytes(SPEC256_GAMES.resolve("Bruce Lee/brucelee256.B00")), carried.get("b00")),
        "the same picture the game keeps beside it");
  }

  /**
   * Gun Runner was saved locked to 48K with bank 7 at the top, not bank 0: what a 48K has from 0xc000 is bank 7, where it
   * stopped (at 0xddbe), and bank 0 is empty. Read as bank 0 the game runs into nothing and the ROM starts again.
   */
  @Test
  void aFortyEightLockedWithAnotherBankAtTheTopHasThatBank() throws Exception {
    Path ezx = SPEC256_GAMES.resolve("Gun Runner/gunRUNNER.ezx");
    org.junit.jupiter.api.Assumptions.assumeTrue(Files.exists(ezx), "needs the Spec256 games");
    byte[] ram = new EzxFormat().ram(Files.readAllBytes(ezx)).orElseThrow();
    assertEquals(3 * 16384, ram.length);
    for (int third = 0; third < 3; third++) {
      int from = third * 16384;
      assertTrue(java.util.stream.IntStream.range(from, from + 16384).anyMatch(k -> ram[k] != 0), "an empty bank among the three");
    }
  }

  /** And its colours from 0xc000 are those of bank 7, the one it has there. */
  @Test
  void theColoursAtTheTopOfAFortyEightAreThoseOfItsBank() throws Exception {
    Path ezx = SPEC256_GAMES.resolve("Gun Runner/gunRUNNER.ezx");
    org.junit.jupiter.api.Assumptions.assumeTrue(Files.exists(ezx), "needs the Spec256 games");
    byte[] gfx = new EzxFormat().carried(Files.readAllBytes(ezx)).get("gfx");
    byte[] top = java.util.Arrays.copyOfRange(gfx, 2 * 8 * 16384, 3 * 8 * 16384);
    assertTrue(java.util.stream.IntStream.range(0, top.length).anyMatch(k -> top[k] != 0), "no colours from 0xc000");
  }
}
