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

package com.fpetrola.oozx.speccy.tools.cassette;

import com.fpetrola.oozx.speccy.windows.MachineWindow;
import com.fpetrola.oozx.Speccy;
import com.fpetrola.oozx.games.GameData;
import com.fpetrola.oozx.games.TheGame;
import com.fpetrola.oozx.speccy.devices.Desk;
import com.fpetrola.oozx.speccy.devices.EmulatorWindow;
import com.fpetrola.oozx.speccy.modules.sound.SilentSoundDevice;
import com.fpetrola.oozx.speccy.modules.sound.SoundCard;
import com.fpetrola.oozx.speccy.modules.tape.Tape;
import com.fpetrola.oozx.speccy.modules.z80.SpectrumZ80Clock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JInternalFrame;
import javax.swing.JMenuItem;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The other tapes the game of this machine brought, offered beside the button that opens one. */
class TheOtherTapesOfTheGameTest {

  @TempDir
  Path folder;

  private final Map<JInternalFrame, TheGame> games = new ConcurrentHashMap<>();
  private final List<String> askedOnTheScreenThread = new CopyOnWriteArrayList<>();
  private final List<String> asked = new CopyOnWriteArrayList<>();
  private final List<CassetteFrame> windows = new ArrayList<>();

  {
    Desk.isRunBy(new Desk() {
      public Optional<TheGame> gameOn(MachineWindow machine) {
        return Optional.ofNullable(games.get((JInternalFrame) machine));
      }
    });
  }

  @AfterEach
  void theDeskAndTheWindowsGo() throws Exception {
    SwingUtilities.invokeAndWait(() -> windows.forEach(JInternalFrame::dispose));
    Desk.isRunBy(null);
  }

  @Test
  void offeredWithTwoTapesAndNotWithOnlyTheOneInIt() throws Exception {
    File a = tape("a.tap", 1), b = tape("b.tap", 2);
    CassetteFrame two = cassetteOn(machineOf(aGame(a, b)), a);
    CassetteFrame one = cassetteOn(machineOf(aGame(a)), a);

    await(() -> offered(two));
    Thread.sleep(300);

    assertEquals(List.of("a.tap", "b.tap"), namesIn(two));
    assertFalse(offered(one), "there is nothing that is not already in it");
  }

  @Test
  void theOneTapeOfTheGameIsOfferedWhileItIsNotTheOneInIt() throws Exception {
    CassetteFrame window = cassetteOn(machineOf(aGame(tape("a.tap", 1))), tape("own.tap", 3));

    await(() -> offered(window));
  }

  @Test
  void choosingOneLoadsItByItsPath() throws Exception {
    File a = tape("a.tap", 1), b = tape("b.tap", 2);
    JInternalFrame machine = machineOf(aGame(a, b));
    CassetteFrame window = cassetteOn(machine, a);
    await(() -> offered(window));

    SwingUtilities.invokeAndWait(() -> {
      ((JMenuItem) button(window).menu().getComponent(1)).doClick();
      buttonNamed(window, "Play the tape").doClick();
    });

    assertEquals(b, Tape.of(((EmulatorWindow) machine).machine()).getTapeFilename());
  }

  @Test
  void theSameContentIsOfferedOnce() throws Exception {
    File a = tape("a.tap", 1);
    CassetteFrame window = cassetteOn(machineOf(aGame(a, tape("copy of a.tap", 1), tape("b.tap", 2))), a);

    await(() -> offered(window));

    assertEquals(List.of("a.tap", "b.tap"), namesIn(window));
  }

  @Test
  void clippedOnBeforeTheGameIsKnownItAppearsAfterwards() throws Exception {
    File a = tape("a.tap", 1), b = tape("b.tap", 2);
    JInternalFrame machine = machine();
    CassetteFrame window = cassetteOn(machine, a);
    Thread.sleep(300);
    assertFalse(offered(window));

    games.put(machine, aGame(a, b));

    await(() -> offered(window));
  }

  @Test
  void onAnotherMachineItOffersWhatThatOnesGameBrought() throws Exception {
    File a = tape("a.tap", 1), b = tape("b.tap", 2), c = tape("c.tap", 3);
    CassetteFrame window = cassetteOn(machineOf(aGame(a, b)), a);
    await(() -> offered(window));
    JInternalFrame other = machineOf(aGame(a, c));

    SwingUtilities.invokeAndWait(() -> window.setMachineWindow(other));
    await(() -> offered(window) && namesIn(window).contains("c.tap"));
    assertEquals(List.of("a.tap", "c.tap"), namesIn(window));

    SwingUtilities.invokeAndWait(() -> window.setMachineWindow(null));
    await(() -> !offered(window));
  }

