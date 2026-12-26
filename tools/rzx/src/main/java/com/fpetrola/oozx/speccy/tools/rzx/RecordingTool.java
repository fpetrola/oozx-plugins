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

package com.fpetrola.oozx.speccy.tools.rzx;

import com.fpetrola.emulation.helpers.snapshots.SnapshotException;
import com.fpetrola.oozx.Speccy;
import com.fpetrola.oozx.games.GameData;
import com.fpetrola.oozx.games.TheGame;
import com.fpetrola.oozx.rzx.RzxRecorder;
import com.fpetrola.oozx.speccy.devices.Desk;
import com.fpetrola.oozx.speccy.devices.EmulatorWindow;
import com.fpetrola.oozx.speccy.devices.MachineTool;
import com.fpetrola.oozx.speccy.devices.Session;
import com.fpetrola.oozx.speccy.machine.SpectrumMachine;
import com.fpetrola.oozx.speccy.modules.machine.MachineChangeListener;
import com.fpetrola.oozx.speccy.modules.snapshot.Snapshots;
import dev.crystal.plugins.api.Offers;
import dev.plugdesk.app.Plugins;
import dev.plugdesk.desk.Widgets;

import javax.swing.AbstractButton;
import javax.swing.JPopupMenu;
import javax.swing.JToggleButton;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.Component;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** What is played on a machine, recorded: a take kept with its game, with the machine as it was when it was cut. */
@Offers(value = "Controls/Record", description = "On a machine's bar: records what you play, and goes on from where the last recording of that game ended", icon = "movie")
public class RecordingTool implements MachineTool {

  private static final DateTimeFormatter TAKE = DateTimeFormatter.ofPattern("'take-'yyyy-MM-dd_HH-mm-ss-SSS");

  /** A machine's button, pressed while it records, and what is recording it. */
  private static final class Take extends JToggleButton.ToggleButtonModel {
    private volatile RzxRecorder recorder;
    private boolean listening;
    private volatile CompletableFuture<Void> written = CompletableFuture.completedFuture(null);

    /** A window's takes are written one after another. */
    private synchronized void after(Work work) {
      written = then(written, work);
    }
  }

  private interface Work {
    void run() throws IOException;
  }

  private final BiConsumer<Component, Consumer<File>> askWhere;
  private final Map<EmulatorWindow, Take> takes = new HashMap<>();

  public RecordingTool() {
    this((over, chosen) -> Widgets.saveFile(over, "Save the recording",
        new FileNameExtensionFilter("Recordings (*.rzx)", "rzx"), "recording.rzx", chosen));
  }

  public RecordingTool(BiConsumer<Component, Consumer<File>> askWhere) {
    this.askWhere = askWhere;
  }

  public javax.swing.Icon icon() {
    return Widgets.icon(RecordingTool.class.getResource("/icons/record.svg"), Widgets.TOOLBAR_ICON_SIZE);
  }

  public String tooltip() {
    return "Record";
  }

  public int place() {
    return 81;
  }

  public void use(EmulatorWindow window) {
    if (take(window).recorder == null) record(window);
    else stop(window);
  }

  public AbstractButton button(EmulatorWindow window) {
    JPopupMenu menu = new JPopupMenu();
    menu.add("Continue from the end").addActionListener(chosen ->
        Desk.theOne().gameOn(window).ifPresent(game -> continueFromTheEnd(window, game)));
    JToggleButton button = new JToggleButton(icon()) {
      @Override
      public JPopupMenu getComponentPopupMenu() {
        return Desk.theOne().gameOn(window).isPresent() ? menu : null;
      }
    };
    button.setModel(take(window));
    button.setFocusable(false);
    button.setToolTipText(tooltip());
    button.addActionListener(clicked -> use(window));
    return button;
  }

  /** Told while the machine is whole; a take still running is cut and kept before this returns. */
  public void closed(EmulatorWindow window) {
    stop(window);
    takes.remove(window).written.join(); // the desk leaving ends the program right after telling its tools
  }

  private Take take(EmulatorWindow window) {
    return takes.computeIfAbsent(window, any -> new Take());
  }

  private void record(EmulatorWindow window) {
    Speccy speccy = window.machine();
    Take take = take(window);
    boolean running = onItsThread(speccy, () -> {
      listen(take, window);
      // Started from the machine as the sessions write it, so that what is plugged into it is there to play it back.
      take.recorder = session().map(session -> new RzxRecorder(speccy, session.extension(), () ->
              machineOn(session, window, "Nothing is being recorded: ").orElseGet(() -> {
                take.recorder = null;
                SwingUtilities.invokeLater(() -> take.setSelected(false));
                return new byte[0];
              })))
          .orElseGet(() -> new RzxRecorder(speccy));
      return true;
    }).isPresent();
    take.setSelected(running);
    if (!running) say("The machine is not running: nothing is being recorded");
  }

  /** Once for each window: a machine does not let go of who listens to it. */
  private void listen(Take take, EmulatorWindow window) {
    if (take.listening) return;
    take.listening = true;
    window.machine().machine.addMachineChangeListener(new MachineChangeListener() {
      public void machineChanged(SpectrumMachine to) {
      }

      /** A recording holds what is typed, not what is done to the machine: it ends here. */
      public void aboutToChange() {
        if (take.recorder == null) return;
        SwingUtilities.invokeLater(cut(take, window, true));
        say("The recording was cut here: the machine was reset or changed");
      }
    });
  }

