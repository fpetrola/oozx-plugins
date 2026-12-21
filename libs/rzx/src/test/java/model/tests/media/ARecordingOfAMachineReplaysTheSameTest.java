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

package model.tests.media;

import com.fpetrola.oozx.Speccy;
import com.fpetrola.oozx.rzx.RzxRecorder;
import com.fpetrola.oozx.rzx.RzxSession;
import com.fpetrola.z80.ide.rzx.InputRecordingBlock;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * What a recorder keeps of a machine being played, a session plays again to the same screen:
 * measured by playing a known recording, recording the machine it drives from some frame on, and
 * playing that recording on a second machine.
 */
class ARecordingOfAMachineReplaysTheSameTest {
  private static final int SKIPPED = 1000, RECORDED = 3000;
  private RzxSession played;

  private static File recording() {
    try {
      return model.harness.TestFiles.testFile("/rzx/jsw-full.rzx");
    } catch (Exception e) {
      throw new IllegalStateException("the jsw-full.rzx test resource is missing", e);
    }
  }

  @Test
  @Timeout(value = 10, unit = TimeUnit.MINUTES)
  void the_recording_of_a_played_machine_replays_to_the_same_screen() throws Exception {
    played = RzxSession.open(recording()).quiet();
    for (int frame = 0; frame < SKIPPED; frame++) played.playFrame();
    RzxRecorder recorder = new RzxRecorder(played.getSpeccy());
    List<byte[]> seen = screensAsEachFrameBegins(played.getSpeccy());
    for (int frame = 0; frame < RECORDED; frame++) played.playFrame();
    assertReplaysTheSame(recorder, seen);
    played.release();
  }

  /** The window's way: a machine running free, recorded through its own port bus, replays to the same screens. */
  @Test
  @Timeout(value = 10, unit = TimeUnit.MINUTES)
  void a_machine_running_free_recorded_through_its_ports_replays_to_the_same_screen() throws Exception {
    played = RzxSession.open(recording()).quiet();
    for (int frame = 0; frame < SKIPPED; frame++) played.playFrame();
    Speccy speccy = played.getSpeccy();
    speccy.speed.setEmulation(com.fpetrola.oozx.speccy.modules.timer.Speed.UNLIMITED);
    played.release();
    RzxRecorder recorder = new RzxRecorder(speccy);
    List<byte[]> seen = screensAsEachFrameBegins(speccy);
    for (int frame = 0; frame < RECORDED; frame++) {
      long frames = speccy.machine.current.frameCount();
      while (speccy.machine.current.frameCount() == frames) {
        speccy.loop.doOpcodes();
        speccy.scheduler.runDue();
      }
    }
    // The fetch that begins the frame after the last one, which a machine left running makes by itself.
    speccy.cpu.step();
    assertReplaysTheSame(recorder, seen);
  }

  /** A session following the recorder catches up with the played machine and then waits for it, frame by frame. */
  @Test
  @Timeout(value = 10, unit = TimeUnit.MINUTES)
  void a_session_following_the_recorder_catches_up_and_waits_for_it() throws Exception {
    played = RzxSession.open(recording()).quiet();
    for (int frame = 0; frame < SKIPPED; frame++) played.playFrame();
    RzxRecorder recorder = new RzxRecorder(played.getSpeccy());
    for (int frame = 0; frame < 200; frame++) played.playFrame();
    RzxSession twin = RzxSession.follow(recorder).quiet();
    List<byte[]> seen = new ArrayList<>();
    int caughtUp = 0, matching = 0, compared = 0;
    for (int frame = 0; frame < RECORDED; frame++) {
      played.playFrame();
      seen.add(screenOf(played.getSpeccy()));
      while (twin.playFrame()) {
        // The twin's frames count from the recorder's start, 200 frames before this loop's.
        int at = twin.getPlayback().getFrameIndex() - 200;
        if (at >= 0 && at < seen.size()) {
          compared++;
          if (Arrays.equals(screenOf(twin.getSpeccy()), seen.get(at))) matching++;
        }
      }
      caughtUp++;
    }
    recorder.stop();
    System.out.printf("twin: played %d frames, compared %d, matching %d%n", twin.getPlayback().getFrameIndex(), compared, matching);
    assertEquals(RECORDED, caughtUp, "times the twin had nothing left to play");
    assertEquals(RECORDED - 1, compared, "twin frames held against the played machine's");
    assertEquals(compared, matching, "twin frames whose screen is the played machine's");
    assertEquals(RECORDED + 200 - 2, twin.getPlayback().getFrameIndex(), "frames the twin played: all but the recorder's first and the one it cannot touch");
    played.release();
    twin.release();
  }