  @Test
  void theGameIsAskedOnceAndNeverOnTheScreenThread() throws Exception {
    File a = tape("a.tap", 1), b = tape("b.tap", 2);
    CassetteFrame window = cassetteOn(machineOf(aGame(a, b)), a);
    await(() -> offered(window));

    Thread.sleep(500);

    assertEquals(List.of(), askedOnTheScreenThread);
    assertEquals(asked.stream().distinct().toList(), asked, "asked again on a refresh");
    assertTrue(asked.containsAll(List.of("tap", "tzx", "csw", "pzx")), asked::toString);
  }

  private static void await(BooleanSupplier condition) throws Exception {
    boolean[] met = {false};
    for (int i = 0; i < 100 && !met[0]; i++) {
      Thread.sleep(30);
      SwingUtilities.invokeAndWait(() -> met[0] = condition.getAsBoolean());
    }
    assertTrue(met[0], "never happened");
  }

  private static <T extends Component> Optional<T> find(Container in, Class<T> kind, Predicate<T> which) {
    for (Component child : in.getComponents()) {
      if (kind.isInstance(child) && which.test(kind.cast(child))) return Optional.of(kind.cast(child));
      if (child instanceof Container inner) {
        Optional<T> found = find(inner, kind, which);
        if (found.isPresent()) return found;
      }
    }
    return Optional.empty();
  }

  private static FromTheGame button(CassetteFrame window) {
    return find(window, FromTheGame.class, any -> true).orElseThrow();
  }

  private static JButton buttonNamed(CassetteFrame window, String tip) {
    return find(window, JButton.class, button -> tip.equals(button.getToolTipText())).orElseThrow();
  }

  private static boolean offered(CassetteFrame window) {
    return button(window).isVisible();
  }

  private static List<String> namesIn(CassetteFrame window) {
    return Arrays.stream(button(window).menu().getComponents()).map(item -> ((JMenuItem) item).getText()).toList();
  }

  private CassetteFrame cassetteOn(JInternalFrame machine, File own) throws Exception {
    CassetteFrame[] made = new CassetteFrame[1];
    SwingUtilities.invokeAndWait(() -> {
      made[0] = new CassetteFrame();
      made[0].open(own);
      made[0].setMachineWindow(machine);
    });
    windows.add(made[0]);
    return made[0];
  }

  private JInternalFrame machine() {
    Speccy speccy = Speccy.create(new SpectrumZ80Clock(),
        binder -> binder.bind(SoundCard.class).to(SilentSoundDevice.class));
    speccy.init();
    speccy.picture.active = false;
    class Machine extends JInternalFrame implements EmulatorWindow {
      public JComponent picture() {
        return this;
      }

      public Speccy machine() {
        return speccy;
      }
    }
    return new Machine();
  }

  private JInternalFrame machineOf(TheGame game) {
    JInternalFrame machine = machine();
    games.put(machine, game);
    return machine;
  }

  private File tape(String name, int content) throws IOException {
    return Files.write(folder.resolve(name), new byte[]{4, 0, (byte) 0xFF, (byte) content, 2, 3}).toFile();
  }

  private TheGame aGame(File... tapes) {
    return (TheGame) java.lang.reflect.Proxy.newProxyInstance(getClass().getClassLoader(), new Class[]{TheGame.class},
        (proxy, method, arguments) -> switch (method.getName()) {
          case "dataOf" -> {
            String kind = (String) arguments[0];
            asked.add(kind);
            if (SwingUtilities.isEventDispatchThread()) askedOnTheScreenThread.add(kind);
            yield Arrays.stream(tapes).filter(tape -> tape.getName().endsWith("." + kind)).map(TheOtherTapesOfTheGameTest::datum).toList();
          }
          case "equals" -> proxy == arguments[0];
          case "hashCode" -> System.identityHashCode(proxy);
          default -> throw new UnsupportedOperationException(method.getName());
        });
  }

  private static GameData datum(File file) {
    return new GameData() {
      public String name() {
        return file.getName();
      }

      public String origin() {
        return "inside";
      }

      public byte[] content() {
        try {
          return Files.readAllBytes(file.toPath());
        } catch (IOException unreadable) {
          throw new UncheckedIOException(unreadable);
        }
      }

      public <T> Optional<T> fileHandedTo(Function<Path, T> whoReadsIt) {
        return Optional.of(whoReadsIt.apply(file.toPath()));
      }
    };
  }
}
