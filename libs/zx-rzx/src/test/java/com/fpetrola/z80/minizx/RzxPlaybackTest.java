package com.fpetrola.z80.minizx;

import com.fpetrola.z80.cpu.DefaultInstructionExecutor;
import com.fpetrola.z80.cpu.OOZ80;
import com.fpetrola.z80.cpu.State;
import com.fpetrola.z80.ide.rzx.CreatorInfo;
import com.fpetrola.z80.ide.rzx.InputRecordingBlock;
import com.fpetrola.z80.ide.rzx.RzxFile;
import com.fpetrola.z80.instructions.factory.DefaultInstructionFactory;
import com.fpetrola.z80.minizx.emulation.MockedMemory;
import com.fpetrola.z80.registers.DefaultRegisterBankFactory;
import com.fpetrola.z80.spy.NullInstructionSpy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RzxPlaybackTest {
  @Test
  void anInterruptWhoseHandlerStartsWithAPrefixedInstructionCountsTheAcknowledgeAndBothItsFetches() {
    // Batman The Movie: its handler starts with PUSH IX; taken as two fetches, every frame ran one fetch long
    RzxPlayback playback = playback(new int[]{3, 5}, bytes(0x8000, 0x18, 0xFE), bytes(0x38, 0xDD, 0xE5, 0xFB, 0xED, 0x4D));
    playback.playFrames(2);
    assertEquals(7, playback.getInstructions());
  }

  @Test
  void anInstructionThatWritesRCountsItsOwnTwoFetches() {
    RzxPlayback playback = playback(new int[]{4}, bytes(0x8000, 0x3E, 0x55, 0xED, 0x4F, 0x18, 0xFE), bytes(0x38, 0xFB, 0xED, 0x4D));
    playback.playFrames(1);
    assertEquals(4, playback.getInstructions());
  }

  @Test
  void aFrameThatEndsOnAnEiTakesItsInterruptAfterTheInstructionTheEiShadowsAndItsAcknowledgeIsNoFetchOfTheNextFrame() {
    // Head over Heels, frame 904: the line was dropped after the instruction the EI shadows and the frame lost its interrupt
    RzxPlayback playback = playback(new int[]{1, 3}, bytes(0x8000, 0xFB, 0x3C, 0x18, 0xFE), bytes(0x38, 0x04, 0x04, 0x04, 0xFB, 0xED, 0x4D));
    playback.playFrames(1);
    assertEquals(3, playback.getInstructions());
    playback.playFrames(1);
    assertEquals(5, playback.getInstructions());
  }

  /**
   * A machine that changes processor gets a new state with it: the frame's interrupt has to go
   * to the processor running now, not to the one the playback was made over.
   */
  @Test
  void movedToAnotherProcessorTheFramesInterruptGoesToThatOne() {
    RZXPlayerIO player = new RZXPlayerIO();
    OOZ80[] running = {cpu(player, bytes(0x8000, 0x18, 0xFE))};
    OOZ80 first = running[0];
    RzxPlayback playback = new RzxPlayback(first, player, recording(new int[]{3}), tstates -> {
    }, fetches -> running[0].runFetches(fetches, running[0]::execute));
    running[0] = cpu(player, bytes(0x8000, 0x18, 0xFE));

    playback.movesTo(running[0]);
    playback.playFrame();

    assertEquals(false, running[0].getState().isIff1(), "the processor running now took the interrupt");
    assertEquals(true, first.getState().isIff1(), "and the one left behind did not");
  }

  @Test
  void aRecorderThatMarksItsInterruptsWithAShortFrameHasNoneWhereTheNextFrameIsLong() {
    // SPIN, Emlyn Hughes frame 12210: the frame ended on the handler's own EI and the replay took an interrupt that was not recorded
    RzxPlayback playback = playback(new int[]{10, 10, 1, 1, 1, 1, 1}, bytes(0x8000, 0x18, 0xFE), bytes(0x38, 0xDD, 0xE5, 0xED, 0x4D));
    playback.playFrames(2);
    assertEquals(21, playback.getInstructions());
  }

  @ParameterizedTest
  @CsvSource({"33000, 0", "33000, 1", "1, 0", "1, 1"})
  void everyFrameEndsOnItsLastFetchAfterTheFetchCountWrapsAround(int recorded, int acknowledge) {
    // Avalon, frame 208009: the count passed 2^31 inside it and it never ended. 32768 of these frames with their acknowledge are 2^31 exactly
    InputRecordingBlock block = new InputRecordingBlock();
    block.frames = java.util.Collections.nCopies(recorded, frame(65535));
    RZXPlayerIO player = new RZXPlayerIO();
    player.setContinueLiveAtEnd(true);
    player.setAcceptsInterrupt(() -> acknowledge == 1);
    player.setup(new RzxFile(null, null, null, block));
    java.util.function.IntPredicate endOfFrame = player.getInterruptionCondition();
    int ended = 0;
    for (int fetch = 65535; ended < 33000 && !endOfFrame.test(fetch - 1) && endOfFrame.test(fetch); fetch += 65535 + acknowledge)
      ended++;
    assertEquals(33000, ended);
  }

  private static int[] bytes(int address, int... bytes) {
    int[] chunk = new int[bytes.length + 1];
    chunk[0] = address;
    System.arraycopy(bytes, 0, chunk, 1, bytes.length);
    return chunk;
  }

  private static InputRecordingBlock.Frame frame(int fetches) {
    InputRecordingBlock.Frame frame = new InputRecordingBlock.Frame();
    frame.fetchCounter = fetches;
    frame.returnValues = new byte[0];
    return frame;
  }

  private static RzxPlayback playback(int[] frameFetches, int[]... chunks) {
    RZXPlayerIO player = new RZXPlayerIO();
    OOZ80 ooz80 = cpu(player, chunks);
    return new RzxPlayback(ooz80, player, recording(frameFetches), tstates -> {
    }, fetches -> ooz80.runFetches(fetches, ooz80::execute));
  }

  private static OOZ80 cpu(RZXPlayerIO player, int[]... chunks) {
    State state = new State(player, new DefaultRegisterBankFactory().createBank(), new MockedMemory(true));
    for (int[] chunk : chunks)
      for (int i = 1; i < chunk.length; i++)
        state.getMemory().write(chunk[0] + i - 1, chunk[i]);
    state.getPc().write(0x8000);
    state.getRegisterSP().write(0xFF00);
    state.setIff1(true);
    state.setIntMode(State.InterruptionMode.IM1);
    return new OOZ80(state, com.fpetrola.z80.minizx.emulation.Helper.getInstructionFetcher(state, new NullInstructionSpy(), new DefaultInstructionFactory(state)), new DefaultInstructionExecutor(state, false));
  }

  private static RzxFile recording(int[] frameFetches) {
    InputRecordingBlock block = new InputRecordingBlock();
    for (int fetches : java.util.stream.IntStream.concat(java.util.Arrays.stream(frameFetches), java.util.stream.IntStream.generate(() -> 1000).limit(5)).toArray())
      block.frames.add(frame(fetches));
    block.numberOfFrames = block.frames.size();
    CreatorInfo spin = new CreatorInfo();
    spin.creatorId = "SPIN 0.6";
    return new RzxFile(null, spin, null, block);
  }
}
