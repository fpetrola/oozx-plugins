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

import com.fpetrola.oozx.speccy.devices.spec256.Planes;
import com.fpetrola.z80.memory.Memory;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The colours of a game: eight bytes for every byte of its RAM, the rightmost pixel first, read
 * into eight memories a processor can run on.
 */
class PlanesTest {
  private static final int SOMEWHERE = 0x8000;

  private final byte[] file = new byte[Planes.LENGTH];

  /** The eight colours of one address, written the way a file has them: rightmost pixel first. */
  private void colours(int address, int... fromTheLeft) {
    for (int pixel = 0; pixel < 8; pixel++) {
      file[(address - Planes.RAM) * 8 + (7 - pixel)] = (byte) fromTheLeft[pixel];
    }
  }

  /** A byte that is no picture: every pixel the last colour where it is set, and the first where it is not. */
  private void asTheMachineHasIt(int address, int value) {
    for (int pixel = 0; pixel < 8; pixel++) {
      file[(address - Planes.RAM) * 8 + (7 - pixel)] = (byte) ((value & (0x80 >> pixel)) != 0 ? 0xff : 0);
    }
  }

  private Memory machineWith(byte... bytes) {
    return new Memory() {
      public int read(int address, int fetching) {
        return peek(address);
      }

      public int peek(int address) {
        return address < bytes.length ? bytes[address] & 0xff : 0;
      }

      public void write(int address, int value) {
      }

      public void reset() {
      }
    };
  }

  @Test
  void aPixelsColourIsOneBitOutOfEachOfTheEightPlanes() {
    colours(SOMEWHERE, 200, 1, 0, 0, 0, 0, 0, 255);
    Planes planes = Planes.of(file);

    assertEquals(200, planes.colourOf(SOMEWHERE, 0), "the leftmost pixel is the last of the eight in the file");
    assertEquals(1, planes.colourOf(SOMEWHERE, 1));
    assertEquals(255, planes.colourOf(SOMEWHERE, 7), "and the rightmost is the first");
    assertEquals(0, planes.colourOf(SOMEWHERE, 4));
  }

  @Test
  void aByteThatIsNoPictureIsEightPlanesAllEqualToIt() {
    asTheMachineHasIt(SOMEWHERE, 0b10010110);
    Planes planes = Planes.of(file);
    Memory plane = planes.plane(3, machineWith());

    assertEquals(0b10010110, plane.peek(SOMEWHERE), "every one of the eight holds the byte itself");
    assertEquals(255, planes.colourOf(SOMEWHERE, 0), "so a pixel that is set comes out the last colour");
    assertEquals(0, planes.colourOf(SOMEWHERE, 1), "and one that is not comes out the first");
  }

  @Test
  void theColoursOfAGameAreOneSizeAndNoOther() {
    assertEquals(393216, Planes.LENGTH, "49152 bytes of RAM, eight colours each");
    assertThrows(IllegalArgumentException.class, () -> Planes.of(new byte[Planes.LENGTH - 1]));
    assertThrows(IllegalArgumentException.class, () -> Planes.of(new byte[Planes.LENGTH + 1]));
  }

  @Test
  void whatAPlaneIsAskedToExecuteComesFromTheMachine() {
    colours(SOMEWHERE, 1, 1, 1, 1, 1, 1, 1, 1);
    Memory plane = Planes.of(file).plane(0, machineWith());

    assertEquals(0xff, plane.read(SOMEWHERE, 0), "read as data it is this plane's own bits");
    assertEquals(0, plane.read(SOMEWHERE, 1), "read to be executed it is the machine's byte, which here is nothing");
  }

  @Test
  void belowTheRamThereAreNoColoursAndTheMachinesByteIsAlreadyTheAnswer() {
    Memory plane = Planes.of(file).plane(5, machineWith((byte) 0x11, (byte) 0x22));

    assertEquals(0x22, plane.read(1, 0), "eight planes equal to the machine's byte say the machine's byte");
    plane.write(1, 0x99);
    assertEquals(0x22, plane.read(1, 0), "and nothing a processor writes there changes it");
  }

