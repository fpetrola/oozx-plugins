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

import com.fpetrola.emulation.helpers.snapshots.SnapshotLoader;
import com.fpetrola.emulation.helpers.snapshots.SpectrumState;
import com.fpetrola.oozx.speccy.modules.snapshot.Snapshots;
import com.fpetrola.oozx.Speccy;
import com.fpetrola.oozx.games.Shelf;
import com.fpetrola.oozx.games.TheGame;
import com.fpetrola.oozx.speccy.peripherals.FilesOfItsOwn;
import com.fpetrola.oozx.speccy.modules.z80.SpectrumZ80Clock;
import com.fpetrola.oozx.speccy.modules.z80.PeripheralIO;
import com.fpetrola.oozx.speccy.modules.sound.SilentSoundDevice;
import com.fpetrola.oozx.speccy.modules.sound.SoundCard;
import com.fpetrola.z80.cpu.IO;
import com.fpetrola.z80.ide.rzx.RzxFile;
import com.fpetrola.z80.ide.rzx.RzxParser;
import com.fpetrola.z80.ide.rzx.SnapshotBlock;
import com.fpetrola.z80.minizx.RZXPlayerIO;
import com.fpetrola.z80.minizx.RzxPlayback;
import com.google.inject.AbstractModule;
import com.google.inject.Inject;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.UUID;

/**
 * A machine set up to replay a recording: its ports read from the recording rather than from the
 * hardware, and it starts from the state the recording was made at.
 * <p>
 * The ports are replaced by overriding the binding of {@link IO}, which is why the machine itself
 * needs no say in it. The recording carries the machine's state at the moment recording began, as
 * a snapshot the parser hands over already expanded, so it is written out and loaded the same way
 * any snapshot is.
 * <p>
 * The replacement is a switch rather than a substitution: {@link #release()} puts the real ports
 * back, and from then on the machine is an ordinary one that reads its keyboard, carrying whatever
 * state the recording left it in. That is the point of playing a recording in a window like any
 * other emulator's - stop watching at an interesting moment and take over.
 */
public class RzxSession {

  private final RzxFile recording;
  private final Speccy speccy;
  private final SwitchableIO ports;
  /** Replaced by {@link #rewind()}: a driver counts from where it started and cannot go back. */
  private volatile RzxPlayback playback;
  /** The recording's own starting state, written out once and read again to go back to it. */
  private Path snapshot;
  /**
   * The game whose files the devices are told of (its colours, for one): the one the recording was opened as, or
   * whatever someone chose; none for a recording still being made.
   */
  private TheGame game;

  private RzxSession(RzxFile recording, Speccy speccy, RzxPlayback playback, SwitchableIO ports) {
    this.recording = recording;
    this.speccy = speccy;
    this.playback = playback;
    // A change of processor brings a state of its own, and the playback moves over to it from
    // the same place in the recording. Making a new playback instead set the player back to the
    // recording's first frame, while the machine stayed wherever it was.
    speccy.processors.onChanged(() -> this.playback.movesTo(speccy.cpu.getOoz80()));
    this.ports = ports;
  }

  /** A driver for this recording over this machine: it steps the machine, and ends the machine's frames where the recording ends its own. */
  private static RzxPlayback playbackOf(Speccy speccy, RZXPlayerIO player, RzxFile recording) {
    return new RzxPlayback(speccy.cpu.getOoz80(), player, recording,
        length -> speccy.machine.current.frameEnded(length), fetches -> speccy.cpu.getOoz80().runFetches(fetches, speccy.cpu::step));
  }

  /**
   * The machine's ports, which start out reading the recording and can be handed back to the
   * hardware. Nothing else is switched: the machine goes on from wherever the recording left it.
   */
  private static class SwitchableIO implements IO {
    /** Replaced on a rewind: a player holds its place in the recording and does not seek. */
    private volatile RZXPlayerIO player;
    @Inject
    private volatile PeripheralIO hardware;
    private volatile boolean replaying = true;

    SwitchableIO(RZXPlayerIO player) {
      this.player = player;
    }

