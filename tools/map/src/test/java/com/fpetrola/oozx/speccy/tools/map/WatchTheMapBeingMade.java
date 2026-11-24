/*
 *
 *  * Copyright (c) 2023-2026 Fernando Damian Petrola
 *  *
 *  * Licensed under the Apache License, Version 2.0 (the "License");
 *  * you may not use this file except in compliance with the License.
 *  * You may obtain a copy of the License at
 *  *
 *  *      http://www.apache.org/licenses/LICENSE-2.0
 *  *
 *  * Unless required by applicable law or agreed to in writing, software
 *  * distributed under the License is distributed on an "AS IS" BASIS,
 *  * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  * See the License for the specific language governing permissions and
 *  * limitations under the License.
 *
 */
package com.fpetrola.oozx.speccy.tools.map;

import com.fpetrola.z80.analysis.RecordedTimeline;
import com.fpetrola.z80.method.Blackboard;
import com.fpetrola.z80.method.Capture;
import com.fpetrola.z80.method.Engine;
import com.fpetrola.z80.method.Store;
import com.fpetrola.z80.method.Timeline;
import com.fpetrola.z80.method.techniques.CoordinatesScenario;
import com.fpetrola.z80.method.techniques.PlayerPosition;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Path;
import java.util.Map;

/**
 * THE MAP WATCHED BEING MADE: a recording's timeline is played tick by tick, and beside the screen as
 * the game shows it -the player's box drawn where the board says they are- the map grows a room at a
 * time. Run with the recording's path; a second argument is a folder to leave a few pictures of the
 * window in instead of opening it.
 */
public final class WatchTheMapBeingMade {
  private static final Store QUIET = new Store() {
    public void intermediates(int round, Blackboard board) {
    }

    public void result(String technique, Map<String, Object> data) {
    }

    public void report(String text) {
    }
  };

  public static void main(String[] args) throws Exception {
    File recording = new File(args[0]);
    dev.plugdesk.app.Configuration.shared().setValue("machine", "processor", "Generated");
    System.out.println("armando la linea de tiempo de " + recording.getName() + "...");
    Timeline timeline = RecordedTimeline.kept(recording, Path.of(System.getProperty("user.home"), ".cache/oozx/lineas-de-tiempo"));
    dev.plugdesk.app.Configuration.shared().setValue("machine", "processor", null);
    System.out.println("deduciendo donde esta el personaje...");
    PlayerPosition.Kept kept = PlayerPosition.keptOn(Engine.run(new CoordinatesScenario(QUIET), Capture.ofTimeline(timeline)).board());
    if (kept == null) {
      System.out.println("no se encontro al personaje en esta grabacion: no hay con que armar el mapa");
      System.exit(1);
    }
    System.out.printf("personaje en %04X y %04X%n", kept.xCell(), kept.yCell());
    LeapMap map = new LeapMap(timeline, kept);
    if (args.length > 1) {
      for (int shot = 1; shot <= 4; shot++) {
        while (map.tick() < map.ticks() * shot / 4 && map.advance()) {
        }
        javax.imageio.ImageIO.write(view(map, map.drawn(), 1400, 800), "png", new File(args[1], "viendo-" + shot + ".png"));
      }
      System.out.println(map.told());
      System.exit(0);
    }
    javax.swing.SwingUtilities.invokeLater(() -> open(map, recording.getName()));
  }

  private static void open(LeapMap map, String name) {
    JFrame window = new JFrame("El mapa de " + name + ", mientras se juega");
    BufferedImage[] drawn = {map.drawn()};
    int[] drawnAt = {map.changes()};
    boolean[] paused = {false};
    JLabel told = new JLabel(" ");
    JSlider speed = new JSlider(1, 200, 8);
    JButton pause = new JButton("Pausa");
    JPanel picture = new JPanel() {
      @Override
      protected void paintComponent(Graphics pen) {
        pen.drawImage(view(map, drawn[0], getWidth(), getHeight()), 0, 0, null);
      }
    };
    picture.setPreferredSize(new Dimension(1400, 800));
    pause.addActionListener(pressed -> {
      paused[0] = !paused[0];
      pause.setText(paused[0] ? "Seguir" : "Pausa");
    });
    JPanel controls = new JPanel();
    controls.add(pause);
    controls.add(new JLabel("tics por paso:"));
    controls.add(speed);
    controls.add(told);
    window.add(picture, BorderLayout.CENTER);
    window.add(controls, BorderLayout.SOUTH);
    window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    window.pack();
    window.setVisible(true);
    new Timer(40, beat -> {
      for (int step = 0; step < speed.getValue() && !paused[0]; step++)
        map.advance();
      if (map.changes() != drawnAt[0]) {
        drawn[0] = map.drawn();
        drawnAt[0] = map.changes();
      }
      told.setText(String.format("tic %d de %d, cuadro %d; %s", map.tick(), map.ticks(), map.frame(), map.told()));
      picture.repaint();
    }).start();
  }

  /** the screen as the game shows it, twice its size with the player's box, and the map fitted in what is left. */
  private static BufferedImage view(LeapMap map, BufferedImage drawn, int width, int height) {
    BufferedImage view = new BufferedImage(Math.max(600, width), Math.max(400, height), BufferedImage.TYPE_INT_RGB);
    Graphics2D pen = view.createGraphics();
    pen.setColor(new Color(0x202020));
    pen.fillRect(0, 0, view.getWidth(), view.getHeight());
    pen.drawImage(Screens.picture(map.display(), null), 8, 8, 512, 384, null);
    int[] box = map.player();
    pen.setColor(Color.RED);
    pen.drawRect(8 + box[0] * 16, 8 + box[2] * 2, box[1] * 16, box[3] * 2);
    int left = 536, room = view.getWidth() - left - 8;
    double scale = Math.min(1.0, Math.min((double) room / drawn.getWidth(), (double) (view.getHeight() - 16) / drawn.getHeight()));
    pen.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
    pen.drawImage(drawn, left, 8, (int) (drawn.getWidth() * scale), (int) (drawn.getHeight() * scale), null);
    pen.dispose();
    return view;
  }
}
