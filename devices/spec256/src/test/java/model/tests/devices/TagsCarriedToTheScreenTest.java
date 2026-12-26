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

import com.fpetrola.oozx.games.Shelf;
import com.fpetrola.oozx.Speccy;
import com.fpetrola.oozx.speccy.devices.spec256.tags.Complemented;
import com.fpetrola.oozx.speccy.devices.spec256.tags.Recording;
import com.fpetrola.oozx.speccy.devices.spec256.tags.Spec256Tags;
import com.fpetrola.oozx.speccy.devices.spec256.tags.Stretch;
import com.fpetrola.oozx.speccy.devices.spec256.tags.Tagged;
import com.fpetrola.oozx.speccy.devices.spec256.tags.Zone;
import com.fpetrola.oozx.speccy.machine.Spec48;
import com.fpetrola.z80.method.colour.Box;
import com.fpetrola.z80.registers.RegisterName;
import model.harness.MachineTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Zones of memory tagged one bit each and carried to the screen by the eight followers: a sprite of zone A, put on a
 * background through a mask the way games do it - (screen AND mask) OR sprite - lands on the screen as tag A's box,
 * exactly, and the background around it carries no A.
 */
class TagsCarriedToTheScreenTest extends MachineTest {
  private static final int CODE = 0x8000, SPRITE = 0x9000, MASK = 0x9100, SCREEN = 0x4048;
  private static final int[] ROWS = {0x18, 0x3C, 0x7E, 0xFF, 0xFF, 0x7E, 0x3C, 0x18};
  private static final int[] PROGRAM = {
      0xF3,                   // DI
      0x21, 0x00, 0x90,       // LD HL,SPRITE
      0xDD, 0x21, 0x00, 0x91, // LD IX,MASK
      0x11, 0x48, 0x40,       // LD DE,SCREEN (x 64, y 16)
      0x06, 0x08,             // LD B,8
      0x1A,                   // LD A,(DE)
      0xDD, 0xA6, 0x00,       // AND (IX+0)
      0xB6,                   // OR (HL)
      0x12,                   // LD (DE),A
      0x23,                   // INC HL
      0xDD, 0x23,             // INC IX
      0x14,                   // INC D: the next pixel row
      0x10, 0xF4,             // DJNZ back to LD A,(DE)
      0x18, 0xFE};            // JR $
  /** Five bytes ORed together onto the screen: one pixel of five zones. */
  private static final int[] FIVE = {
      0xF3,                   // DI
      0x3A, 0x00, 0x90,       // LD A,(SPRITE)
      0x21, 0x01, 0x90,       // LD HL,SPRITE+1
      0xB6, 0x23, 0xB6, 0x23, 0xB6, 0x23, 0xB6, // OR (HL), INC HL, four times
      0x32, 0x48, 0x40,       // LD (SCREEN),A
      0x18, 0xFE};            // JR $
  /** The sprite cut out of the background instead: screen AND NOT sprite, so its pixels are the ones the machine clears. */
  private static final int[] HOLE = {
      0xF3,                   // DI
      0x21, 0x00, 0x90,       // LD HL,SPRITE
      0x11, 0x48, 0x40,       // LD DE,SCREEN
      0x06, 0x08,             // LD B,8
      0x7E,                   // LD A,(HL)
      0x2F,                   // CPL
      0x4F,                   // LD C,A
      0x1A,                   // LD A,(DE)
      0xA1,                   // AND C
      0x12,                   // LD (DE),A
      0x23,                   // INC HL
      0x14,                   // INC D
      0x10, 0xF6,             // DJNZ back to LD A,(HL)
      0x18, 0xFE};            // JR $
  private static final Zone A = new Zone(SPRITE, SPRITE + 8), B = new Zone(0xA000, 0xA400);

  @TempDir
  Path work;

  /** A machine with the program at its start, the screen all set, played a frame at a time. */
  private final class Drawing implements Recording {
    private final Speccy speccy = silentMachine();

    Drawing() {
      this(PROGRAM, ROWS);
    }

    Drawing(int[] program, int[] sprite) {
      select(speccy, speccy.machine.model(Spec48.class));
      for (int at = 0x4000; at < 0x5800; at++) speccy.memory.poke(at, (byte) 0xFF);
      for (int at = 0x5800; at < 0x5B00; at++) speccy.memory.poke(at, (byte) 0x38);
      for (int i = 0; i < program.length; i++) speccy.memory.poke(CODE + i, (byte) program[i]);
      for (int row = 0; row < ROWS.length; row++) {
        speccy.memory.poke(SPRITE + row, (byte) sprite[row]);
        speccy.memory.poke(MASK + row, (byte) ~ROWS[row]);
      }
      speccy.cpu.getOoz80().getState().getRegister(RegisterName.PC).write(CODE);
      speccy.cpu.getOoz80().getState().getRegister(RegisterName.SP).write(0xFF00);
    }

    @Override
    public Speccy machine() {
      return speccy;
    }

    @Override
    public void colouredBy(Path colours) {
      speccy.peripheralRegistry.anyThatIs(com.fpetrola.oozx.speccy.peripherals.FilesOfItsOwn.class).beside(Shelf.create().of(colours.toString()));
    }

