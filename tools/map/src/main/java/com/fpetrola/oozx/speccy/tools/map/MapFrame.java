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

package com.fpetrola.oozx.speccy.tools.map;

import com.fpetrola.oozx.Speccy;
import com.fpetrola.oozx.games.TheGame;
import com.fpetrola.oozx.speccy.devices.Desk;
import com.fpetrola.oozx.speccy.devices.EmulatorWindow;
import com.fpetrola.oozx.speccy.devices.MachineFrame;
import com.fpetrola.z80.method.colour.ColouredBoxes;
import dev.plugdesk.app.Plugins;

import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.Timer;
import javax.swing.event.InternalFrameAdapter;
import javax.swing.event.InternalFrameEvent;
import java.awt.Color;
import java.io.File;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.image.BufferedImage;
import java.util.Map;
import java.util.Optional;

/** The map of the game being played, drawn as the rooms come: each on its square, the one in play outlined. */
public class MapFrame extends MachineFrame {
  private static final int REFRESH_MILLIS = 250;
  private final JLabel said = new JLabel(" ");
  private final Drawing drawing = new Drawing();
  private final javax.swing.JToggleButton follow = new javax.swing.JToggleButton("Follow", true);
  private volatile LiveMap live;
  private static final String DIVIDER = "divider";
  private final java.util.prefs.Preferences kept = java.util.prefs.Preferences.userNodeForPackage(MapFrame.class);
  /** The side panel: what the map found and the knobs of what is seen, over the screen of the machine this is clipped on. */
  private final MapSettingsPanel panel = new MapSettingsPanel(new MapSettings(this::screenKnobs,
      () -> live == null ? MapFound.NOTHING : live.found()));

  public MapFrame() {
    super("Map");
    setSize(480, 360);
    JButton again = new JButton("Start again");
    again.addActionListener(e -> startAgain(machine()));
    controls.add(again);
    JButton save = new JButton("Save recording");
    save.addActionListener(e -> saveRecording());
    controls.add(save);
    follow.setToolTipText("Keeps the room in play in the middle of what is seen");
    controls.add(follow);
    controls.add(said);
    assemble(split());
    setCompact(false);
    Timer refresh = new Timer(REFRESH_MILLIS, e -> {
      panel.refresh();
      LiveMap live = this.live;
      if (live == null) said.setText("not clipped onto a machine");
      else {
        Rooms shown = live.shown();
        if (!live.leapsTold().isEmpty()) {
          said.setText(live.leapsTold() + (live.asking().isEmpty() ? "" : " - " + live.asking()));
          drawing.repaint();
          return;
        }
        int found = shown.rooms().size();
        String way = shown.lastWayOut();
        Twin twin = live.twin();
        said.setText(found + (found == 1 ? " room" : " rooms") + (way.isEmpty() ? "" : " - last way out: " + way)
            + (live.playerKnown() ? "" : " - looking for the player")
            + (twin == null || twin.caughtUp() ? "" : " - mapping again from the start, " + twin.frame() + " of " + (twin.frame() + twin.behind()) + " frames")
            + (live.deduction().isEmpty() ? "" : " - " + live.deduction()));
      }
      drawing.repaint();
    });
    refresh.start();
    addInternalFrameListener(new InternalFrameAdapter() {
      @Override
      public void internalFrameClosed(InternalFrameEvent e) {
        refresh.stop();
        startAgain(null);
      }
    });
  }

