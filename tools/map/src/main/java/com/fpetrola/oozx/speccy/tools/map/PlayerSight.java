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
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.List;

/**
 * A sight on the player, the way films follow what they track: a ring that turns, corners around the
 * player, and what the game keeps of where the player is; behind, the trail the player left. It closes in
 * when the player is first seen and each time they come into a room, and follows them with a little
 * delay. It is drawn over the window, after the scaler, from what the map that follows the game saw -so
 * only while a map is following one-.
 */
@dev.crystal.plugins.api.Offers(value = "The screen/Player sight", description = "A sight on the player and the trail they leave, while the map follows the game", icon = "focus-2")
public class PlayerSight implements ScreenEffect {
  /** How far the player has to move in a frame for it to be another room, or another place: the sight closes in again. */
  private static final double LEAP = 40;
  /** Frames the sight takes to close in. */
  private static final int CLOSING = 18;
  private static final Color SIGHT = new Color(0x3F, 0xE0, 0xFF), TRAIL = new Color(0xFF, 0xB0, 0x20);

  private static final Color PATHS = new Color(0xB8, 0xC8, 0xFF);
  /** How many places are remembered of each room: enough for minutes in it. */
  private static final int REMEMBERED = 4000;

  private boolean sight = true, trail = true, paths = true;
  /** Where the player went in each room, by what its cells held: the middles, with a gap -NaN- where they leapt. */
  private final java.util.Map<Long, java.util.ArrayDeque<double[]>> wentIn = new java.util.HashMap<>();
  private double trailSeconds = 3;

  /** Where the sight is now, catching up with the player: middle and half sizes, in pixels of the screen. */
  private double x, y, halfWide, halfHigh;
  private long lastFrame = -1, closingFrom, lastChange;
  private int drawn;

  @Override
  public String label() {
    return "Player sight";
  }

  @Override
  public When when() {
    return When.ON_THE_SCREEN;
  }

  @Override
  public boolean isTransparent() {
    return !sight && !trail && !paths;
  }

  @Override
  public List<Knob> knobs() {
    return List.of(
        Knob.switching("player.sight", "Sight on the player", "A ring and corners that follow the player, while the map follows the game.", "Player", true,
            () -> sight, value -> sight = (Boolean) value),
        Knob.switching("player.trail", "Player's trail", "Where the player went in the last seconds, fading.", "Player", true,
            () -> trail, value -> trail = (Boolean) value),
        Knob.switching("player.paths", "Paths in the room", "Everywhere the player went in the room they are in, each time they were in it, faint.", "Player", true,
            () -> paths, value -> paths = (Boolean) value),
        Knob.number("player.trail.seconds", "Trail seconds", "How long the trail lasts.", "Player", 0.5, 10, 0.5, 3,
            () -> trailSeconds, value -> trailSeconds = ((Number) value).doubleValue()));
  }

  @Override
  public BufferedImage apply(BufferedImage picture, ScreenContext context) {
    List<Sighting.Seen> seen = Sighting.all();
    if (seen.isEmpty()) {
      lastFrame = -1;
      wentIn.clear();
      return picture;
    }
    drawn++;
    Sighting.Seen now = seen.get(seen.size() - 1);
    if (now.frame() != lastFrame) {
      boolean leapt = lastFrame < 0 || Math.hypot(now.middleX() - x, now.middleY() - y) > LEAP;
      if (leapt) {
        x = now.middleX();
        y = now.middleY();
        halfWide = now.width() / 2.0;
        halfHigh = now.height() / 2.0;
        closingFrom = drawn;
      }
      lastFrame = now.frame();
      lastChange = System.nanoTime();
      remember(now, leapt);
    }
    // still for a second and more: the game is paused, or the player is gone; the sight fades
    double stale = (System.nanoTime() - lastChange) / 1e9;
    float fade = (float) Math.max(0, Math.min(1, 2 - stale));
    if (fade <= 0)
      return picture;
    x += (now.middleX() - x) * 0.3;
    y += (now.middleY() - y) * 0.3;
    halfWide += (now.width() / 2.0 - halfWide) * 0.3;
    halfHigh += (now.height() / 2.0 - halfHigh) * 0.3;

    Graphics2D g = picture.createGraphics();
    try {
      g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
      g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
      double[] placing = Sighting.placing(picture.getWidth(), picture.getHeight());
      g.scale(placing[0], placing[1]);
      g.translate(placing[2], placing[3]);
      if (paths)
        paths(g, now);
      if (trail)
        trail(g, seen, fade);
      if (sight)
        sight(g, now, fade);
    } finally {
      g.dispose();
    }
    return picture;
  }