    @Override
    public boolean playFrame() {
      speccy.loop.applyWhatWasDeferred();
      runFrames(speccy, 1);
      return true;
    }
  }

  /** Every box of every tag, and what was unread, in order: what two answers are compared by. */
  private static String said(Tagged tagged) {
    StringBuilder said = new StringBuilder();
    tagged.boxes().eachTrack((tag, track) -> track.eachBox((frame, box) -> said.append(tag).append(' ').append(frame).append(' ').append(box).append('\n')));
    return said.append(tagged.unread()).toString();
  }

  private static final Box SPRITE_BOX = new Box(64, 16, 71, 23);

  @Test
  void theSpriteOfAZoneLandsAsThatTagsBoxExactly() {
    try (Spec256Tags tags = new Spec256Tags(Drawing::new, work, 1)) {
      Tagged tagged = tags.boxesOf(List.of(A, B), new Stretch(0, 3));

      assertEquals(SPRITE_BOX, tagged.of(A).at(2), "tag A covers the sprite's pixels and nothing else: the masked background carries no A");
      assertEquals(3, tagged.of(A).frames(), "in every frame of the stretch");
      assertNull(tagged.of(B), "a zone that never reaches the screen has no box");
      assertTrue(tagged.unread().isEmpty());
    }
  }

  @Test
  void aTagCarriedComplementedIsItsOwnTagNotAllTheOthers() {
    try (Spec256Tags tags = new Spec256Tags(() -> new Drawing(HOLE, ROWS), work, 1)) {
      Tagged tagged = tags.boxesOf(List.of(A, B), new Stretch(0, 2));

      assertEquals(SPRITE_BOX, tagged.of(new Complemented(A)).at(1),
          "the hole has every bit but A's set: that is A, complemented, as a CPL leaves it");
      assertNull(tagged.of(A), "kept apart from A as it is, which could be another picture of the same zone");
      assertNull(tagged.of(B), "and not B, though B's bit is set there");
      assertNull(tagged.of(new Complemented(B)));
    }
  }

  @Test
  void fiveZonesTogetherAreNotTakenForTheThreeAbsentOnesComplemented() {
    List<Zone> zones = new ArrayList<>(new Zone(SPRITE, SPRITE + 5).slices(1));
    zones.addAll(new Zone(0xA000, 0xAC00).slices(0x400));
    try (Spec256Tags tags = new Spec256Tags(() -> new Drawing(FIVE, new int[]{0x80, 0x80, 0x80, 0x80, 0x80, 0, 0, 0}), work, 1)) {
      Tagged tagged = tags.boxesOf(zones, new Stretch(0, 2));

      for (Zone zone : zones) {
        assertNull(tagged.of(zone), "five bits set cannot be told from a complement of three: " + zone);
        assertNull(tagged.of(new Complemented(zone)), "nor taken for one: " + zone);
      }
      assertEquals(Map.of(0, 1, 1, 1), tagged.unread(), "the one pixel is counted as unread, each frame");
    }
  }

  @Test
  void runsInParallelAnswerAsOneAfterAnotherWhateverTheZones() {
    List<Zone> some = new ArrayList<>(new Zone(0x8800, 0x9000).slices(0x80));
    some.add(A);
    some.add(B);
    List<Zone> others = new ArrayList<>(new Zone(SPRITE, SPRITE + 8).slices(1));
    others.addAll(new Zone(0x4000, 0x5800).slices(0x300));
    for (List<Zone> zones : List.of(some, others)) {
      try (Spec256Tags alone = new Spec256Tags(Drawing::new, work.resolve("alone"), 1);
           Spec256Tags together = new Spec256Tags(Drawing::new, work.resolve("together"), 2)) {
        Tagged one = alone.boxesOf(zones, new Stretch(0, 2)), other = together.boxesOf(zones, new Stretch(0, 2));

        assertFalse(said(other).isEmpty());
        assertEquals(said(one), said(other), "the runs are independent, whichever thread takes each");
      }
    }
  }

  @Test
  void aZoneIsNarrowedInEightsWhereTheChoiceSaysDownToTheByte() {
    try (Spec256Tags tags = new Spec256Tags(Drawing::new, work, 1)) {
      Zone found = tags.narrowed(new Zone(SPRITE, MASK), new Stretch(0, 2), seen -> {
        List<Zone> there = new ArrayList<>();
        seen.boxes().eachTrack((tag, track) -> {
          if (tag instanceof Zone zone) there.add(zone);
        });
        return there.stream().findFirst();
      });

      assertEquals(new Zone(SPRITE, SPRITE + 1), found, "down to the sprite's first byte");
      assertEquals(new Box(67, 16, 68, 16), tags.boxesOf(List.of(found), new Stretch(0, 2)).of(found).at(1),
          "and that byte's box is its own row");
    }
  }

  @Test
  void aBankIsSaidOnlyOfTheTopQuarter() {
    assertThrows(IllegalArgumentException.class, () -> new Zone(0x8000, 0x8100).inBank(3));
    assertThrows(IllegalArgumentException.class, () -> new Zone(0xC000, 0xC100).inBank(5), "5 is always at 4000");
    assertEquals(new Zone(0xC000, 0xC100, 7), new Zone(0xC000, 0xC100).inBank(7));
  }
}
