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

import com.fpetrola.oozx.speccy.screen.Knob;
import com.fpetrola.oozx.speccy.screen.ScreenContext;
import com.fpetrola.oozx.speccy.screen.ScreenEffect;

import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.List;

/**
 * The map in a corner of the window while the game is played, the way games of today show it: the rooms
 * found so far, the one the player is in framed, and a dot where the player is. When the whole map fits
 * it is shown whole; when it does not, the corner follows the player's room. A room the player comes into
 * is marked with a ring that opens out. Drawn over the window, after the scaler, from the map that follows
 * the game -so only while one does-.
 */
@dev.crystal.plugins.api.Offers(value = "The screen/Minimap", description = "The map in a corner of the screen, while the map follows the game", icon = "map-2")
public class Minimap implements ScreenEffect {
  private static final Color FRAME = new Color(0x3F, 0xE0, 0xFF), PLAYER = new Color(0xFF, 0xB0, 0x20);
  private static final List<String> CORNERS = List.of("Away from the game", "Top right", "Top left", "Bottom right", "Bottom left");
  /** Frames the ring of a room come into takes to open out. */
  private static final int OPENING = 30;

  private boolean shown = true;
  private String corner = CORNERS.get(0);
  private double percent = 30, opacity = 85;

  private LeapMap madeFrom;
  private BufferedImage picture;
  private int[] room, cut;
  private int rooms;
  private double lookX = Double.NaN, lookY, zoom;
  private long drawn, cameIn = -OPENING, taken;
  private int takenAt;

  @Override
  public String label() {
    return "Minimap";
  }

  @Override
  public When when() {
    return When.ON_THE_SCREEN;
  }

  @Override
  public boolean isTransparent() {
    return !shown;
  }

  @Override
  public List<Knob> knobs() {
    return List.of(
        Knob.switching("minimap", "Minimap", "The map in a corner of the screen, while the map follows the game.", "Minimap", true,
            () -> shown, value -> shown = (Boolean) value),
        Knob.choice("minimap.corner", "Corner", "Which corner of the screen it goes in.", "Minimap", CORNERS, CORNERS.get(0),
            () -> corner, value -> corner = String.valueOf(value)),
        Knob.number("minimap.size", "Size", "How wide it is, as a share of the screen.", "Minimap", 15, 60, 5, 30,
            () -> percent, value -> percent = ((Number) value).doubleValue()),
        Knob.number("minimap.opacity", "Opacity", "How much of the game shows through it.", "Minimap", 30, 100, 5, 85,
            () -> opacity, value -> opacity = ((Number) value).doubleValue()));
  }