  @Test
  void aGameThatColouredTheRomIsReadFromItsOwnPlanesThereInstead() {
    byte[] rom = new byte[Planes.ROM_LENGTH];
    for (int pixel = 0; pixel < 8; pixel++) rom[0x1234 * 8 + (7 - pixel)] = (byte) 90;
    Planes planes = Planes.of(file);
    Memory plane = planes.plane(1, machineWith());

    assertEquals(0, plane.peek(0x1234), "without those colours the machine's own byte is the answer");
    assertFalse(planes.romColoured());

    planes.takeTheRom(rom);
    assertTrue(planes.romColoured());
    assertEquals(90, planes.colourOf(0x1234, 0), "and with them the letters the machine draws with have a colour");
    assertEquals(0xff, plane.peek(0x1234), "plane 1 of colour 90, which has that bit set in all eight pixels");
  }

  @Test
  void theColoursOfARomAreOneSizeAndNoOther() {
    assertEquals(131072, Planes.ROM_LENGTH, "16384 bytes of ROM, eight colours each");
    assertThrows(IllegalArgumentException.class, () -> Planes.of(file).takeTheRom(new byte[Planes.ROM_LENGTH - 1]));
  }

  @Test
  void whatAProcessorWritesToAPlaneIsWhatTheNextPixelIsPaintedFrom() {
    Planes planes = Planes.of(file);
    for (int plane = 0; plane < Planes.PLANES; plane++) {
      planes.plane(plane, machineWith()).write(SOMEWHERE, (plane & 1) == 0 ? 0x80 : 0);
    }

    assertEquals(0b01010101, planes.colourOf(SOMEWHERE, 0), "the planes that were written are the bits that are set");
    assertEquals(0, planes.colourOf(SOMEWHERE, 1), "and the pixels beside it were not written at all");
  }


  private static final int PAGED = 0xC000;

  /** A bank's colours as a file has them: every byte painted in one colour. */
  private static byte[] bankOf(int colour) {
    byte[] bank = new byte[Planes.BANK_LENGTH];
    java.util.Arrays.fill(bank, (byte) colour);
    return bank;
  }

  @Test
  void whatIsAtTheTopQuarterIsTheBankPagedThere() {
    Planes planes = Planes.of(file);
    Memory plane = planes.plane(0, machineWith());
    plane.write(PAGED, 0x11);

    planes.page(6);
    assertEquals(0, plane.peek(PAGED), "bank 6 was never written");
    plane.write(PAGED, 0x66);
    planes.page(0);
    assertEquals(0x11, plane.peek(PAGED), "and bank 0 kept its own");
    planes.page(6);
    assertEquals(0x66, plane.peek(PAGED));
  }

  @Test
  void theThirdThirdOfAGamesColoursIsTheBankItSaysWasPaged() {
    colours(PAGED, 9, 9, 9, 9, 9, 9, 9, 9);
    Planes planes = new Planes();
    planes.take(file, 6);

    planes.page(6);
    assertEquals(9, planes.colourOf(PAGED, 0));
    planes.page(0);
    assertEquals(0, planes.colourOf(PAGED, 0), "bank 0 got nothing from that file");
    assertEquals(9, planes.colourIn(6, 0, 3), "asked by bank it is there too");
  }

  @Test
  void aBanksOwnFileWinsOverTheGamesAndHasOneSize() {
    colours(PAGED, 9, 9, 9, 9, 9, 9, 9, 9);
    Planes planes = Planes.of(file);
    planes.takeTheBank(0, bankOf(42));

    assertEquals(42, planes.colourOf(PAGED, 0), "the bank's own file says last");
    assertTrue(planes.coloured(0));
    assertFalse(planes.coloured(3));
    assertThrows(IllegalArgumentException.class, () -> planes.takeTheBank(1, new byte[Planes.BANK_LENGTH - 1]));
    assertArrayEquals(bankOf(42), planes.bankFile(0), "and it comes back as it came");
  }

  @Test
  void aBankWithNoColoursIsEightPlanesAsTheMachineHasIt() {
    Planes planes = Planes.of(file);
    byte[] ram = new byte[0x4000];
    ram[5] = (byte) 0x81;
    planes.takeTheBank(4, bankOf(42));

    planes.theRestAsTheMachineHasIt(bank -> bank == 4 ? new byte[0x4000] : ram);

    assertEquals(255, planes.colourIn(3, 5, 0), "a set pixel is the last colour");
    assertEquals(0, planes.colourIn(3, 5, 1));
    assertEquals(42, planes.colourIn(4, 0, 0), "a bank that had its own file keeps it");
    assertEquals(0, planes.colourIn(5, 5, 0), "and so do the three the game's file brought");
  }