  /**
   * Recorded on top of a recording being played, every frame keeps the fetches and port answers of
   * the frame it copies: what the player ran, the recorder counts. Game Over and Saboteur 2 take their
   * interrupt in IM 2 out of a HALT; skipped where the recording is not at hand.
   */
  @ParameterizedTest
  @ValueSource(strings = {
      "www.rzxarchive.co.uk/g/gameover.zip/game-over1.rzx",
      "www.rzxarchive.co.uk/s/saboteur2.zip/sabot2_8.rzx",
      "www.rzxarchive.co.uk/b/bruce.rzx",
      "www.rzxarchive.co.uk/a/avalon.rzx"})
  @Timeout(value = 10, unit = TimeUnit.MINUTES)
  void recorded_on_top_of_a_replay_every_frame_keeps_its_fetches_and_answers(String download) throws Exception {
    File original = new File(System.getenv("HOME"), ".oozx/downloads/" + download); // the tests run with a home of their own
    Assumptions.assumeTrue(original.isFile(), "not at hand: " + original);
    assertEachFrameKept(original, 0, 600);
  }

  @Test
  @Timeout(value = 10, unit = TimeUnit.MINUTES)
  void recorded_on_top_of_jet_set_willy_every_frame_keeps_its_fetches_and_answers() throws Exception {
    assertEachFrameKept(recording(), SKIPPED, 600);
  }

  /**
   * Without recordings from outside: Jet Set Willy runs with interrupts off, so it is turned into a
   * game that takes one every frame by setting IFF1. The player takes it with the line it raises
   * itself, not through the machine's interrupt, and its acknowledge is still nobody's fetch.
   * Only the fetches are held: the ROM's handler reads the keyboard, which the recording never did.
   */
  @Test
  @Timeout(value = 10, unit = TimeUnit.MINUTES)
  void a_replayed_frame_that_takes_its_interrupt_is_recorded_with_the_fetches_it_ran() throws Exception {
    played = RzxSession.open(recording()).quiet();
    for (int frame = 0; frame < SKIPPED; frame++) played.playFrame();
    played.getSpeccy().cpu.getOoz80().getState().setIff1(true);
    RzxRecorder recorder = new RzxRecorder(played.getSpeccy());
    for (int frame = 0; frame < 50; frame++) played.playFrame();
    var was = played.getRecording().getInputRecordingBlock().frames;
    var kept = recorder.recordedSoFar().getInputRecordingBlock().frames;
    played.release();
    StringBuilder differing = new StringBuilder();
    for (int at = 0; at < kept.size(); at++)
      if (was.get(SKIPPED + 1 + at).fetchCounter != kept.get(at).fetchCounter)
        differing.append(String.format(" [%d: %d/%d]", SKIPPED + 1 + at, was.get(SKIPPED + 1 + at).fetchCounter, kept.get(at).fetchCounter));
    assertEquals("", differing.toString(), "frames whose fetches the recorder counted otherwise");
  }

  /**
   * The recording begins where the played machine was: replayed, each frame begins at the address
   * and stack the played machine began it at. A recording started while a player drives the machine
   * begins on the step that takes the frame's interrupt; started before it, the copy ran its first
   * frame without the handler and read every port of the frame in the wrong place.
   */
  @Test
  @Timeout(value = 10, unit = TimeUnit.MINUTES)
  void a_recording_begun_on_a_replayed_interrupt_replays_from_the_same_place() throws Exception {
    played = RzxSession.open(recording()).quiet();
    for (int frame = 0; frame < SKIPPED; frame++) played.playFrame();
    played.getSpeccy().cpu.getOoz80().getState().setIff1(true);
    RzxRecorder recorder = new RzxRecorder(played.getSpeccy());
    List<String> seen = placesAsEachFrameBegins(played.getSpeccy());
    for (int frame = 0; frame < 50; frame++) played.playFrame();
    recorder.stop();
    played.release();
    Path copy = Files.createTempFile("recorded", ".rzx");
    copy.toFile().deleteOnExit();
    recorder.writeTo(copy);
    RzxSession replayed = RzxSession.open(copy.toFile()).quiet();
    List<String> replay = placesAsEachFrameBegins(replayed.getSpeccy());
    while (replayed.playFrame()) ;
    replayed.release();
    // The recorder's frames begin one after the played machine's first, as the screens do above. The
    // first of them is left out: the copy begins it inside the handler, the played machine just before.
    // Left out of the copy: the frame the recorder started in, and the last, which it never closed.
    assertEquals(seen.size() - 2, replay.size(), "frames the copy begins");
    assertEquals(seen.subList(2, seen.size() - 1), replay.subList(1, replay.size()), "where each frame begins, played and replayed");
  }

