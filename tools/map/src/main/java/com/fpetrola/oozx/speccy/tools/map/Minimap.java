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
import java.util.Map;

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

  private boolean shown = true, heated = true;
  /** Where the player spent their time, over the map: transparent where never, blue to yellow to red the longer. */
  private BufferedImage heat;
  private String corner = CORNERS.get(0);
  private double percent = 30, opacity = 85;

  private LeapMap madeFrom;
  private BufferedImage picture;
  private int[] room, cut;
  private List<int[]> fog = List.of();
  private int rooms;
  private double lookX = Double.NaN, lookY, zoom;
  private long drawn, cameIn = -OPENING, taken;
  private int takenAt;
  /** The game what is kept here belongs to. */
  private long generation = Sighting.generation();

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
        Knob.switching("minimap.heat", "Heat", "Where the player spent their time, over the map: blue to yellow to red the longer.", "Minimap", true,
            () -> heated, value -> heated = (Boolean) value),
        Knob.choice("minimap.corner", "Corner", "Which corner of the screen it goes in.", "Minimap", CORNERS, CORNERS.get(0),
            () -> corner, value -> corner = String.valueOf(value)),
        Knob.number("minimap.size", "Size", "How wide it is, as a share of the screen.", "Minimap", 15, 60, 5, 30,
            () -> percent, value -> percent = ((Number) value).doubleValue()),
        Knob.number("minimap.opacity", "Opacity", "How much of the game shows through it.", "Minimap", 30, 100, 5, 85,
            () -> opacity, value -> opacity = ((Number) value).doubleValue()));
  }

  @Override
  public BufferedImage apply(BufferedImage screen, ScreenContext context) {
    return guard.over(screen, this::over);
  }

  private final MapGuard guard = new MapGuard();

  private BufferedImage over(BufferedImage screen) {
    long game = Sighting.generation();
    LeapMap map = Sighting.map();
    if (map == null || game != generation) {
      generation = game;
      picture = null;
      heat = null;
      room = null;
      cut = null;
      cameIn = -OPENING;
      madeFrom = null;
      lookX = Double.NaN;
      if (map == null) return screen;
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
      if (heated && heat != null)
        pen.drawImage(heat, (int) Math.round(originX), (int) Math.round(originY), (int) Math.round(picture.getWidth() * zoom), (int) Math.round(picture.getHeight() * zoom), null);
      pen.setComposite(AlphaComposite.SrcOver);
      fog(pen, originX, originY, alpha);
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
   * The heat over the map, the size of its picture: each square of eight by eight of a room the player
   * spent time in, coloured by how long against the longest anywhere -by its logarithm, so a moment shows
   * as well as minutes-, softened so the squares melt into each other.
   */
  private BufferedImage heat(LeapMap map, int wide, int high) {
    Map<Long, int[]> spent = Sighting.heat(), squares = map.numbered();
    int[] cut = map.cutFrom();
    // a pixel a square, spread to the squares around so a path is a band and not a thread, then let the scaling blur it
    int smallWide = Math.max(1, wide / 8), smallHigh = Math.max(1, high / 8);
    double[] spread = new double[smallWide * smallHigh];
    spent.forEach((number, room) -> {
      int[] at = squares.get(number);
      if (at == null)
        return;
      for (int square = 0; square < room.length; square++) {
        if (room[square] == 0)
          continue;
        int x = (at[0] + square % 32 * 8 - cut[0]) / 8, y = (at[1] + square / 32 * 8 - cut[1]) / 8;
        for (int aside = -1; aside <= 1; aside++)
          for (int above = -1; above <= 1; above++) {
            int nearX = x + aside, nearY = y + above;
            if (nearX < at[0] / 8 || nearY < at[1] / 8 || nearX >= (at[0] + at[2]) / 8 || nearY >= (at[1] + at[3]) / 8 || nearX >= smallWide || nearY >= smallHigh)
              continue;
            spread[nearY * smallWide + nearX] += room[square] * (aside == 0 && above == 0 ? 1 : aside == 0 || above == 0 ? 0.5 : 0.25);
          }
      }
    });
    double longest = 1;
    for (double frames : spread)
      longest = Math.max(longest, frames);
    BufferedImage small = new BufferedImage(smallWide, smallHigh, BufferedImage.TYPE_INT_ARGB);
    for (int at = 0; at < spread.length; at++)
      if (spread[at] > 0)
        small.setRGB(at % smallWide, at / smallWide, warm(Math.log1p(spread[at]) / Math.log1p(longest)));
    BufferedImage smooth = new BufferedImage(wide, high, BufferedImage.TYPE_INT_ARGB);
    Graphics2D pen = smooth.createGraphics();
    pen.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
    pen.drawImage(small, 0, 0, small.getWidth() * 8, small.getHeight() * 8, null);
    pen.dispose();
    return smooth;
  }

  /** From a cool see-through blue for a moment to an opaque red for the longest, through yellow. */
  private static int warm(double warmth) {
    float hue = (float) (0.62 - 0.62 * warmth);
    int rgb = Color.HSBtoRGB(hue, 0.95f, 1f) & 0xffffff, alpha = (int) Math.round(110 + 140 * warmth);
    return alpha << 24 | rgb;
  }

  /** The squares likely to lie beyond an open side, not walked yet: dashed, misty, with a question mark that breathes. */
  private void fog(Graphics2D pen, double originX, double originY, float alpha) {
    float breath = (float) (0.75 + 0.25 * Math.sin(drawn * 0.08));
    for (int[] square : fog) {
      double inset = Math.min(square[2], square[3]) * zoom * 0.06;
      RoundRectangle2D at = new RoundRectangle2D.Double(originX + square[0] * zoom + inset, originY + square[1] * zoom + inset,
          square[2] * zoom - inset * 2, square[3] * zoom - inset * 2, inset * 2, inset * 2);
      pen.setPaint(new GradientPaint((float) at.getX(), (float) at.getY(), with(FRAME, 0.10f * alpha * breath),
          (float) at.getMaxX(), (float) at.getMaxY(), with(Color.WHITE, 0.03f * alpha)));
      pen.fill(at);
      pen.setStroke(new BasicStroke(1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{3f, 3f}, (float) (drawn * 0.3)));
      pen.setColor(with(FRAME, 0.35f * alpha * breath));
      pen.draw(at);
      double size = Math.min(at.getWidth(), at.getHeight()) * 0.45;
      if (size >= 6) {
        pen.setFont(new Font(Font.SANS_SERIF, Font.BOLD, (int) Math.round(size)));
        FontMetrics metrics = pen.getFontMetrics();
        pen.setColor(with(FRAME, 0.45f * alpha * breath));
        pen.drawString("?", (float) (at.getCenterX() - metrics.stringWidth("?") / 2.0), (float) (at.getCenterY() + metrics.getAscent() * 0.35));
      }
    }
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
    // all of it is worked out first: a map that fails half way leaves what was shown as it was, not half of each
    int[] now = map.nowAt();
    BufferedImage newPicture = map.drawn();
    var newFog = map.unexplored();
    var newHeat = heat(map, newPicture.getWidth(), newPicture.getHeight());
    int[] newCut = map.cutFrom();
    int newRooms = map.rooms();
    var tick = map.tick();
    if (room == null || now[0] != room[0] || now[1] != room[1] || newRooms > rooms)
      cameIn = drawn;
    picture = newPicture;
    fog = newFog;
    heat = newHeat;
    room = now;
    cut = newCut;
    rooms = newRooms;
    madeFrom = map;
    takenAt = tick;
    taken = drawn;
  }

  private static Color with(Color colour, float alpha) {
    return new Color(colour.getRed(), colour.getGreen(), colour.getBlue(), Math.max(0, Math.min(255, Math.round(alpha * 255))));
  }
}