  @Test
  void theBankPagedIsAskedOfWhoeverPagesIt() {
    Planes planes = Planes.of(file);
    Memory plane = planes.plane(0, machineWith());
    int[] paged = {0};
    planes.pagedBy(() -> paged[0]);
    plane.write(PAGED, 0x11);

    paged[0] = 3;
    planes.followThePaging();
    assertEquals(0, plane.peek(PAGED));
    paged[0] = 0;
    planes.followThePaging();
    assertEquals(0x11, plane.peek(PAGED));
  }

  @Test
  void aGameWhoseTopBankIsOneOfTheFirstTwoHasItOnce() {
    colours(0x4000, 9, 9, 9, 9, 9, 9, 9, 9);
    colours(PAGED, 3, 3, 3, 3, 3, 3, 3, 3);
    Planes planes = new Planes();
    planes.take(file, 5);

    assertEquals(9, planes.colourIn(5, 0, 0), "bank 5 is the first third, not that and the last mixed");
  }

  private static final int SCREEN = 0x4000;

  /** The machine's RAM as a 48K has it, with a byte or two said: banks 5, 2 and 0. */
  private static java.util.function.IntFunction<byte[]> ramWith(int address, int value) {
    byte[][] ram = new byte[Planes.BANKS][Planes.RAM];
    int bank = address < 0x8000 ? 5 : address < 0xC000 ? 2 : 0;
    ram[bank][address & (Planes.RAM - 1)] = (byte) value;
    return b -> ram[b];
  }

  private static void assertNoPicture(Planes planes, int address, int value) {
    for (int pixel = 0; pixel < 8; pixel++)
      assertEquals((value & (0x80 >> pixel)) != 0 ? 0xff : 0, planes.colourOf(address, pixel), "pixel " + pixel + " as the machine has it");
  }

  @Test
  void aByteWithNoPictureThatTheMachineChangedTakesTheMachines() {
    asTheMachineHasIt(SOMEWHERE, 0b11110000);
    Planes planes = Planes.of(file);

    planes.takeWhatTheMachineShows(ramWith(SOMEWHERE, 0b00111100), 0);

    assertNoPicture(planes, SOMEWHERE, 0b00111100);
  }

  @Test
  void planesAllZeroStayAsTheyAreWhateverTheMachineHas() {
    Planes planes = Planes.of(file);

    planes.takeWhatTheMachineShows(ramWith(SOMEWHERE, 0b00111100), 0);

    assertNoPicture(planes, SOMEWHERE, 0);
  }

  @Test
  void aPictureOnTheScreenWithAPixelTheMachineDoesNotLightTakesTheMachines() {
    colours(SCREEN, 5, 5, 0, 0, 0, 0, 0, 0);
    Planes planes = Planes.of(file);

    planes.takeWhatTheMachineShows(ramWith(SCREEN, 0b00000001), 0);

    assertNoPicture(planes, SCREEN, 0b00000001);
  }

  @Test
  void aPictureOnTheScreenWhereTheMachineShowsNothingTakesTheMachines() {
    colours(SCREEN, 5, 5, 0, 0, 0, 0, 0, 0);
    Planes planes = Planes.of(file);

    planes.takeWhatTheMachineShows(ramWith(SCREEN, 0), 0);

    assertNoPicture(planes, SCREEN, 0);
  }

  @Test
  void aScreenWithNothingOnThePlanesWhereTheMachineLightsTakesTheMachines() {
    Planes planes = Planes.of(file);

    planes.takeWhatTheMachineShows(ramWith(SCREEN, 0b00111100), 0);

    assertNoPicture(planes, SCREEN, 0b00111100);
  }

  @Test
  void aPictureOnTheScreenThatFitsWhatTheMachineLightsStays() {
    colours(SCREEN, 0x50, 0x50, 0, 0, 0, 0, 0, 0);
    Planes planes = Planes.of(file);

    planes.takeWhatTheMachineShows(ramWith(SCREEN, 0b11000000), 0);

    assertEquals(0x50, planes.colourOf(SCREEN, 0));
    assertEquals(0x50, planes.colourOf(SCREEN, 1));
  }

