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
import com.fpetrola.oozx.speccy.modules.snapshot.Snapshots;
import com.fpetrola.oozx.speccy.modules.sound.SilentSoundDevice;
import com.fpetrola.oozx.speccy.modules.sound.SoundCard;
import com.fpetrola.oozx.speccy.modules.z80.SpectrumZ80Clock;
import model.harness.PackedText;
import com.fpetrola.oozx.speccy.devices.ay.AyPeripheral;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The net over the machine: every fixture loaded into a fresh machine, and the machine described,
 * as it was when these goldens were written. What a format leaves in the machine is what matters,
 * so this is what every format that replaces another is held to. With
 * -Dsnapshots.writeMachineGoldens=true it writes them instead.
 */
class EveryFixtureLoadsIntoTheMachineAsItDidTest {

  static final boolean WRITING = Boolean.getBoolean("snapshots.writeMachineGoldens");

  static String loaded(Path fixture) {
    Speccy speccy = Speccy.create(new SpectrumZ80Clock(), binder -> binder.bind(SoundCard.class).to(SilentSoundDevice.class));
    speccy.init();
    speccy.picture.active = false;
    try {
      Snapshots.of(speccy).load(fixture.toString());
      return MachineDescription.of(speccy);
    } catch (RuntimeException refused) {
      return "refused\n";
    } finally {
      speccy.end();
    }
  }

  /** A session kept in the settings before they said their kind: paged as it was, and the chip with its tune. */
  @Test
  void anOldSessionOfA128KComesBackPagedAndWithItsSoundChip() throws Exception {
    Speccy speccy = AMachineComesBackWithItsWindowTest.machine();
    Snapshots.of(speccy).loadPacked(PackedText.of(Files.readAllBytes(Fixtures.HERE.resolve("banks.z80"))));
    assertEquals(Fixtures.text(Fixtures.golden(Fixtures.HERE.resolve("banks.z80"), "machine")), MachineDescription.of(speccy));
    AyPeripheral chip = (AyPeripheral) speccy.peripheralRegistry.find(AyPeripheral.class);
    assertEquals(0x07, chip.selected());
    assertEquals(0x18, chip.register(8));
  }

  /** What the reader and the writer before the formats made of each file, as far as it carries: the goldens they left. */
  @Test
  void whatWasReadAndWrittenBeforeStillHolds(@TempDir Path temp) {
    List<String> found = new ArrayList<>();
    for (Path fixture : Fixtures.all()) {
      compare(found, fixture, "read", Fixtures.extensionOf(fixture), () -> loaded(fixture));
      compare(found, fixture, "written", "z80", () -> loaded(savedAsZ80(fixture, temp.resolve("saved.z80"))));
    }
    Differences.areTheKnownOnes("before-differences.txt", found);
  }

  private static void compare(List<String> found, Path fixture, String kind, String format, Supplier<String> now) {
    Path golden = Fixtures.HERE.resolve("goldens/" + Fixtures.nameOf(fixture) + "." + kind + ".txt");
    if (!Files.exists(golden) || Fixtures.text(golden).isBlank()) return;
    Fields before = Fields.parse(Fixtures.text(golden));
    String loaded = now.get();
    if (before.isRefused() || loaded.startsWith("refused")) {
      if (before.isRefused() != loaded.startsWith("refused")) found.add(Fixtures.nameOf(fixture) + " " + kind + ": refused by one");
    } else {
      before.carriedBy(format).differencesFrom(Fields.ofMachine(loaded).carriedBy(format)).stream()
          .filter(difference -> !difference.startsWith("joystick:"))
          .forEach(difference -> found.add(Fixtures.nameOf(fixture) + " " + kind + ": " + difference));
    }
  }

  private static Path savedAsZ80(Path fixture, Path to) {
    Speccy speccy = WhatAFormatWritesLoadsTheSameTest.machine();
    try {
      Snapshots.of(speccy).load(fixture.toString());
      Snapshots.of(speccy).save(to.toString());
      return to;
    } finally {
      speccy.end();
    }
  }

  @TestFactory
  Stream<DynamicTest> eachFixtureLeavesTheMachineAsItDid() {
    return Fixtures.all().stream().map(fixture -> DynamicTest.dynamicTest(Fixtures.nameOf(fixture), () -> {
      Path golden = Fixtures.golden(fixture, "machine");
      String now = loaded(fixture);
      if (WRITING) {
        Fixtures.write(golden, now);
      } else {
        assertEquals(Fixtures.text(golden), now, Fixtures.nameOf(fixture));
      }
    }));
  }
}