    /**
     * Only the reads come from the recording. What the machine WRITES still has to reach the
     * hardware: the border, the speaker and anything else a port drives are the machine doing
     * its job, not input being replayed. Sending writes to the player instead left the replay
     * silent and the border dead, since the ULA never saw an out at all.
     */
    public int in(int port) {
      return replaying ? player.in(port) : hardware.in(port);
    }

    public void out(int port, int value) {
      player.out(port, value); // it tracks the last value written to 0xFE
      hardware.out(port, value);
    }

  }

  /** No picture to paint and no sound to pace the frames: for a session nobody watches, which goes as fast as it can. */
  public RzxSession quiet() {
    speccy.picture.active = false;
    speccy.sound.output.enabled = false;
    speccy.sound.setCard(new SilentSoundDevice());
    return this;
  }

  /**
   * Tells the listener of every port the game reads and what the recording answered. The player that
   * does the answering is replaced on a {@link #rewind()}, and whoever listens asks again then.
   */
  public void hearingPortReads(com.fpetrola.z80.minizx.emulation.OutListener listener) {
    ports.player.addInListener(listener);
  }

  /** The model the recording was made on, which is the one the machine became to replay it. */
  public String getMachineName() {
    return speccy.machine.current.getName();
  }

  /**
   * Whether a path names a recording, and so is this class's to open rather than a machine's to
   * load. Asked wherever someone picks a file: a recording brings its own machine, so handing one
   * to a machine that is already built gets it read as a snapshot, which it is not.
   */
  public static boolean isRecording(String path) {
    return path != null && path.toLowerCase().endsWith(".rzx");
  }

  public static RzxSession open(File file) {
    return open(Shelf.create().of(file.getAbsolutePath()), file);
  }

  /** The recording of a game, which is what the devices are told of. */
  public static RzxSession open(TheGame game, File file) {
    return of(read(file), game, file, false);
  }

  /**
   * The recording on a machine with nothing of the game's own: no device is told where its snapshot came from, so none
   * brings colours or a processor of its own. For whoever replays it only for its memory and the keys it read, which the
   * machine's own processor gives as well and many times faster than nine in step.
   */
  public static RzxSession openWithoutItsFiles(File file) {
    return of(read(file), null, file, true);
  }

  private static RzxFile read(File file) {
    RzxFile recording = new RzxParser().parseFile(file.getAbsolutePath());
    if (recording == null) {
      throw new IllegalArgumentException(file.getName() + " is not a recording this can read");
    }
    return recording;
  }

  /** Whether the starting state is loaded without telling anyone where it came from. */
  private boolean withoutItsFiles;

  /**
   * A session on a recording still being made: it plays the frames there are and says there is
   * nothing to play, rather than that it has finished, when it has caught up with the recorder.
   * It never touches the card of sound: it is made while the game is played, and waiting for a card stops the game.
   */
  public static RzxSession follow(RzxRecorder recorder) {
    RzxSession session = of(recorder.recording(), null, null, false, new SilentSoundDevice());
    session.following = recorder;
    return session;
  }

  private RzxRecorder following;

  private static RzxSession of(RzxFile recording, TheGame game, File recordedFile, boolean withoutItsFiles) {
    return of(recording, game, recordedFile, withoutItsFiles, null);
  }

  /** @param card what it is heard through from the start, null for the machine's own */
  private static RzxSession of(RzxFile recording, TheGame game, File recordedFile, boolean withoutItsFiles, SoundCard card) {
    // Found before a machine is built for it: a snapshot that is missing is the whole answer.
    Path start = snapshotFileOf(recording, recordedFile);
    RZXPlayerIO player = new RZXPlayerIO();
    SwitchableIO ports = new SwitchableIO(player);
    // Made the way every machine is made, with the ports overridden: made from the bare module
    // instead, it skipped the settings, and the sound stayed switched off - a replay was silent.
    Speccy speccy = Speccy.create(new SpectrumZ80Clock(), new AbstractModule() {
      @Override
      protected void configure() {
        bind(IO.class).toInstance(ports);
        // The hardware ports go in here, BEFORE the snapshot, because loading one WRITES: it puts
        // back the paging the snapshot was saved under by sending it through the machine's own
        // port. Set afterwards, that write went to a null and was dropped without a word - the
        // machine kept bank 0 and the 128K ROM, and Bad Demo took its interrupt into the 128K
        // editor's handler.
        requestInjection(ports);
      }
    });
    // Before init, because that is when the sound works out how big a frame of audio is: at the
    // speed that ships it comes to three samples a frame instead of the eight hundred odd a real
    // one has, and a replay is heard through that. Changing speed from there rebuilds it.
    speccy.speed.emulation = com.fpetrola.oozx.speccy.modules.timer.Speed.REAL_TIME;
    if (card != null) speccy.sound.setCard(card);
    speccy.init();
    RzxSession session = new RzxSession(recording, speccy, playbackOf(speccy, player, recording), ports);
    session.snapshot = start;
    session.game = game;
    session.withoutItsFiles = withoutItsFiles;
    session.loadTheStart();
    return session;
  }