  /** The program counter and stack pointer as each frame begins, cut where a recorder cuts its frames. */
  private static List<String> placesAsEachFrameBegins(Speccy speccy) {
    List<String> places = new ArrayList<>();
    long[] frameSeen = {-1};
    var state = speccy.cpu.getOoz80().getState();
    speccy.cpu.beforeFetch().watch(0x0000, 0xffff, pc -> {
      long now = speccy.machine.current.frameCount();
      if (now == frameSeen[0]) return;
      frameSeen[0] = now;
      places.add(String.format("%04X/%04X", pc, state.getRegisterSP().read()));
    });
    return places;
  }

  /** Plays {@code skipped} frames, records the next {@code count} and holds each recorded frame against the original one it copies. */
  private void assertEachFrameKept(File original, int skipped, int count) throws Exception {
    played = RzxSession.open(original).quiet();
    for (int frame = 0; frame < skipped; frame++) played.playFrame();
    RzxRecorder recorder = new RzxRecorder(played.getSpeccy());
    for (int frame = 0; frame < count && played.playFrame(); frame++) ;
    List<InputRecordingBlock.Frame> was = played.getRecording().getInputRecordingBlock().frames;
    List<InputRecordingBlock.Frame> kept = recorder.recordedSoFar().getInputRecordingBlock().frames;
    played.release();
    // The recorder starts at the first frame that begins after it was made: the one after the skipped ones.
    int first = skipped + 1, fetches = 0, answers = 0;
    StringBuilder differing = new StringBuilder();
    for (int at = 0; at < kept.size(); at++) {
      var a = was.get(first + at);
      var b = kept.get(at);
      boolean f = a.fetchCounter == b.fetchCounter, v = Arrays.equals(a.returnValues, b.returnValues);
      if (f) fetches++;
      if (v) answers++;
      if ((!f || !v) && differing.length() < 400)
        differing.append(String.format(" [%d: fetches %d/%d, reads %d/%d]", first + at, a.fetchCounter, b.fetchCounter, a.returnValues.length, b.returnValues.length));
    }
    assertEquals(count - 1, kept.size(), "frames kept");
    assertEquals(kept.size() + "/" + kept.size(), fetches + "/" + answers, "frames with the original's fetches/answers:" + differing);
  }

  /** Stops the recorder, plays its recording on another machine and holds the screens of every frame it begins against the ones seen. */
  private static void assertReplaysTheSame(RzxRecorder recorder, List<byte[]> seen) throws Exception {
    recorder.stop();
    Path copy = Files.createTempFile("recorded", ".rzx");
    copy.toFile().deleteOnExit();
    recorder.writeTo(copy);
    int kept = recorder.frames();
    RzxSession replayed = RzxSession.open(copy.toFile()).quiet();
    List<byte[]> replay = screensAsEachFrameBegins(replayed.getSpeccy());
    int frames = 0;
    while (replayed.playFrame()) frames++;
    int[] matching = new int[3], firstDiffering = {-1, -1, -1};
    for (int offset = 0; offset < 3; offset++) {
      for (int at = 0; at + offset < seen.size() && at < replay.size(); at++) {
        if (Arrays.equals(replay.get(at), seen.get(at + offset))) matching[offset]++;
        else if (firstDiffering[offset] < 0) firstDiffering[offset] = at;
      }
    }
    System.out.printf("recorded %d frames, the copy played %d and began %d; screens matching at offset 0: %d (first differing %d), offset 1: %d (first %d), offset 2: %d (first %d)%n",
        kept, frames, replay.size(), matching[0], firstDiffering[0], matching[1], firstDiffering[1], matching[2], firstDiffering[2]);
    assertEquals(RECORDED - 1, kept, "frames kept: all but the one the recorder started in");
    assertEquals(kept - 1, frames, "frames the copy plays");
    assertEquals(replay.size(), Math.max(matching[0], Math.max(matching[1], matching[2])), "frames the copy begins with the screen the played machine had");
    replayed.release();
  }

  /** The screen as each frame begins: at the first fetch after the machine counted a frame, which is where a recorder cuts its frames. */
  private static List<byte[]> screensAsEachFrameBegins(Speccy speccy) {
    List<byte[]> screens = new ArrayList<>();
    long[] frameSeen = {-1};
    speccy.cpu.beforeFetch().watch(0x0000, 0xffff, pc -> {
      long now = speccy.machine.current.frameCount();
      if (now == frameSeen[0]) return;
      frameSeen[0] = now;
      screens.add(screenOf(speccy));
    });
    return screens;
  }

  private static byte[] screenOf(Speccy speccy) {
    byte[] screen = new byte[6912];
    for (int offset = 0; offset < screen.length; offset++) screen[offset] = (byte) speccy.memory.peek(0x4000 + offset);
    return screen;
  }
}
