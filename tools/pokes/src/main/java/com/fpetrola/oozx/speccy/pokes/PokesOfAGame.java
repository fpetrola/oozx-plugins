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
import com.fpetrola.oozx.speccy.devices.AboutAGame;
import com.fpetrola.oozx.speccy.devices.Desk;
import com.fpetrola.oozx.speccy.devices.EmulatorWindow;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDesktopPane;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.Arrays;
import java.util.List;

/** The pokes of a game, where what is known of the game is shown: each one with what it does, and the way to put them in. */
public class PokesOfAGame implements AboutAGame {
  private final PokesManager pokes = PokesManager.shared();

  @Override
  public String what() {
    return "Pokes";
  }

  @Override
  public int howMany(TheGame.InTheCatalogue known) {
    return byName(found(known)).size();
  }

  @Override
  public JComponent page(TheGame.InTheCatalogue known, Optional<TheGame> asked) {
    List<PokFile> found = found(known);
    String[][] rows = byName(found).entrySet().stream()
        .map(poke -> new String[]{poke.getKey(), String.join("   ", poke.getValue())}).toArray(String[][]::new);
    JTable table = new JTable(rows, new String[]{"Poke", "What it writes"});
    table.setDefaultEditor(Object.class, null);
    table.setRowHeight(26);
    table.setShowVerticalLines(false);
    JButton putIn = new JButton("Choose and apply to the running game...");
    JPanel page = new JPanel(new BorderLayout(0, 8));
    page.setBorder(BorderFactory.createEmptyBorder(10, 14, 14, 14));
    putIn.addActionListener(pressed -> {
      EmulatorWindow playing = playing(asked, page);
      if (playing == null) {
        JOptionPane.showMessageDialog(page, "No machine on the desk is running this game.", "Pokes", JOptionPane.INFORMATION_MESSAGE);
      } else {
        PokesTool.choose(playing, known.title(), found);
      }
    });
    JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
    top.add(putIn);
    top.add(new JLabel("   " + rows.length + " pokes, from " + found.size() + " listing" + (found.size() == 1 ? "" : "s")));
    page.add(top, BorderLayout.NORTH);
    JPanel framed = new JPanel(new BorderLayout());
    framed.add(table.getTableHeader(), BorderLayout.NORTH);
    framed.add(table, BorderLayout.CENTER);
    page.add(framed, BorderLayout.CENTER);
    return page;
  }

  /** Each poke once, with every line it writes: a poke is listed a line at a time. */
  private static java.util.Map<String, List<String>> byName(List<PokFile> found) {
    return found.stream().flatMap(file -> file.getMods().stream()).collect(java.util.stream.Collectors.groupingBy(
        PokFile.PokeMod::getName, java.util.LinkedHashMap::new,
        java.util.stream.Collectors.mapping(PokFile.PokeMod::getRawInstruction, java.util.stream.Collectors.toList())));
  }

  private List<PokFile> found(TheGame.InTheCatalogue known) {
    return pokes.findPokesForEntry(known.id());
  }

  /** The machine on this desk that was started from where that game was. */
  private static EmulatorWindow playing(Optional<TheGame> asked, JComponent from) {
    JDesktopPane desk = (JDesktopPane) SwingUtilities.getAncestorOfClass(JDesktopPane.class, from);
    return desk == null || asked.isEmpty() ? null : Arrays.stream(desk.getAllFrames())
        .filter(EmulatorWindow.class::isInstance).map(EmulatorWindow.class::cast)
        .filter(window -> window.machine() != null && window.machine().control != null
            && asked.get().origin().equals(Desk.theOne().gameOn(window).map(TheGame::origin)
                .orElse(window.machine().control.getFilename()))).findFirst().orElse(null);
  }
}