  /**
   * Back to the recording's first frame, on the machine that is already running it.
   * <p>
   * Starting a recording over used to mean building the whole thing again - a new machine, and
   * so a new window for it, because a window is tied to the machine it shows. Pressing Stop
   * therefore threw away the window you were watching and put another in its place. Nothing
   * about going back to the beginning needs that: the recording carries the state it began
   * from, and putting that state back into this machine is what starting over means.
   * <p>
   * What has to be new is the pair that keeps a place: a player holds its position in the
   * recording and a driver counts fetches from where it started, and neither seeks backwards.
   * They are made again over the same machine.
   * <p>
   * The ports go back to reading the recording, so this also undoes a Take Over - which is the
   * other thing someone means by Stop.
   */
  public synchronized void rewind() {
    RZXPlayerIO player = new RZXPlayerIO();
    ports.player = player;
    ports.replaying = true;
    finished = false;
    loadTheStart();
    playback = playbackOf(speccy, player, recording);
  }

  /** The recording's starting state, and then the game's own files from where they are. */
  private void loadTheStart() {
    if (withoutItsFiles) {
      // Read by the machine's own loader only: the formats plugged in (an .szx, for one) are not asked here, since
      // loading through them tells whoever keeps files beside a snapshot where it came from, which is what this avoids.
      SpectrumState state = SnapshotLoader.readSnapshot(snapshot.toAbsolutePath().toString());
      if (state == null) throw new IllegalArgumentException("snapshot not readable without its files: " + snapshot.getFileName());
      Snapshots.of(speccy).load(state);
      return;
    }
    Snapshots.of(speccy).load(snapshot.toAbsolutePath().toString());
    if (game == null) return;
    FilesOfItsOwn files = speccy.peripheralRegistry.anyThatIs(FilesOfItsOwn.class);
    if (files != null) files.beside(game);
  }

  /**
   * The game's own files are beside this one instead, for a recording not named like its game.
   * Back to the first frame: what they bring may change the processor, and that has to happen
   * where the recording starts.
   */
  public synchronized boolean besideOf(String url) {
    TheGame before = game;
    game = Shelf.create().of(url);
    try {
      rewind();
    } catch (RuntimeException notTaken) {
      game = before;
      rewind();
      throw notTaken;
    }
    FilesOfItsOwn files = speccy.peripheralRegistry.anyThatIs(FilesOfItsOwn.class);
    return files != null && !files.files().isEmpty();
  }

  /** How long a frame is on the machine currently selected. */
  private static int framesTStatesOf(Speccy speccy) {
    return speccy.machine.current.getTimings().tstatesPerFrame();
  }

  /** What the player throws when the recording has no more frames to give. */
  private static final String END_OF_RECORDING = "rzx finished";

  private volatile boolean finished;

  /** True once the recording has been played to its end. */
  public boolean isFinished() {
    return finished || playback.isFinished();
  }

