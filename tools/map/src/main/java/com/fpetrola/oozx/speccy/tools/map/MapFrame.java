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

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JComponent;
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.event.InternalFrameAdapter;
import javax.swing.event.InternalFrameEvent;
import javax.swing.plaf.basic.BasicSplitPaneUI;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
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
  private boolean sizeIsOurs = true;
  private String failure = "";
  private Rectangle fittedTo;
  private static final String PANEL_KEPT = "panel";
  private final java.util.prefs.Preferences kept;
  /** The side panel: what the map found and the knobs of what is seen, over the screen of the machine this is clipped on. */
  private final MapSettingsPanel panel = new MapSettingsPanel(new MapSettings(this::screenKnobs,
      () -> live == null ? MapFound.NOTHING : live.found()));

  public MapFrame() {
    this(java.util.prefs.Preferences.userNodeForPackage(MapFrame.class));
  }

  MapFrame(java.util.prefs.Preferences kept) {
    super("Map");
    this.kept = kept;
    setSize(480, 360);
    JButton again = new JButton("Start again");
    again.addActionListener(e -> {
      failure = "";
      startAgain(machine());
    });
    controls.add(again);
    JButton save = new JButton("Save recording");
    save.addActionListener(e -> saveRecording());
    controls.add(save);
    follow.setToolTipText("Keeps the room in play in the middle of what is seen");
    controls.add(follow);
    JPanel detail = new JPanel(new BorderLayout());
    detail.add(split());
    said.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
    detail.add(said, BorderLayout.SOUTH);
    assemble(detail);
    setCompact(false);
    prefersDock(Dock.RIGHT);
    addComponentListener(new ComponentAdapter() {
      /** The kit moves this after its machine; a drag moves this alone, and is left to go. */
      @Override
      public void componentMoved(ComponentEvent e) {
        if (isAttached() && !getMachineWindow().getBounds().equals(fittedTo)) fit();
      }
    });
    addMouseListener(new MouseAdapter() {
      private Dimension pressed;

      @Override
      public void mousePressed(MouseEvent e) {
        pressed = getSize();
      }

      @Override
      public void mouseReleased(MouseEvent e) {
        if (!getSize().equals(pressed)) sizeIsOurs = false;
      }
    });
    Timer refresh = new Timer(REFRESH_MILLIS, e -> {
      panel.refresh();
      LiveMap live = this.live;
      if (live == null) say("not clipped onto a machine");
      else {
        Rooms shown = live.shown();
        if (!live.leapsTold().isEmpty()) {
          say(live.leapsTold() + (live.asking().isEmpty() ? "" : " - " + live.asking()));
          drawing.repaint();
          return;
        }
        int found = shown.rooms().size();
        String way = shown.lastWayOut();
        Twin twin = live.twin();
        say(found + (found == 1 ? " room" : " rooms") + (way.isEmpty() ? "" : " - last way out: " + way)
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

  private void say(String text) {
    said.setText(failure.isEmpty() ? text : failure + " - " + text);
    said.setToolTipText(said.getText());
  }

  @Override
  public void setCompact(boolean wanted, int expandedHeight) {
    sizeIsOurs = false;
    super.setCompact(wanted, expandedHeight);
  }

  @Override
  protected void attachmentChanged() {
    fit();
    super.attachmentChanged();
  }

  @Override
  public void snapIfNear() {
    super.snapIfNear();
    fit();
  }

  private void fit() {
    if (!sizeIsOurs || isMaximum() || !isAttached() || dockedTo() != Dock.RIGHT || getParent() == null) return;
    fittedTo = getMachineWindow().getBounds();
    Dimension room = beside(getParent().getSize(), fittedTo);
    setSize(room.width, getHeight());
    super.setCompact(isCompact(), room.height);
  }

  /** With less room than the panel needs it runs past the desk's edge rather than cover the game. */
  static Dimension beside(Dimension desk, Rectangle machine) {
    return new Dimension(Math.clamp(desk.width - machine.x - machine.width, 300, 760),
        Math.clamp(desk.height - machine.y, 300, 640));
  }

  /** The settings at the left, the map at the right; where the person leaves the divider is kept for the next time. */
  private JSplitPane split() {
    JScrollPane side = new JScrollPane(panel);
    side.setMinimumSize(new Dimension(160, 0));
    // without one its minimum is whatever size it has, and the divider cannot take that room back
    drawing.setMinimumSize(new Dimension());
    int wanted = kept.getInt(PANEL_KEPT, 33 * UIManager.getFont("Label.font").getSize());
    JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, side, drawing) {
      private int laidAt;

      /** A look brings a new divider. */
      @Override
      public void updateUI() {
        super.updateUI();
        ((BasicSplitPaneUI) getUI()).getDivider().addMouseListener(new MouseAdapter() {
          private int pressed;

          @Override
          public void mousePressed(MouseEvent e) {
            pressed = getDividerLocation();
          }

          @Override
          public void mouseReleased(MouseEvent e) {
            int at = getDividerLocation();
            if (at != pressed && at >= 160 && !mapHidden(at, getWidth())) kept.putInt(PANEL_KEPT, at);
          }
        });
      }

      private boolean mapHidden(int at, int width) {
        return at < width && at >= width - getDividerSize() - getInsets().right;
      }

      @Override
      public void doLayout() {
        if (getWidth() != laidAt) {
          int at = getDividerLocation();
          if (laidAt > 0 && mapHidden(at, laidAt)) {
            int reopensAt = getLastDividerLocation();
            setDividerLocation(getWidth() - getDividerSize());
            setLastDividerLocation(reopensAt);
          } else if (laidAt == 0 || at >= 160)
            setDividerLocation(Math.clamp(getWidth() - 60, 160, Math.max(160, kept.getInt(PANEL_KEPT, wanted))));
          laidAt = getWidth();
        }
        super.doLayout();
      }
    };
    split.setOneTouchExpandable(true);
    split.setContinuousLayout(true);
    split.getAccessibleContext().setAccessibleName("Map settings and map");
    return split;
  }

  /** The knobs of the screen of the machine this is clipped on; none when it is not clipped or has no adjustable screen. */
  private java.util.List<com.fpetrola.oozx.speccy.screen.Knob> screenKnobs() {
    JInternalFrame window = getMachineWindow();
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
    failure = "";
    try {
      live.save(chooser.getSelectedFile().toPath());
    } catch (Exception failed) {
      failure = "could not save the recording: " + failed.getMessage();
      say("");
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