  /** The settings at the left, the map at the right; where the divider is left is kept for the next time. */
  private javax.swing.JSplitPane split() {
    javax.swing.JScrollPane side = new javax.swing.JScrollPane(panel, javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
        javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
    side.getVerticalScrollBar().setUnitIncrement(24);
    side.setMinimumSize(new java.awt.Dimension(160, 0));
    javax.swing.JSplitPane split = new javax.swing.JSplitPane(javax.swing.JSplitPane.HORIZONTAL_SPLIT, side, drawing);
    split.setOneTouchExpandable(true);
    split.setContinuousLayout(true);
    split.getAccessibleContext().setAccessibleName("Map settings and map");
    split.setDividerLocation(kept.getInt(DIVIDER, 220));
    split.addPropertyChangeListener(javax.swing.JSplitPane.DIVIDER_LOCATION_PROPERTY, e -> {
      int at = split.getDividerLocation();
      if (at > 0) kept.putInt(DIVIDER, at);
    });
    return split;
  }

  /** The knobs of the screen of the machine this is clipped on; none when it is not clipped or has no adjustable screen. */
  private java.util.List<com.fpetrola.oozx.speccy.screen.Knob> screenKnobs() {
    javax.swing.JInternalFrame window = getMachineWindow();
    if (window == null) return java.util.List.of();
    try {
      return Desk.theOne().coreOf(window).getPanel() instanceof com.fpetrola.oozx.speccy.screen.SpeccyScreen screen
          ? screen.getScreenSettings().settings() : java.util.List.of();
    } catch (RuntimeException none) {
      return java.util.List.of();
    }
  }

  @Override
  protected void machineChanged(Speccy was, Speccy now) {
    startAgain(now);
  }

  /** What is known starts over: the rooms, what the game's memory says of rooms and the player, and the recording the map is made again from. */
  private void startAgain(Speccy machine) {
    if (live != null) live.stop();
    live = machine == null ? null : new LiveMap(machine, new LiveMap.Twins() {
      @Override
      public java.util.List<ColouredBoxes> colouredBoxes() {
        return Plugins.found(ColouredBoxes.class);
      }

      @Override
      public Optional<TheGame> game() {
        return getMachineWindow() instanceof EmulatorWindow window ? Desk.theOne().gameOn(window) : Optional.empty();
      }

      @Override
      public boolean takesTheColours() {
        return screenKnobs().stream().anyMatch(knob -> knob.key().equals(PlayerSight.TAKE_THE_COLOURS) && Boolean.TRUE.equals(knob.value()));
      }
    });
  }

  /** The recording the map is being made from, to be sent along with what the map got wrong. */
  private void saveRecording() {
    LiveMap live = this.live;
    if (live == null) return;
    JFileChooser chooser = new JFileChooser();
    chooser.setSelectedFile(new File("map-session.rzx"));
    if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
    try {
      live.save(chooser.getSelectedFile().toPath());
    } catch (Exception failed) {
      said.setText("could not save the recording: " + failed.getMessage());
    }
  }

  @Override
  protected String expandTip() {
    return "Show the map, or just the buttons";
  }

  @Override
  protected String attachTip() {
    return "Clip this onto the machine whose game is being mapped";
  }

  /** The whole map fitted to the window, and from there dragged about and zoomed with the wheel; a double click fits it again. */
  private class Drawing extends JComponent {
    /** By the screen itself: a room seen again has a new one, and the old picture goes with the old screen. */
    private final Map<byte[], BufferedImage> pictures = new java.util.IdentityHashMap<>();
    private double zoom = 1, panX, panY;

    Drawing() {
      MouseAdapter mouse = new MouseAdapter() {
        private int fromX, fromY;

        @Override
        public void mousePressed(MouseEvent e) {
          fromX = e.getX();
          fromY = e.getY();
          if (e.getClickCount() == 2) {
            zoom = 1;
            panX = panY = 0;
            repaint();
          }
        }

        @Override
        public void mouseDragged(MouseEvent e) {
          panX += e.getX() - fromX;
          panY += e.getY() - fromY;
          fromX = e.getX();
          fromY = e.getY();
          repaint();
        }

        @Override
        public void mouseWheelMoved(MouseWheelEvent e) {
          double by = e.getWheelRotation() < 0 ? 1.2 : 1 / 1.2;
          zoom *= by;
          panX = e.getX() - (e.getX() - panX) * by;
          panY = e.getY() - (e.getY() - panY) * by;
          repaint();
        }
      };
      addMouseListener(mouse);
      addMouseMotionListener(mouse);
      addMouseWheelListener(mouse);
    }

    @Override
    protected void paintComponent(Graphics g) {
      Graphics2D pen = (Graphics2D) g;
      pen.setColor(Color.DARK_GRAY);
      pen.fillRect(0, 0, getWidth(), getHeight());
      LiveMap live = MapFrame.this.live;
      if (live == null) return;
      // the rooms told by watching the screen take their ways out from a player it only guesses
      if (live.looking()) return;
      LeapMap leaps = live.leaps();
      if (leaps != null) {
        // a map that cannot be painted leaves the window empty, it does not stop the painting thread
        LeapMap following = follow.isSelected() ? leaps : null;
        try {
          if (following != null) {
            int[] room = following.nowAt();
            panX = getWidth() / 2.0 - (room[0] + room[2] / 2.0) * zoom;
            panY = getHeight() / 2.0 - (room[1] + room[3] / 2.0) * zoom;
          }
          pen.translate(panX, panY);
          pen.scale(zoom, zoom);
          leaps.paint(pen);
        } catch (RuntimeException failed) {
          if (failedWith != leaps) {
            failedWith = leaps;
            failed.printStackTrace();
          }
        }
        return;
      }
      pen.translate(panX, panY);
      pen.scale(zoom, zoom);
      Screens.draw(pen, live.shown(), getWidth(), getHeight(), screen -> pictures.computeIfAbsent(screen, this::pictureOf));
    }

    /** the map whose failure was last told: its trace once, not on every paint. */
    private LeapMap failedWith;

    private BufferedImage pictureOf(byte[] screen) {
      return Screens.picture(screen, machine() == null ? null : machine().display.picture().palette);
    }
  }
}
