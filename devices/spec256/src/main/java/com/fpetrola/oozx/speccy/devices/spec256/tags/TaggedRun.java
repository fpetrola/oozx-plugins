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
package com.fpetrola.oozx.speccy.devices.spec256.tags;

import com.fpetrola.oozx.Speccy;
import com.fpetrola.oozx.speccy.devices.spec256.Planes;
import com.fpetrola.oozx.speccy.devices.spec256.Spec256Peripheral;
import com.fpetrola.z80.method.colour.Box;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;

/**
 * One run: up to eight zones, each a bit of its own, carried through a recording by the eight followers.
 * <p>
 * The colours laid are made for it. A byte of zone k has, for each pixel the machine has set, colour {@code 1 << k} -
 * plane k is the machine's bit, the other seven say nothing - and 0 where it is not set. A byte of no zone has the
 * machine's byte in all eight planes (255 where set): ANDed with a tagged byte, as a mask is, it lets the tag through,
 * and ORed it covers everything, as the machine's own picture does. The followers do plain bitwise arithmetic - the
 * levelled operations are said to be off beside the colours - so an OR of two tags is both and an AND is what both
 * have: a pixel says which zones it was made of. On a 128K every bank has a file of its own beside ({@code .gf0} to
 * {@code .gf7}), so a zone said of a bank not paged at the start is tagged too.
 * <p>
 * On the screen, a pixel of colour 0 is not set and one of 255 is the machine's own, with no tag. Of the rest:
 * <ul>
 * <li>up to four bits set: each is a zone that reached it;</li>
 * <li>seven: one zone complemented, as a CPL or an XOR FF leaves it - the bit clear is the zone (see {@link Complemented});</li>
 * <li>five or six: that many zones, or a complement of two or three - it cannot be told, so it is given to none and
 * counted ({@link Tagged#unread}).</li>
 * </ul>
 * Ported from the prototype {@code investigacion/tools/sombra-spec256/Taint.java} (mode {@code bit}).
 */
final class TaggedRun {
  static final int MOST = Planes.PLANES;
  private static final String RULES = "GFXLeveledOR=0\nGFXLeveledAND=0\nGFXLeveledXOR=0\n";
  private static final int BITMAP = 0x1800, UNTAGGED = 255, AS_IT_IS = MOST / 2, COMPLEMENTED = MOST - 1;

  private final List<Zone> zones;
  private final Stretch stretch;

  TaggedRun(List<Zone> zones, Stretch stretch) {
    if (zones.isEmpty() || zones.size() > MOST) throw new IllegalArgumentException("a run carries 1 to " + MOST + " zones, not " + zones.size());
    this.zones = List.copyOf(zones);
    this.stretch = stretch;
  }

  /**
   * Plays a recording with these zones laid on it, in a folder of the run's own that is gone after, and what they made.
   * Making the machine and laying the colours is done holding {@code settingUp}, one run at a time: a machine is made
   * through the shared settings ({@code dev.plugdesk.app.Configuration}), which two threads making machines at once
   * break with a ConcurrentModificationException. Playing is each run's own.
   */
  Tagged on(Supplier<Recording> recordings, Path folder, Object settingUp) {
    try {
      Recording recording;
      Spec256Peripheral nine;
      synchronized (settingUp) {
        recording = recordings.get();
        nine = laidOn(recording, folder);
      }
      Speccy speccy = recording.machine();
      Tagged tagged = new Tagged();
      for (int frame = 0; frame < stretch.to() && recording.playFrame(); frame++) {
        if (stretch.holds(frame)) read(nine, speccy.banks.shown().pageNum, frame, tagged);
      }
      return tagged;
    } catch (IOException cannot) {
      throw new UncheckedIOException(cannot);
    } finally {
      gone(folder);
    }
  }