  @Override
  public BufferedImage apply(BufferedImage screen, ScreenContext context) {
    LeapMap map = Sighting.map();
    if (map == null) {
      madeFrom = null;
      lookX = Double.NaN;
      return screen;
    }
    drawn++;
    // a map made again comes twice a second; one that goes on being made, as a recording is played, is looked at as often
    if (map != madeFrom || map.tick() != takenAt && drawn - taken >= 25)
      take(map);
    if (picture == null || room == null)
      return screen;
    double width = screen.getWidth() * percent / 100, height = width * 3 / 4, margin = screen.getWidth() * 0.015;
    String where = corner.equals(CORNERS.get(0)) ? awayFromTheGame(screen, width, height, margin) : corner;
    boolean right = where.endsWith("right"), bottom = where.startsWith("Bottom");
    double left = right ? screen.getWidth() - margin - width : margin, top = bottom ? screen.getHeight() - margin - height : margin;
    // a room a third of the corner wide, the whole map when it fits that way, but never a room wider than two thirds of it
    double fits = Math.min(width / picture.getWidth(), height / picture.getHeight()), aThird = width / 3 / room[2];
    double wanted = fits >= aThird ? Math.min(fits, width / 1.5 / room[2]) : aThird;
    boolean whole = picture.getWidth() * wanted <= width + 0.5 && picture.getHeight() * wanted <= height + 0.5;
    double toX = whole ? picture.getWidth() / 2.0 : room[0] + room[2] / 2.0, toY = whole ? picture.getHeight() / 2.0 : room[1] + room[3] / 2.0;
    if (Double.isNaN(lookX)) {
      lookX = toX;
      lookY = toY;
      zoom = wanted;
    }
    lookX += (toX - lookX) * 0.12;
    lookY += (toY - lookY) * 0.12;
    zoom += (wanted - zoom) * 0.12;

    Graphics2D pen = screen.createGraphics();
    try {
      pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      pen.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
      pen.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
      float alpha = (float) (opacity / 100);
      double corners = width * 0.04;
      RoundRectangle2D panel = new RoundRectangle2D.Double(left, top, width, height, corners, corners);
      pen.setColor(new Color(0, 0, 0, Math.round(200 * alpha)));
      pen.fill(panel);
      Shape before = pen.getClip();
      pen.clip(panel);
      double originX = left + width / 2 - lookX * zoom, originY = top + height / 2 - lookY * zoom;
      pen.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
      pen.drawImage(picture, (int) Math.round(originX), (int) Math.round(originY), (int) Math.round(picture.getWidth() * zoom), (int) Math.round(picture.getHeight() * zoom), null);
      pen.setComposite(AlphaComposite.SrcOver);
      Rectangle2D here = new Rectangle2D.Double(originX + room[0] * zoom, originY + room[1] * zoom, room[2] * zoom, room[3] * zoom);
      double opening = (drawn - cameIn) / (double) OPENING;
      if (opening < 1) {
        double grow = 4 + opening * width * 0.12;
        pen.setStroke(new BasicStroke(2f));
        pen.setColor(with(FRAME, (float) (1 - opening) * alpha));
        pen.draw(new Rectangle2D.Double(here.getX() - grow, here.getY() - grow, here.getWidth() + grow * 2, here.getHeight() + grow * 2));
      }
      pen.setStroke(new BasicStroke(5f));
      pen.setColor(with(FRAME, 0.25f * alpha));
      pen.draw(here);
      pen.setStroke(new BasicStroke(1.5f));
      pen.setColor(with(FRAME, alpha));
      pen.draw(here);
      List<Sighting.Seen> seen = Sighting.all();
      if (!seen.isEmpty()) {
        Sighting.Seen now = seen.get(seen.size() - 1);
        double x = here.getX() + (now.middleX() - cut[0]) * zoom, y = here.getY() + (now.middleY() - cut[1]) * zoom, beat = 1 + 0.35 * Math.sin(drawn * 0.25);
        double dot = Math.max(2.5, width * 0.012) * beat;
        pen.setColor(with(PLAYER, 0.3f * alpha));
        pen.fill(new Ellipse2D.Double(x - dot * 2, y - dot * 2, dot * 4, dot * 4));
        pen.setColor(with(PLAYER, alpha));
        pen.fill(new Ellipse2D.Double(x - dot, y - dot, dot * 2, dot * 2));
      }
      pen.setClip(before);
      pen.setStroke(new BasicStroke(1.2f));
      pen.setColor(with(FRAME, 0.7f * alpha));
      pen.draw(panel);
      String said = "MAP  " + rooms + (rooms == 1 ? " ROOM" : " ROOMS");
      pen.setFont(new Font(Font.MONOSPACED, Font.BOLD, (int) Math.max(9, width * 0.035)));
      FontMetrics metrics = pen.getFontMetrics();
      double tagX = left + corners * 0.6, tagY = top + corners * 0.6, tagWidth = metrics.stringWidth(said) + 10, tagHeight = metrics.getHeight() + 2;
      pen.setColor(new Color(0, 0, 0, Math.round(170 * alpha)));
      pen.fill(new RoundRectangle2D.Double(tagX, tagY, tagWidth, tagHeight, 6, 6));
      pen.setColor(with(Color.WHITE, alpha));
      pen.drawString(said, (float) (tagX + 5), (float) (tagY + 1 + metrics.getAscent()));
    } finally {
      pen.dispose();
    }
    return screen;
  }

  /**
   * The corner that covers least of where the game is played -the panel, the border-; of two that cover
   * as little, the first of top right, bottom right, top left, bottom left.
   */
  private String awayFromTheGame(BufferedImage screen, double width, double height, double margin) {
    double[] placing = Sighting.placing(screen.getWidth(), screen.getHeight());
    Rectangle2D game = new Rectangle2D.Double((placing[2] + cut[0]) * placing[0], (placing[3] + cut[1]) * placing[1], room[2] * placing[0], room[3] * placing[1]);
    String best = null;
    double least = Double.MAX_VALUE;
    for (String one : List.of("Top right", "Bottom right", "Top left", "Bottom left")) {
      double left = one.endsWith("right") ? screen.getWidth() - margin - width : margin, top = one.startsWith("Bottom") ? screen.getHeight() - margin - height : margin;
      Rectangle2D covered = game.createIntersection(new Rectangle2D.Double(left, top, width, height));
      double area = covered.isEmpty() ? 0 : covered.getWidth() * covered.getHeight();
      if (area < least - 1) {
        least = area;
        best = one;
      }
    }
    return best;
  }

  /** What the newest map shows: its picture, the player's room, and whether that room is another than before. */
  private void take(LeapMap map) {
    int[] now = map.nowAt();
    if (room == null || now[0] != room[0] || now[1] != room[1] || map.rooms() > rooms)
      cameIn = drawn;
    picture = map.drawn();
    room = now;
    cut = map.cutFrom();
    rooms = map.rooms();
    madeFrom = map;
    takenAt = map.tick();
    taken = drawn;
  }

  private static Color with(Color colour, float alpha) {
    return new Color(colour.getRed(), colour.getGreen(), colour.getBlue(), Math.max(0, Math.min(255, Math.round(alpha * 255))));
  }
}