  @Test
  void aPictureOnTheScreenWithPixelsTheMachineDoesNotLightAnyMoreTakesTheMachines() {
    // another moment's picture - a forest of another screen - over a sparser one the machine shows now
    colours(SCREEN, 5, 5, 5, 5, 0, 0, 0, 0);
    Planes planes = Planes.of(file);

    planes.takeWhatTheMachineShows(ramWith(SCREEN, 0b11000000), 0);

    assertNoPicture(planes, SCREEN, 0b11000000);
  }

  @Test
  void aPictureOutsideTheScreenStaysWhateverTheMachineHas() {
    colours(SOMEWHERE, 0x5f, 0x5f, 0, 0, 0, 0, 0, 0);
    Planes planes = Planes.of(file);

    planes.takeWhatTheMachineShows(ramWith(SOMEWHERE, 0b00000001), 0);

    assertEquals(0x5f, planes.colourOf(SOMEWHERE, 0));
    assertFalse(planes.noColoursOfItsOwnIn(2, 0), "only planes 5 and 7 tell it from no picture");
  }

  private static final int[] HIGH_AND_LOW = {0x00, 0x7f, 0x80, 0xff, 0x1a5, -1};

  @Test
  void writingOnePlaneLeavesTheOtherSevenAsTheyWere() {
    Planes planes = Planes.of(file);
    Memory[] eight = new Memory[Planes.PLANES];
    for (int plane = 0; plane < eight.length; plane++) eight[plane] = planes.plane(plane, machineWith());
    for (int written = 0; written < eight.length; written++) {
      for (int value : HIGH_AND_LOW) {
        for (int plane = 0; plane < eight.length; plane++) eight[plane].write(SOMEWHERE, 0x80 + plane);
        eight[written].write(SOMEWHERE, value);
        for (int plane = 0; plane < eight.length; plane++)
          assertEquals(plane == written ? value & 0xff : 0x80 + plane, eight[plane].peek(SOMEWHERE), written + " written " + value + ", read " + plane);
      }
    }
  }

  @Test
  void anyColoursAreSlicedIntoPlanesAndComeBackAsTheyCame() {
    java.util.Random random = new java.util.Random(1);
    byte[] rom = new byte[Planes.ROM_LENGTH], bank = new byte[Planes.BANK_LENGTH];
    random.nextBytes(file);
    random.nextBytes(rom);
    random.nextBytes(bank);
    Planes planes = new Planes();
    planes.take(file, 6);
    planes.takeTheBank(3, bank);
    planes.takeTheRom(rom);

    assertArrayEquals(file, planes.file(6));
    assertArrayEquals(bank, planes.bankFile(3));
    assertArrayEquals(rom, planes.romFile());
    for (int plane = 0; plane < Planes.PLANES; plane++) {
      Memory memory = planes.plane(plane, machineWith());
      for (int address = Planes.RAM; address < 0xC000; address++) {
        int sliced = 0;
        for (int fromTheRight = 0; fromTheRight < 8; fromTheRight++)
          sliced |= (file[(address - Planes.RAM) * 8 + fromTheRight] >> plane & 1) << fromTheRight;
        assertEquals(sliced, memory.peek(address));
      }
    }
  }

  @Test
  void aScreenAboutToChangeIsToldWhileItStillShowsWhatItDid() {
    Planes planes = Planes.of(file);
    Memory plane = planes.plane(0, machineWith());
    List<String> told = new ArrayList<>();
    planes.screenChanging(at -> told.add(at + " was " + planes.colourIn(5, at, 0)));

    plane.write(0x4005, 0x80);
    plane.write(0x4005, 0x80);
    plane.write(0x5800, 0x80);
    plane.write(SOMEWHERE, 0x80);
    planes.page(3);
    plane.write(0xc006, 0x80);
    planes.page(7);
    plane.write(0xc007, 0x80);

    assertEquals(List.of("5 was 0", "7 was 0"), told, "only what changes, of the bitmap, in the two banks a screen is in");
    assertEquals(1, planes.colourIn(5, 5, 0));
  }
}