  /**
   * Plays one frame of the recording and shows it.
   * <p>
   * Driving the processor means the machine's own loop never runs, and that loop is what asks the
   * machine to present a frame - sound, speed, picture - so it is asked here. Without it a replay
   * is silent, which is not the emulator being quiet - it is nobody telling it a frame went by.
   * <p>
   * Once per recorded frame, because a recorded frame is now a frame of the machine: the driver
   * ends the machine's frame where the recording ended its own, so there is one picture and one
   * frame of sound for each, with the beeper's changes all inside it.
   *
   * @return false at the end of the recording
   */
  public synchronized boolean playFrame() {
    // The player looks for the next frame as it closes this one, so both have to be there.
    if (following != null && !following.hasFrame(playback.getFrameIndex() + 1)) return false;
    // This is how a machine driven by a recording advances, so it is where what was deferred
    // gets done - the ordinary loop does it at the end of doOpcodes, which never runs here.
    speccy.loop.applyWhatWasDeferred();
    try {
      if (!playback.playFrame()) {
        return false;
      }
    } catch (RuntimeException e) {
      // THE END OF A RECORDING ARRIVES AS AN EXCEPTION, deliberately: the player throws it from
      // the one place that can tell the tail apart from a frame that merely ran out of values,
      // and runners outside this use it as their stop signal. What it is not is a failure, and
      // letting it out of here was: it left the window's thread and took the thread with it, so
      // a recording shorter than the session sat frozen with nothing said. Three of fourteen
      // sampled from the archive end this way - they are 1885, 8259 and 13449 frames long.
      if (!END_OF_RECORDING.equals(e.getMessage())) {
        throw e;
      }
      finished = true;
      return false;
    }
    speccy.machine.current.presentFrame();
    return true;
  }

  /**
   * Hands the ports back to the hardware: the machine carries on as an ordinary emulator.
   * <p>
   * The event queue has to be restarted along with them. While a recording plays, the machine's
   * loop never runs and so nothing services its events, which pile up overdue - the frame event
   * among them, and that one raises the interrupt. Handing the machine back without clearing them
   * runs every overdue event at once: the game races through whatever it had left and stops.
   */
  public void release() {
    if (isReleased()) {
      return;
    }
    speccy.scheduler.clear();
    speccy.zxClock.setTStates(0);
    // The timer's event as well as the frame's, in that order, the way selecting a machine does it.
    speccy.timer.addEvent();
    speccy.scheduler.schedule(speccy.machine.current.endOfFrame(), framesTStatesOf(speccy));
    ports.replaying = false;
  }

  public boolean isReleased() {
    return !ports.replaying;
  }

  /**
   * The state the recording starts from, on disk. It is loaded through the ordinary snapshot
   * path rather than decoded here: the format reader deliberately knows nothing about snapshots.
   * One carried inside is taken out to a place named by its content, the same however often it is asked.
   */
  public static Path snapshotFileOf(RzxFile recording, File recordedFile) {
    SnapshotBlock block = recording.getSnapshotBlock();
    if (block == null || block.getSnapshotData() == null)
      throw new IllegalArgumentException((recordedFile == null ? "the recording" : recordedFile.getName())
          + " carries no snapshot, so there is no state to start it from");
    if (block.isExternalData())
      return SnapshotBeside.of(block, recordedFile);
    String extension = block.getSnapshotExtension();
    String name = (recordedFile == null ? "recording" : recordedFile.getName().replaceFirst("\\.[^.]*$", ""))
        + "." + (extension != null && extension.matches("\\w+") ? extension : "z80");
    Path file = Path.of(System.getProperty("java.io.tmpdir"), "oozx-recording-starts-" + System.getProperty("user.name")).resolve(UUID.nameUUIDFromBytes(block.getSnapshotData()).toString()).resolve(name);
    try {
      if (!Files.exists(file) || !Arrays.equals(Files.readAllBytes(file), block.getSnapshotData())) {
        Path partial = Files.createTempFile(Files.createDirectories(file.getParent()), "partial", null);
        Files.move(Files.write(partial, block.getSnapshotData()), file, StandardCopyOption.ATOMIC_MOVE);
      }
      return file;
    } catch (IOException e) {
      throw new UncheckedIOException("could not write the recording's snapshot", e);
    }
  }

  public Speccy getSpeccy() {
    return speccy;
  }

  public RzxPlayback getPlayback() {
    return playback;
  }

  public RzxFile getRecording() {
    return recording;
  }
}
