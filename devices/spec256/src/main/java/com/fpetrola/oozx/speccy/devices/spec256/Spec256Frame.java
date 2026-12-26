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


package com.fpetrola.oozx.speccy.devices.spec256;

import com.fpetrola.oozx.games.TheGame;
import com.fpetrola.oozx.Speccy;
import com.fpetrola.oozx.speccy.devices.MachineFrame;

import javax.swing.*;
import javax.swing.event.InternalFrameAdapter;
import javax.swing.event.InternalFrameEvent;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;

/**
 * What is going on with a game in 256 colours: which one is loaded, what its own file asked for,
 * the colours it is painted in, the pictures that lie under its screen, and the switch every
 * emulator of this has - the game's colours, or the ones the machine it was written for would show.
 */
public class Spec256Frame extends MachineFrame {
  private static final int REFRESH_MILLIS = 250;
  private static final int ACROSS = 32;
  private static final int SWATCH = 12;

  private final JLabel playing = new JLabel();
  private final JLabel said = new JLabel();
  private final JLabel under = new JLabel();
  private final JCheckBox reads = new JCheckBox("Reads");
  private final JTextField taken = new JTextField(12);
  private final JButton previous = new JButton("<");
  private final JButton next = new JButton(">");
  private final JLabel from = new JLabel();
  private final JButton choose = new JButton("Colours file...");
  private final JButton byName = new JButton("Its own");
  /** No colours, the sets of colours there are for the game, the one in use selected, and the file chooser at the end. */
  private final JComboBox<Object> sets = new JComboBox<>() {
    /** What the list that drops takes its width from: as wide as its longest line, however narrow the box. */
    @Override
    public Dimension getSize() {
      Dimension size = super.getSize();
      for (int i = 0; i < getItemCount(); i++) {
        size.width = Math.max(size.width, getRenderer().getListCellRendererComponent(new JList<>(), getItemAt(i), i, false, false)
            .getPreferredSize().width);
      }
      return size;
    }
  };
  private static final String ANOTHER_FILE = "Choose file...", NO_COLOURS = "No colours";
  /** Filling the combo selects in it, which is not the person picking. */
  private boolean filling;
  /** Whether the sets are being looked for, off the window's thread: they read files and ask other plugins. */
  private final java.util.concurrent.atomic.AtomicBoolean looking = new java.util.concurrent.atomic.AtomicBoolean();
  private TheGame listed;
  /** What the list asked for and the machine has not done yet - it waits while paused - so the list keeps showing it. */
  private Boolean colourlessAsked;
  private final JLabel[] swatches = new JLabel[256];
  private final Timer refresh = new Timer(REFRESH_MILLIS, e -> refresh());

  public Spec256Frame() {
    super("Spec256");
    setSize(480, 300);

    JPanel palette = new JPanel(new GridLayout(256 / ACROSS, ACROSS, 1, 1));
    for (int colour = 0; colour < swatches.length; colour++) {
      JLabel swatch = new JLabel();
      swatch.setOpaque(true);
      swatch.setPreferredSize(new Dimension(SWATCH, SWATCH));
      swatch.setToolTipText("Colour " + colour);
      swatches[colour] = swatch;
      palette.add(swatch);
    }

    reads.setToolTipText("<html><b>Read where the machine reads</b><br>A follower reads where the machine reads, but only where a picture is: eight planes<br>"
        + "that all say the same thing are a table, and a follower looking one up with a colour of<br>"
        + "its own is right to go where the machine did not - that is a mirrored sprite keeping its<br>"
        + "colours. Off, every pointer it carries reads wherever the colour in it points.</html>");
    reads.addActionListener(e -> {
      Spec256Peripheral game = game();
      if (game != null) game.readsWhereTheMachineReads(reads.isSelected());
      refresh();
    });
    taken.setToolTipText("<html>What the followers take from the machine before every instruction, in the letters<br>"
        + "a game's own file uses: A F B C D E H L for registers, X x Y y for the index halves,<br>"
        + "1 for the flags but the carry, P and S for where it is, T to walk memory with the machine's<br>"
        + "pointers. Most games need a line of their own; Renegade wants 1DEPSs, Dizzy 1HLPSs.</html>");
    taken.addActionListener(e -> {
      Spec256Peripheral game = game();
      if (game == null) return;
      try {
        game.registersTaken(taken.getText().trim());
      } catch (IllegalArgumentException notOneOfThese) {
        taken.setText(game.alignment().said());
      }
      refresh();
    });
    choose.setToolTipText("<html><b>Colours from a file of your choosing</b><br>A .gfx, or a snapshot that carries colours (.ezx, .szx),<br>"
        + "for this game, kept for it, over its own.<br>What comes with them - a bank's, the ROM's, the .cfg and the pictures<br>under the screen - comes along; what it lacks still comes from the game's own.</html>");
    choose.addActionListener(e -> choose());
    byName.setToolTipText("Forget the chosen colours: the game's own, or those of another copy of the same game");
    byName.addActionListener(e -> {
      apply(Spec256Peripheral::loadedGame, game -> game.colouredBy((java.io.File) null));
    });
    sets.setToolTipText("<html>The sets of colours there are for this game: its own, other copies, the one chosen before.<br>"
        + "No colours plays it as a plain Spectrum at full speed - also halfway through a recording - keeping where<br>"
        + "it is, and none loaded after takes any: kept for the next time. Picking a set brings them back.</html>");
    sets.addActionListener(e -> {
      if (filling) return;
      Object picked = sets.getSelectedItem();
      if (ANOTHER_FILE.equals(picked)) choose();
      else if (NO_COLOURS.equals(picked)) colours(false);
      else if (picked instanceof ColoursOfAGame.ColoursSet set) apply(game -> listed, game -> game.colouredWith(set));
      else if (picked instanceof ColoursOfAGame.Elsewhere far) bring(far);
    });
    previous.addActionListener(e -> show(-1));
    next.addActionListener(e -> show(1));

    JPanel top = new JPanel(new GridLayout(2, 1));
    top.add(playing);
    top.add(said);

    JPanel bottom = new JPanel(new GridLayout(4, 1));
    // the box takes what the buttons leave, whatever its lines say
    sets.setPrototypeDisplayValue("beside: a game.gfx");
    JPanel chosen = new JPanel(new BorderLayout(4, 0));
    chosen.add(sets);
    chosen.add(inARow(choose, byName), BorderLayout.EAST);
    bottom.add(chosen);
    bottom.add(inARow(from));
    bottom.add(inARow(reads));
    bottom.add(inARow(new JLabel("takes"), taken, under, previous, next));

    JPanel inside = new JPanel(new BorderLayout(0, 6));
    inside.add(top, BorderLayout.NORTH);
    inside.add(new JScrollPane(palette), BorderLayout.CENTER);
    inside.add(bottom, BorderLayout.SOUTH);
    assemble(inside);

    addInternalFrameListener(new InternalFrameAdapter() {
      @Override
      public void internalFrameClosed(InternalFrameEvent e) {
        refresh.stop();
      }
    });
    refresh.start();
    refresh();
  }