  /** One more place the player went in their room; a gap first when they leapt there. */
  private void remember(Sighting.Seen now, boolean leapt) {
    if (now.room() < 0)
      return;
    java.util.ArrayDeque<double[]> went = wentIn.computeIfAbsent(now.room(), room -> new java.util.ArrayDeque<>());
    double[] last = went.peekLast();
    if (leapt && last != null && !Double.isNaN(last[0]))
      went.add(new double[]{Double.NaN, Double.NaN});
    else if (last != null && last[0] == now.middleX() && last[1] == now.middleY())
      return;
    went.add(new double[]{now.middleX(), now.middleY()});
    while (went.size() > REMEMBERED)
      went.removeFirst();
  }

  /** Everywhere the player went in the room they are in, faint, as one line broken where they leapt. */
  private void paths(Graphics2D g, Sighting.Seen now) {
    java.util.ArrayDeque<double[]> went = wentIn.get(now.room());
    if (now.room() < 0 || went == null || went.size() < 2)
      return;
    java.awt.geom.Path2D.Double line = new java.awt.geom.Path2D.Double();
    List<double[]> piece = new java.util.ArrayList<>();
    double[] before = null;
    for (double[] at : went) {
      if (Double.isNaN(at[0]) || before != null && Math.hypot(at[0] - before[0], at[1] - before[1]) > LEAP) {
        draw(line, piece);
        piece.clear();
      }
      if (!Double.isNaN(at[0]))
        piece.add(at);
      before = Double.isNaN(at[0]) ? null : at;
    }
    draw(line, piece);
    g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
    g.setColor(with(PATHS, 0.08f));
    g.draw(line);
    g.setStroke(new BasicStroke(0.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
    g.setColor(with(PATHS, 0.35f));
    g.draw(line);
  }

  /** A piece of the paths, smooth, onto the line. */
  private static void draw(java.awt.geom.Path2D.Double line, List<double[]> piece) {
    List<double[]> curve = smooth(piece);
    for (int at = 0; at < curve.size(); at++)
      if (at == 0)
        line.moveTo(curve.get(at)[0], curve.get(at)[1]);
      else
        line.lineTo(curve.get(at)[0], curve.get(at)[1]);
  }

  /** The middles the player went through since they last leapt, the newest brightest and widest. */
  private void trail(Graphics2D g, List<Sighting.Seen> seen, float fade) {
    long newest = seen.get(seen.size() - 1).frame(), oldest = newest - Math.round(trailSeconds * 50);
    int from = seen.size() - 1;
    while (from > 0 && seen.get(from - 1).frame() >= oldest
        && Math.hypot(seen.get(from).middleX() - seen.get(from - 1).middleX(), seen.get(from).middleY() - seen.get(from - 1).middleY()) <= LEAP)
      from--;
    List<double[]> went = new java.util.ArrayList<>();
    for (int at = from; at < seen.size(); at++)
      went.add(new double[]{seen.get(at).middleX(), seen.get(at).middleY(), (newest - seen.get(at).frame()) / (double) Math.max(1, newest - oldest)});
    List<double[]> curve = smooth(went);
    for (int at = 1; at < curve.size(); at++) {
      double[] before = curve.get(at - 1), after = curve.get(at);
      double age = after[2];
      float alpha = (float) Math.max(0, 1 - age) * fade;
      if (alpha <= 0)
        continue;
      Line2D step = new Line2D.Double(before[0], before[1], after[0], after[1]);
      g.setStroke(new BasicStroke((float) (3.5 * (1 - age) + 0.5), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
      g.setColor(with(TRAIL, 0.25f * alpha));
      g.draw(step);
      g.setStroke(new BasicStroke((float) (1.2 * (1 - age) + 0.3), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
      g.setColor(with(TRAIL, 0.9f * alpha));
      g.draw(step);
    }
  }

  /** Steps closer than this, in pixels of the screen, are one: the column and the row of a game change on frames of their own, and each step would be a tooth. */
  private static final double STEP = 4;

  /**
   * A line through the places given -x, y and whatever else they carry, as the age- as a smooth curve: the
   * places a step apart kept, the last always, then each corner cut three times (Chaikin), the ends where
   * they were.
   */
  static List<double[]> smooth(List<double[]> places) {
    List<double[]> kept = new java.util.ArrayList<>();
    for (double[] place : places)
      if (kept.isEmpty() || Math.hypot(place[0] - kept.get(kept.size() - 1)[0], place[1] - kept.get(kept.size() - 1)[1]) >= STEP)
        kept.add(place);
    if (!places.isEmpty() && kept.get(kept.size() - 1) != places.get(places.size() - 1))
      kept.add(places.get(places.size() - 1));
    for (int round = 0; round < 3 && kept.size() > 2; round++) {
      List<double[]> cut = new java.util.ArrayList<>();
      cut.add(kept.get(0));
      for (int at = 1; at < kept.size(); at++) {
        double[] one = kept.get(at - 1), other = kept.get(at);
        cut.add(between(one, other, 0.25));
        cut.add(between(one, other, 0.75));
      }
      cut.add(kept.get(kept.size() - 1));
      kept = cut;
    }
    return kept;
  }

  private static double[] between(double[] one, double[] other, double share) {
    double[] at = new double[one.length];
    for (int part = 0; part < one.length; part++)
      at[part] = one[part] + (other[part] - one[part]) * share;
    return at;
  }

  /** A ring of two arcs that turn, a faint whole ring, corners around the player and what the game keeps of them. */
  private void sight(Graphics2D g, Sighting.Seen now, float fade) {
    double closing = Math.min(1, (drawn - closingFrom) / (double) CLOSING), wide = 1 + 1.6 * Math.pow(1 - closing, 2);
    float alpha = fade * (float) (0.35 + 0.65 * closing);
    double radius = (Math.max(halfWide, halfHigh) + 5) * wide, turn = drawn * 3.0;
    Ellipse2D whole = new Ellipse2D.Double(x - radius, y - radius, radius * 2, radius * 2);
    glow(g, whole, 0.6f, 0.25f * alpha);
    for (int arc = 0; arc < 2; arc++)
      glow(g, new Arc2D.Double(x - radius, y - radius, radius * 2, radius * 2, turn + arc * 180, 110, Arc2D.OPEN), 1.1f, alpha);
    for (int tick = 0; tick < 4; tick++) {
      double angle = Math.toRadians(tick * 90 - turn * 0.5), cos = Math.cos(angle), sin = Math.sin(angle);
      glow(g, new Line2D.Double(x + cos * (radius + 1.5), y + sin * (radius + 1.5), x + cos * (radius + 4.5), y + sin * (radius + 4.5)), 1f, alpha);
    }
    double left = x - halfWide * wide - 2, right = x + halfWide * wide + 2, top = y - halfHigh * wide - 2, bottom = y + halfHigh * wide + 2, arm = 3.5;
    for (double[] corner : new double[][]{{left, top, 1, 1}, {right, top, -1, 1}, {left, bottom, 1, -1}, {right, bottom, -1, -1}}) {
      glow(g, new Line2D.Double(corner[0], corner[1], corner[0] + arm * corner[2], corner[1]), 1f, alpha);
      glow(g, new Line2D.Double(corner[0], corner[1], corner[0], corner[1] + arm * corner[3]), 1f, alpha);
    }
    label(g, now, radius, closing, alpha);
  }

  /** What the game keeps of the player, on a tag off the ring, that blinks LOCK while the sight closes in. */
  private void label(Graphics2D g, Sighting.Seen now, double radius, double closing, float alpha) {
    String said = closing < 1 ? (drawn / 4 % 2 == 0 ? "LOCK" : "") : String.format("X %03d  Y %03d", now.left(), now.top());
    double fromX = x + radius * 0.7, fromY = y - radius * 0.7, toX = fromX + 8, toY = fromY - 8;
    boolean onTheLeft = toX + 50 > 256;
    if (onTheLeft) {
      fromX = x - radius * 0.7;
      toX = fromX - 8;
    }
    if (toY < 6)
      toY = fromY + 8;
    glow(g, new Line2D.Double(fromX, fromY, toX, toY), 0.8f, alpha);
    if (said.isEmpty())
      return;
    g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 6));
    FontMetrics metrics = g.getFontMetrics();
    double width = metrics.stringWidth(said) + 5, height = 8, left = onTheLeft ? toX - width : toX;
    g.setColor(new Color(0, 0, 0, (int) (150 * alpha)));
    g.fill(new RoundRectangle2D.Double(left, toY - height / 2, width, height, 3, 3));
    g.setStroke(new BasicStroke(0.5f));
    g.setColor(with(SIGHT, 0.8f * alpha));
    g.draw(new RoundRectangle2D.Double(left, toY - height / 2, width, height, 3, 3));
    g.setColor(with(Color.WHITE, alpha));
    g.drawString(said, (float) (left + 2.5), (float) (toY + metrics.getAscent() / 2.0 - 1));
  }

  /** A shape drawn twice: wide and faint, then thin and bright. */
  private static void glow(Graphics2D g, Shape shape, float width, float alpha) {
    g.setStroke(new BasicStroke(width * 3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
    g.setColor(with(SIGHT, 0.2f * alpha));
    g.draw(shape);
    g.setStroke(new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
    g.setColor(with(SIGHT, 0.95f * alpha));
    g.draw(shape);
  }

  private static Color with(Color colour, float alpha) {
    return new Color(colour.getRed(), colour.getGreen(), colour.getBlue(), Math.max(0, Math.min(255, Math.round(alpha * 255))));
  }
}
