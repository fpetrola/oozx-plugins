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

package com.fpetrola.oozx.speccy.pokes;

import java.util.Optional;
import com.fpetrola.oozx.games.TheGame;
import com.fpetrola.oozx.games.Shelf;
import dev.crystal.plugins.api.Offers;

import com.fpetrola.oozx.Speccy;
import com.fpetrola.oozx.speccy.devices.EmulatorWindow;
import com.fpetrola.oozx.speccy.devices.MachineTool;
import com.fpetrola.oozx.speccy.devices.WhatGameThisIs;
import dev.plugdesk.desk.Widgets;
import com.google.inject.Inject;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.awt.Frame;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Los pokes de un juego: el boton, el dialogo, y lo que quedo aplicado en cada ventana.
 * <p>
 * Antes vivia en la ventana de maquina, que para ofrecer pokes tenia que saber leer listados
 * .pok. Ahora es una herramienta: sacar este plugin saca el boton.
 */
@Offers(value = "Games/Pokes", description = "On a machine's bar: infinite lives and the like, from the pokes known for the game it runs", icon = "wand")
public class PokesTool implements MachineTool {

  private final PokesManager pokes = PokesManager.shared();
  /** Quien sabe que juego es: puesto por quien arma las herramientas, o ninguno. */
  @Inject
  private Set<WhatGameThisIs> aboutGames = Set.of();

  /** Lo aplicado en cada ventana, que se olvida sola cuando la ventana se cierra. */
  private static final Map<EmulatorWindow, List<PokFile.PokeMod>> applied = new WeakHashMap<>();

  public javax.swing.Icon icon() {
    return Widgets.loadIcon("1F513.svg");
  }

  public String tooltip() {
    return "Pokes";
  }

  public void use(EmulatorWindow window) {
    Speccy machine = window.machine();
    String file = machine == null || machine.control == null ? null : machine.control.getFilename();
    Optional<TheGame.InTheCatalogue> identified = file == null || file.isEmpty() ? Optional.empty()
        : aboutGames.stream().map(one -> one.gameIn(Shelf.create().of(file))).flatMap(Optional::stream).findFirst();
    String gameName = identified.map(TheGame.InTheCatalogue::title).orElse(file);
    if (identified.isEmpty() && gameName != null) {
      gameName = new java.io.File(gameName).getName().replaceAll("\\.(tap|tzx|z80|sna|szx)$", "");
    }
    if (gameName == null || gameName.isEmpty()) {
      JOptionPane.showMessageDialog(window.picture(), "No game loaded", "Info",
          JOptionPane.INFORMATION_MESSAGE);
      return;
    }
    // Por el numero cuando el catalogo conoce el juego, que es como ZXDB une una entrada con su
    // .pok. El nombre es lo que queda cuando no, y es una adivinanza.
    List<PokFile> found = pokes.findPokesForEntry(identified.map(TheGame.InTheCatalogue::id).orElse(null));
    if (found.isEmpty()) {
      found = pokes.findPokesForGame(gameName);
    }
    if (found.isEmpty()) {
      JOptionPane.showMessageDialog(window.picture(), "No pokes found for: " + gameName,
          "Pokes Not Found", JOptionPane.INFORMATION_MESSAGE);
      return;
    }
    choose(window, gameName, found);
  }

  /** The dialog where the pokes of the game in that window are ticked and applied, starting from what is applied there. */
  static void choose(EmulatorWindow window, String gameName, List<PokFile> found) {
    Speccy machine = window.machine();
    List<PokFile.PokeMod> here = applied.computeIfAbsent(window, nobody -> new ArrayList<>());
    PokesDialog dialog = new PokesDialog((Frame) SwingUtilities.getWindowAncestor(window.picture()),
        gameName, found, PokesManager.shared(), new ArrayList<>(here));
    dialog.setOnPokesAppliedListener(chosen -> apply(machine, here, chosen));
    dialog.setOnPokesChangedListener(removed -> revert(machine, here, removed));
    dialog.setVisible(true);
  }

  private static void apply(Speccy machine, List<PokFile.PokeMod> here, List<PokFile.PokeMod> chosen) {
    List<PokFile.PokeMod> fresh = chosen.stream().filter(mod -> here.stream().noneMatch(
        was -> was.getName().equals(mod.getName())
            && was.getRawInstruction().equals(mod.getRawInstruction()))).toList();
    here.clear();
    here.addAll(chosen);
    fresh.forEach(mod -> mod.getParsedInstruction().apply(on(machine)));
  }

  private static void revert(Speccy machine, List<PokFile.PokeMod> here, List<PokFile.PokeMod> removed) {
    for (PokFile.PokeMod mod : removed) {
      here.removeIf(was -> was.getName().equals(mod.getName())
          && was.getRawInstruction().equals(mod.getRawInstruction()));
      // Lo que habia antes quedo guardado en la instruccion cuando se aplico.
      mod.getParsedInstruction().revert(on(machine));
    }
  }

  private static PokInstruction.EmulatorMemoryWriter on(Speccy machine) {
    return new PokInstruction.EmulatorMemoryWriter() {
      public void writeMemory(int bank, int address, int value) {
        machine.cpu.getOoz80().getState().getMemory().write(address, value);
      }

      public int readMemory(int bank, int address) {
        return machine.cpu.getOoz80().getState().getMemory().read(address);
      }
    };
  }

  /** Lo aplicado en esa ventana, en el orden en que se aplico. */
  public List<PokFile.PokeMod> applied(EmulatorWindow window) {
    return List.copyOf(applied.getOrDefault(window, List.of()));
  }

  /** Lo que ya esta puesto en la memoria de esa ventana, anotado como aplicado: para poder deshacerlo. */
  public void applied(EmulatorWindow window, List<PokFile.PokeMod> mods) {
    applied.put(window, new ArrayList<>(mods));
  }

  @Override
  public void closed(EmulatorWindow window) {
    applied.remove(window);
  }
}