  @Override
  protected void machineChanged(Speccy was, Speccy now) {
    refresh();
  }

  @Override
  protected String expandTip() {
    return "Show the two hundred and fifty-six colours, or just which game is being played in them";
  }

  @Override
  protected String attachTip() {
    return "Clip onto the machine in front to watch the game it is playing in 256 colours";
  }

  private Spec256Peripheral game() {
    return gameOn(machine());
  }

  private static Spec256Peripheral gameOn(Speccy machine) {
    return machine == null ? null : (Spec256Peripheral) machine.peripheralRegistry.find(Spec256Peripheral.class);
  }

  private JPanel inARow(Component... these) {
    JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
    for (Component one : these) row.add(one);
    return row;
  }

  private void choose() {
    // the machine as it was when asked: the window may be unclipped or moved while the dialog is open
    Speccy on = machine();
    Spec256Peripheral game = gameOn(on);
    if (game == null) return;
    TheGame asked = game.loadedGame();
    java.io.File source = game.coloursCameFrom();
    JFileChooser chooser = new JFileChooser(source != null ? source.getAbsoluteFile().getParentFile() : game.loadedFrom());
    chooser.setFileFilter(new FileNameExtensionFilter("Spec256 colours or a snapshot carrying them (gfx, ezx, szx)", "gfx", "ezx", "szx"));
    if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
    java.io.File picked = chooser.getSelectedFile();
    // on the machine's own thread, between frames: the timer shows it once it is done
    if (machine() != on) return;
    turnedOn(on, game, game.onlyFor(asked, () -> game.colouredBy(picked)));
  }

  /** Colours on or off from the list, remembered for the next machine, done between frames. */
  private void colours(boolean on) {
    Speccy machine = machine();
    Spec256Peripheral game = gameOn(machine);
    if (game == null) return;
    game.remember(!on);
    colourlessAsked = !on;
    machine.loop.later(() -> {
      game.setColourless(!on);
      SwingUtilities.invokeLater(() -> {
        if (Boolean.valueOf(!on).equals(colourlessAsked)) colourlessAsked = null;
      });
    });
  }

  /** Picking colours is asking for them: the list shows them, and the next machine starts with them too. */
  private void turnedOn(Speccy on, Spec256Peripheral game, Runnable taking) {
    game.remember(false);
    colourlessAsked = false;
    on.loop.later(() -> {
      taking.run();
      SwingUtilities.invokeLater(() -> {
        if (Boolean.FALSE.equals(colourlessAsked)) colourlessAsked = null;
      });
    });
  }

  private void apply(java.util.function.Function<Spec256Peripheral, TheGame> shown, java.util.function.Consumer<Spec256Peripheral> what) {
    Speccy on = machine();
    Spec256Peripheral game = gameOn(on);
    if (game == null) return;
    turnedOn(on, game, game.onlyFor(shown.apply(game), () -> what.accept(game)));
  }