  private Spec256Peripheral laidOn(Recording recording, Path folder) throws IOException {
    Speccy speccy = recording.machine();
    Path colours = folder.resolve("tags.gfx");
    int top = topOf(speccy);
    Files.write(colours, coloursOf(speccy, top));
    if (speccy.machine.current.pagesThrough7ffd()) {
      for (int bank = 0; bank < Planes.BANKS; bank++) {
        if (bank != 5 && bank != 2) Files.write(folder.resolve("tags.gf" + bank), bankColours(speccy, bank, 0xC000, top));
      }
    }
    Files.write(folder.resolve("tags.cfg"), RULES.getBytes(StandardCharsets.ISO_8859_1));
    recording.colouredBy(colours);
    Spec256Peripheral nine = speccy.peripheralRegistry.anyThatIs(Spec256Peripheral.class);
    if (nine == null || nine.playing() == null) throw new IllegalStateException("the tags were not taken: is Spec256 on this machine?");
    return nine;
  }

  private static int topOf(Speccy speccy) {
    return speccy.machine.current.pagesThrough7ffd() ? speccy.machine.current.paging().page(3) : 0;
  }

  /** The colours of banks 5, 2 and the one at the top, in the order a game's colours have them. */
  private byte[] coloursOf(Speccy speccy, int top) {
    int[] banks = {5, 2, top};
    byte[] colours = new byte[Planes.LENGTH];
    for (int third = 0; third < banks.length; third++) {
      byte[] bank = bankColours(speccy, banks[third], Planes.RAM * (third + 1), top);
      System.arraycopy(bank, 0, colours, third * Planes.BANK_LENGTH, Planes.BANK_LENGTH);
    }
    return colours;
  }

  /** The colours of one bank, seen at an address: 4000 for 5, 8000 for 2, C000 for any other. */
  private byte[] bankColours(Speccy speccy, int bank, int at, int top) {
    byte[] ram = speccy.banks.ram(bank).bytes, colours = new byte[Planes.BANK_LENGTH];
    for (int offset = 0; offset < Planes.RAM; offset++) {
      int tag = tagOf(at + offset, bank, top), machine = ram[offset] & 0xff;
      int set = tag < 0 ? UNTAGGED : 1 << tag;
      for (int bit = 0; bit < 8; bit++) colours[offset * 8 + bit] = (byte) ((machine >> bit & 1) != 0 ? set : 0);
    }
    return colours;
  }

  private int tagOf(int address, int bank, int top) {
    for (int tag = 0; tag < zones.size(); tag++) if (zones.get(tag).holds(address, bank, top)) return tag;
    return -1;
  }

  /** The box of each tag on the bitmap shown, this frame. */
  private void read(Spec256Peripheral nine, int bank, int frame, Tagged tagged) {
    Box[] seen = new Box[zones.size()], complemented = new Box[zones.size()];
    int unread = 0;
    for (int offset = 0; offset < BITMAP; offset++) {
      int y = ((offset >> 8) & 7) | ((offset >> 2) & 0x38) | ((offset >> 5) & 0xC0), x = (offset & 31) * 8;
      for (int pixel = 0; pixel < 8; pixel++) {
        int colour = nine.colourIn(bank, offset, pixel), bits = Integer.bitCount(colour);
        if (colour == 0 || colour == UNTAGGED) continue;
        if (bits > AS_IT_IS && bits < COMPLEMENTED) {
          unread++;
          continue;
        }
        Box[] into = bits == COMPLEMENTED ? complemented : seen;
        int tags = bits == COMPLEMENTED ? ~colour & UNTAGGED : colour;
        Box here = new Box(x + pixel, y, x + pixel, y);
        for (int tag = 0; tag < into.length; tag++) {
          if ((tags >> tag & 1) != 0) into[tag] = into[tag] == null ? here : into[tag].union(here);
        }
      }
    }
    for (int tag = 0; tag < seen.length; tag++) {
      if (seen[tag] != null) tagged.seen(frame, zones.get(tag), seen[tag]);
      if (complemented[tag] != null) tagged.seen(frame, new Complemented(zones.get(tag)), complemented[tag]);
    }
    tagged.unread(frame, unread);
  }

  private static void gone(Path folder) {
    try (Stream<Path> all = Files.walk(folder)) {
      for (Path path : all.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(path);
    } catch (IOException leftBehind) {
      // only room on the disk: what is read has been read
    }
  }
}