  private void stop(EmulatorWindow window) {
    Take take = take(window);
    if (take.recorder == null) return;
    onItsThread(window.machine(), () -> cut(take, window, true)).orElseGet(() -> cut(take, window, false)).run();
  }

  /** Ends the take with the machine as it is now, if that is in hand; what is left to do is for the screen's thread. */
  private Runnable cut(Take take, EmulatorWindow window, boolean inHand) {
    RzxRecorder recorder = take.recorder;
    if (recorder == null) return () -> { };
    Speccy speccy = window.machine();
    if (inHand) recorder.stop();
    else {
      speccy.loop.later(recorder::stop);
      say("The machine is not running: this recording cannot be continued later");
    }
    Optional<TheGame> game = Desk.theOne().gameOn(window);
    CompletableFuture<Optional<byte[]>> end = new CompletableFuture<>();
    String name = LocalDateTime.now().format(TAKE);
    if (recorder.started()) game.ifPresent(of -> take.after(() -> {
      Map<String, byte[]> set = new HashMap<>(Map.of("rzx", bytesOf(recorder)));
      end.join().ifPresent(machine -> set.put("szx", machine));
      of.keep("rzx", name, set);
    }));
    // Only now: whoever finds nothing recording finds the take already waiting to be written.
    take.recorder = null;
    try {
      // Ended, the machine has nothing plugged in any more: what it would write is not where the take ended.
      end.complete(inHand && game.isPresent() && speccy.isAlive()
          ? session().flatMap(session -> machineOn(session, window, "This recording cannot be continued later: "))
          : Optional.empty());
    } finally {
      end.complete(Optional.empty());
    }
    return () -> {
      take.setSelected(take.recorder != null);
      if (!recorder.started()) say("Nothing was recorded");
      else if (game.isEmpty())
        askWhere.accept(window.picture(), file -> take.after(() -> recorder.writeTo(file.toPath())));
    };
  }

  private static Optional<Session> session() {
    return Plugins.found(Session.class).stream().findFirst();
  }

  private static Optional<byte[]> machineOn(Session session, EmulatorWindow window, String otherwise) {
    try {
      return Optional.of(session.write(window));
    } catch (SnapshotException | RuntimeException cannot) {
      say(otherwise + Widgets.reason(cannot));
      return Optional.empty();
    }
  }

  private void continueFromTheEnd(EmulatorWindow window, TheGame game) {
    stop(window);
    CompletableFuture<?> takesWritten = CompletableFuture.allOf(takes.values().stream().map(take -> take.written).toArray(CompletableFuture[]::new));
    then(takesWritten, () -> {
      Optional<byte[]> end = game.dataOf("rzx").stream().filter(data -> data.name().startsWith("take-") && data.with("szx").isPresent())
          .max(Comparator.comparing(GameData::name)).flatMap(take -> take.with("szx"));
      if (end.isEmpty()) {
        say("There is no recording of yours of this game to continue from");
        return;
      }
      Path file = Files.write(Files.createTempFile("take", ".szx"), end.get());
      SwingUtilities.invokeLater(() -> goOnFrom(window, file));
    });
  }

  private void goOnFrom(EmulatorWindow window, Path end) {
    try {
      if (!takes.containsKey(window)) return;
      stop(window);
      Speccy speccy = window.machine();
      // Running, so that its own thread is what loads: what a file says about the pause cannot set it off half loaded.
      if (speccy.loop.isPaused()) speccy.control.resumeEmulation();
      Optional<Boolean> loaded = onItsThread(speccy, () -> {
        Snapshots.of(speccy).load(end.toString());
        speccy.loop.setPaused(false);
        return true;
      });
      if (loaded.isPresent()) record(window);
      else say("The machine is not running: it cannot go on from the recording");
    } catch (RuntimeException failed) {
      say("The recording cannot be continued: " + Widgets.reason(failed));
    } finally {
      end.toFile().delete();
    }
  }

  /**
   * Done by the machine's own thread, between instructions; here only when nothing is running it, paused or ended.
   * Empty, and never done, when it is neither and does not come to it: a recording standing still.
   */
  private static <T> Optional<T> onItsThread(Speccy speccy, Callable<T> work) {
    FutureTask<T> task = new FutureTask<>(work);
    AtomicBoolean taken = new AtomicBoolean();
    Runnable once = () -> {
      if (taken.compareAndSet(false, true)) task.run();
    };
    if (speccy.loop.isPaused() || !speccy.isAlive()) once.run();
    else speccy.loop.later(once);
    try {
      try {
        return Optional.of(task.get(5, TimeUnit.SECONDS));
      } catch (TimeoutException slow) {
        return taken.compareAndSet(false, true) ? Optional.empty() : Optional.of(task.get());
      }
    } catch (InterruptedException | ExecutionException failed) {
      throw new IllegalStateException(failed);
    }
  }

  /** Off the screen's thread. */
  private static CompletableFuture<Void> then(CompletableFuture<?> before, Work work) {
    return before.thenRunAsync(() -> {
      try {
        work.run();
      } catch (IOException | RuntimeException failed) {
        say("The recording: " + Widgets.reason(failed));
      }
    }, task -> new Thread(task, "rzx-take").start());
  }

  private static byte[] bytesOf(RzxRecorder recorder) throws IOException {
    Path file = Files.createTempFile("take", ".rzx");
    try {
      recorder.writeTo(file);
      return Files.readAllBytes(file);
    } finally {
      Files.delete(file);
    }
  }

  private static void say(String text) {
    SwingUtilities.invokeLater(() -> Desk.theOne().say(text));
  }
}