  private void bring(ColoursOfAGame.Elsewhere far) {
    Speccy on = machine();
    Spec256Peripheral game = gameOn(on);
    if (game == null) return;
    // picking colours is asking for them; whatever is picked while they come says otherwise after this
    game.remember(false);
    colourlessAsked = null;
    game.bring(far, listed, on.loop::later, work -> offTheWindow("Spec256 bringing colours", work));
    refresh();
  }

  private static void offTheWindow(String name, Runnable work) {
    Thread.ofPlatform().name(name).daemon().start(work);
  }

  /** The sets there are, the one the colours came from selected, without the person having picked anything. */
  private void fillSets(Spec256Peripheral game) {
    if (sets.isPopupVisible()) return;
    java.util.List<Object> items = new java.util.ArrayList<>(java.util.List.of(NO_COLOURS));
    if (game != null) {
      TheGame of = game.loadedGame();
      java.util.List<Object> known = game.coloursAvailableIfKnown();
      if (known == null) {
        if (looking.compareAndSet(false, true)) {
          offTheWindow("Spec256 colour sets", () -> {
            try {
              game.coloursAvailable();
            } finally {
              looking.set(false);
              SwingUtilities.invokeLater(this::refresh);
            }
          });
        }
        return;
      }
      items.addAll(known);
      listed = of;
    }
    items.add(ANOTHER_FILE);
    boolean off = game != null && (colourlessAsked != null ? colourlessAsked : game.isColourless());
    Object selected = off ? NO_COLOURS : game == null ? null : game.coloursInUse();
    boolean same = items.size() == sets.getItemCount();
    for (int i = 0; same && i < items.size(); i++) same = String.valueOf(items.get(i)).equals(String.valueOf(sets.getItemAt(i)));
    filling = true;
    try {
      if (!same) {
        sets.removeAllItems();
        for (Object item : items) sets.addItem(item);
      }
      sets.setSelectedIndex(items.indexOf(selected));
    } finally {
      filling = false;
    }
  }

  private void show(int by) {
    Spec256Peripheral game = game();
    if (game != null) game.show(game.showing() + by);
    refresh();
  }

  /** A line that does not fit the window is still readable by resting on it. */
  private static void say(JLabel label, String line) {
    label.setText(line);
    label.setToolTipText(line.isBlank() ? null : line);
  }

  private void refresh() {
    Spec256Peripheral game = game();
    choose.setEnabled(game != null);
    byName.setEnabled(game != null && game.colouredBy() != null);
    sets.setEnabled(game != null);
    fillSets(game);
    String colours = game == null ? "no colours for this game" : game.coloursSaid();
    // a change of colours is made between frames, so while paused it waits for the machine to run again
    boolean paused = machine() != null && machine().loop.isPaused();
    say(from, paused ? colours + " (paused: a change applies when it runs again)" : colours);
    java.io.File source = game == null ? null : game.coloursCameFrom();
    if (source != null) from.setToolTipText(from.getText() + " - " + source.getAbsolutePath());
    if (game == null || game.playing() == null) {
      say(playing, machine() == null
          ? "Clip this onto a machine to watch a game in 256 colours"
          : "No game in 256 colours: load a snapshot with its colours in a file beside it");
      say(said, " ");
      say(under, " ");
      reads.setEnabled(false);
      taken.setEnabled(false);
      previous.setEnabled(false);
      next.setEnabled(false);
      for (JLabel swatch : swatches) swatch.setBackground(Color.DARK_GRAY);
      return;
    }
    say(playing, game.playing() + ", on eight processors following the machine's own");
    int without = game.cellsWithNoColours();
    int cells = 24 * 32;
    say(said, itsRules(game) + " | " + (without == 0 ? "every cell of the screen has colours of its own"
        : without + " of " + cells + " cells have no colours of their own"));
    int pictures = game.backgrounds();
    say(under, pictures == 0 ? "Nothing under the screen"
        : "Under the screen: " + (game.showing() + 1) + " of " + pictures);
    reads.setEnabled(true);
    reads.setSelected(game.readsWhereTheMachineReads());
    taken.setEnabled(true);
    if (!taken.hasFocus()) taken.setText(game.alignment().said());
    previous.setEnabled(pictures > 1 && game.showing() > 0);
    next.setEnabled(pictures > 1 && game.showing() < pictures - 1);
    int[] palette = machine().picture.palette;
    for (int colour = 0; colour < swatches.length; colour++) {
      swatches[colour].setBackground(new Color(palette[colour]));
    }
  }

  private static String itsRules(Spec256Peripheral game) {
    Rules rules = game.rules();
    StringBuilder said = new StringBuilder("Takes " + game.alignment().said() + "; mixes ")
        .append(rules.mixedFromTheTop).append(" from the top");
    if (rules.mixedFromTheBottom > 0) said.append(" and ").append(rules.mixedFromTheBottom).append(" from the bottom");
    if (rules.paperForNoneInkForAll) said.append("; first colour is the paper");
    if (rules.backgroundOverTheLast) said.append("; last colour shows the picture");
    if (!rules.hiddenWhereInkIsPaper) said.append("; a cleared cell does not cover it");
    if (rules.levelledOr || rules.levelledAnd || rules.levelledXor) said.append("; logic on levels");
    return said.toString();
  }
}
