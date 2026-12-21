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

package com.fpetrola.oozx.rzx;

import com.fpetrola.oozx.Speccy;
import com.fpetrola.oozx.speccy.modules.snapshot.Snapshots;
import com.fpetrola.oozx.speccy.modules.sound.SilentSoundDevice;
import com.fpetrola.z80.cpu.MemorySetter;
import com.fpetrola.z80.cpu.State;
import com.fpetrola.z80.ide.rzx.RzxFile;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * The state a recording starts from, for a processor that replays it WITHOUT the machine around it: an analysis
 * that runs the recording one instruction at a time and watches every byte, with no screen, no sound and no
 * clock of its own.
 * <p>
 * It is read the way a session reads it, through the machine's own snapshot path -- the recording carries its start
 * as a snapshot, z80, szx or sna by its extension -- so that what a bare processor starts from is exactly what the
 * emulator starts from. A machine is built only to read it and let go of; what is kept is what a processor needs:
 * the 64K it sees, ROM included, and the processor's own state, registers, pins and latches. A machine that pages
 * through 7FFD also leaves its banks and its latch, so that the processor's 64K can be paged as the machine would
 * ({@link #banks}).
 */
public final class RecordingStart {
  private final int[] memory;
  private final State processor;
  /** the banks of a machine that pages, or null for one that does not. */
  private final PagedBanks banks;

  private RecordingStart(int[] memory, State processor, PagedBanks banks) {
    this.memory = memory;
    this.processor = processor;
    this.banks = banks;
  }

  public static RecordingStart of(RzxFile recording) {
    return of(recording, null);
  }

  /** The start of a recording read from that file, which is where a snapshot it leaves out is looked for: beside it. */
  public static RecordingStart of(RzxFile recording, java.io.File recordedFile) {
    if (recording.getSnapshotBlock() == null || recording.getSnapshotBlock().getSnapshotData() == null)
      throw new IllegalArgumentException("the recording carries no snapshot, so there is no state to start it from");
    return ofSnapshot(RzxSession.snapshotFileOf(recording, recordedFile));
  }

  /**
   * The state a snapshot file holds -- one not inside a recording, the way a bench or a translated game starts --
   * read through the machine's snapshot path like a recording's own: z80, szx, sna or sp by its extension.
   */
  public static RecordingStart ofSnapshot(Path snapshot) {
    if (!Files.isRegularFile(snapshot))
      throw new IllegalArgumentException("there is no snapshot at " + snapshot);
    Speccy speccy = Speccy.create();
    // it never plays: with a card of its own it would take the sound of the machine that does
    speccy.sound.output.enabled = false;
    speccy.sound.setCard(new SilentSoundDevice());
    try {
      speccy.init();
      Snapshots.of(speccy).load(snapshot.toAbsolutePath().toString());
      State loaded = speccy.cpu.getOoz80().getState();
      int[] memory = new int[0x10000];
      for (int address = 0; address < memory.length; address++)
        memory[address] = loaded.getMemory().read(address) & 0xff;
      return new RecordingStart(memory, loaded, banksOf(speccy));
    } finally {
      speccy.end();
    }
  }

  private static PagedBanks banksOf(Speccy speccy) {
    var model = speccy.machine.current;
    if (!model.pagesThrough7ffd())
      return null;
    byte[][] ram = new byte[8][], rom = new byte[2][];
    for (int page = 0; page < ram.length; page++)
      ram[page] = speccy.banks.ram(page).bytes;
    for (int page = 0; page < rom.length; page++)
      rom[page] = speccy.banks.rom(page).bytes;
    return new PagedBanks(ram, rom, model.paging().port7ffd());
  }

  /** The banks of the machine, paged by the latch it started with, for a processor of its own; null if it does not page. */
  public PagedBanks banks() {
    return banks == null ? null : banks.copy();
  }

  /**
   * A bare processor at the start of the recording: its state, and the 64K written into its memory the way a
   * snapshot always was -- with the write listeners off and the clock at zero ({@link MemorySetter}).
   */
  public void startOn(State processor) {
    applyTo(processor);
    byte[] bytes = new byte[memory.length];
    for (int address = 0; address < memory.length; address++)
      bytes[address] = (byte) memory[address];
    new MemorySetter(processor.getMemory(), bytes, processor).setData(bytes);
  }

  /** The 64K the processor sees when the recording starts, ROM included; a copy. */
  public int[] memory() {
    return memory.clone();
  }

  /**
   * Puts the processor's state at the start -- registers, pins and latches -- into {@code processor}. Its run state
   * follows the halt, as {@link State#setHalted} sets it, and not the machine that read the start, which never ran.
   */
  public void applyTo(State processor) {
    processor.takeFrom(this.processor);
    processor.setHalted(processor.isHalted());
  }
}
