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
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.List;

/**
 * A sight on the player, the way films follow what they track: a ring that turns, corners around the
 * player, and what the game keeps of where the player is; behind, the trail the player left. It closes in
 * when the player is first seen and each time they come into a room, and follows them with a little
 * delay. It is drawn over the window, after the scaler, from what the map that follows the game saw -so
 * only while a map is following one-.
 * <p>
 * Its colour, its shape and a tag tell how sure it is that it is the player ({@link Certainty}): looked for, a broken
 * orange ring that a radar sweeps, with the corners open and nothing else, as all the rest would be of a cell that may be
 * anybody's; to check, a whole yellow ring and a closed frame; sure, the one of always, that closes in as it gets there.
 */
@dev.crystal.plugins.api.Offers(value = "The screen/Player sight", description = "A sight on the player and the trail they leave, while the map follows the game", icon = "focus-2")
public class PlayerSight implements ScreenEffect {
  /** How far the player has to move in a frame for it to be another room, or another place: the sight closes in again. */
  private static final double LEAP = 40;
  /** Frames the sight takes to close in. */
  private static final int CLOSING = 18;
  private static final Color SIGHT = new Color(0x3F, 0xE0, 0xFF), LOOKED_FOR = new Color(0xFF, 0x6A, 0x2B), DOUBTED = new Color(0xFF, 0xE8, 0x3A), TRAIL = new Color(0xFF, 0xB0, 0x20);

  private static final Color PATHS = new Color(0xB8, 0xC8, 0xFF), RULERS = new Color(0x7C, 0xFF, 0xB2), VISITS = new Color(0xFF, 0x6F, 0xD8);
  /** How many places are remembered of each room: enough for minutes in it. */
  private static final int REMEMBERED = 4000;

  private boolean sight = true, trail = true, paths = true;
  /** What is shown around the ring, each on its own: the game's numbers, rulers along the room, the way the player goes, how much of the room they went over, and where the unknown lies. */
  private boolean numbers, card = true, rulers = true, heading = true, explored = true, unknown = true;
  /** How fast the player goes, in pixels of the screen a frame, caught up with a little delay. */
  private double goingX, goingY;
  /** The squares of eight by eight the player went over in each room, and how many times they came into it. */
  private final java.util.Map<Long, java.util.BitSet> wentOver = new java.util.HashMap<>();
  private final java.util.Map<Long, Integer> cameInto = new java.util.HashMap<>();
  private long inRoom = Long.MIN_VALUE;
  /** Where the nearest square of the fog is from the player, as an angle; NaN when there is none. */
  private double towardsTheUnknown = Double.NaN;
  private long unknownAt = -100;
  /** Where the player went in each room, by what its cells held: the middles, with a gap -NaN- where they leapt. */
  private final java.util.Map<Long, RoomPaths> wentIn = new java.util.HashMap<>();
  private double trailSeconds = 3;

  /** Where the sight is now, catching up with the player: middle and half sizes, in pixels of the screen. */
  private double x, y, halfWide, halfHigh;
  private long lastFrame = -1, closingFrom, lastChange;
  private int drawn;
  /** How sure the player was in the last picture, and the colour of the sight for it. */
  private Certainty certainty = Certainty.SEARCHING;
  private Color colour = LOOKED_FOR;
  /** The game what is kept here belongs to. */
  private long generation = Sighting.generation();

  /** How many rooms the player was seen going into in this game. */
  int roomsGoneInto() {
    return wentIn.size();
  }

  /** How many frames the player was followed in this game. */
  long framesPlayed() {
    return played;
  }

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

  /** The key of the knob that has the map take the player's cells found by colour. */
  static final String TAKE_THE_COLOURS = "player.colours";
  private volatile boolean takeTheColours;

  @Override
  public List<Knob> knobs() {
    return List.of(
        Knob.switching("player.sight", "Sight on the player", "A ring and corners that follow the player, while the map follows the game.", "Player", true,
            () -> sight, value -> sight = (Boolean) value),
        Knob.switching("player.trail", "Player's trail", "Where the player went in the last seconds, fading.", "Player", true,
            () -> trail, value -> trail = (Boolean) value),
        Knob.switching("player.paths", "Paths in the room", "Everywhere the player went in the room they are in, each time they were in it, faint.", "Player", true,
            () -> paths, value -> paths = (Boolean) value),
        Knob.switching("player.numbers", "Numbers by the sight", "The column and the row as the game keeps them, on a tag off the ring.", "Player", false,
            () -> numbers, value -> numbers = (Boolean) value),
        Knob.switching("player.card", "Card by the sight", "YOU, and one thing at a time of what was gathered of the player: how far they went, how fast, how long in this room, the rooms found.", "Player", true,
            () -> card, value -> card = (Boolean) value),
        Knob.switching("player.rulers", "Rulers", "Rulers along the bottom and the left of the room, with where the player is on each.", "Player", true,
            () -> rulers, value -> rulers = (Boolean) value),
        Knob.switching("player.heading", "Heading", "An arc on the ring the way the player goes, longer the faster.", "Player", true,
            () -> heading, value -> heading = (Boolean) value),
        Knob.switching("player.explored", "Room gone over", "An outer ring that fills with how much of the room the player went over, and a dot for each time they came into it.", "Player", true,
            () -> explored, value -> explored = (Boolean) value),
        Knob.switching("player.unknown", "Towards the unknown", "A mark on the ring pointing to the nearest place on the map not walked yet.", "Player", true,
            () -> unknown, value -> unknown = (Boolean) value),
        Knob.switching(TAKE_THE_COLOURS, "Use the X/Y found by colours", "When the colours found the player's cells, the map follows those instead of its own pick.", "Player", false,
            () -> takeTheColours, value -> takeTheColours = (Boolean) value),
        Knob.number("player.trail.seconds", "Trail seconds", "How long the trail lasts.", "Player", 0.5, 10, 0.5, 3,
            () -> trailSeconds, value -> trailSeconds = ((Number) value).doubleValue()));
  }

  @Override
  public BufferedImage apply(BufferedImage picture, ScreenContext context) {
    return guard.over(picture, this::over);
  }

  private final MapGuard guard = new MapGuard();

  /** Whether the sight is closing in on the player. */
  boolean closingIn() {
    return drawn - closingFrom < CLOSING;
  }

  /** What is told beside the sight of how sure it is; nothing when it is. */
  static String tag(Certainty certainty) {
    return switch (certainty) {
      case SEARCHING -> "SEARCHING";
      case TO_CHECK -> "TO CHECK";
      case SURE -> "";
    };
  }

  private static Color colourOf(Certainty certainty) {
    return switch (certainty) {
      case SEARCHING -> LOOKED_FOR;
      case TO_CHECK -> DOUBTED;
      case SURE -> SIGHT;
    };
  }

  private BufferedImage over(BufferedImage picture) {
    // the game first: what is seen after it can only be of it or of a later one, never the other way round
    long game = Sighting.generation();
    List<Sighting.Seen> seen = Sighting.all();
    if (seen.isEmpty() || game != generation) {
      generation = game;
      lastFrame = -1;
      roomSince = 0;
      towardsTheUnknown = Double.NaN;
      java.util.Arrays.fill(speeds, 0);
      speedAt = 0;
      wentIn.clear();
      wentOver.clear();
      cameInto.clear();
      distance = 0;
      played = 0;
      inRoom = Long.MIN_VALUE;
      if (seen.isEmpty()) return picture;
    }
    drawn++;
    Certainty known = Sighting.certainty();
    if (known != certainty) {
      if (known == Certainty.SURE)
        closingFrom = drawn;
      certainty = known;
      colour = colourOf(known);
    }
    boolean looking = known == Certainty.SEARCHING;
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
      Sighting.Seen before = seen.size() > 1 ? seen.get(seen.size() - 2) : now;
      double stepX = leapt ? 0 : now.middleX() - before.middleX(), stepY = leapt ? 0 : now.middleY() - before.middleY();
      goingX += (stepX - goingX) * 0.15;
      distance += Math.hypot(stepX, stepY);
      played++;
      speeds[speedAt] = Math.hypot(stepX, stepY);
      speedAt = (speedAt + 1) % SPEEDS;
      goingY += (stepY - goingY) * 0.15;
      if (now.room() >= 0) {
        if (now.room() != inRoom) {
          cameInto.merge(now.room(), 1, Integer::sum);
          roomSince = played;
        }
        inRoom = now.room();
        java.util.BitSet over = wentOver.computeIfAbsent(now.room(), room -> new java.util.BitSet());
        for (int line = now.top(); line < now.top() + Math.max(1, now.height()); line += 8)
          for (int column = now.left(); column < now.left() + Math.max(1, now.width()); column += 8)
            if (line >= 0 && line < 192 && column >= 0 && column < 256)
              over.set(line / 8 * 32 + column / 8);
      }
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
      if (paths && !looking)
        paths(g, now, picture);
      if (trail && !looking)
        trail(g, seen, fade);
      if (sight && looking)
        searching(g, fade);
      else if (sight)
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
    wentIn.computeIfAbsent(now.room(), room -> new RoomPaths(REMEMBERED, LEAP)).went(now.middleX(), now.middleY(), leapt);
  }

  private static final BasicStroke PATH_GLOW = new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND),
      PATH_LINE = new BasicStroke(0.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);

  /** The paths kept of the room the player is in, drawn once onto a picture of their own the size of the window: only new pieces are drawn onto it. */
  private BufferedImage pathsDrawn;
  private RoomPaths pathsOf;
  private int piecesDrawn, letGoesDrawn;
  private java.awt.geom.AffineTransform pathsPlaced;

  /** Everywhere the player went in the room they are in, faint, as one line broken where they leapt: what is behind drawn once and kept, only the last piece drawn each time. */
  private void paths(Graphics2D g, Sighting.Seen now, BufferedImage picture) {
    RoomPaths went = wentIn.get(now.room());
    if (now.room() < 0 || went == null || went.places() < 2)
      return;
    java.awt.geom.AffineTransform placed = g.getTransform();
    boolean again = pathsDrawn == null || pathsDrawn.getWidth() != picture.getWidth() || pathsDrawn.getHeight() != picture.getHeight()
        || pathsOf != went || letGoesDrawn != went.letGoes() || !placed.equals(pathsPlaced);
    if (again) {
      if (pathsDrawn == null || pathsDrawn.getWidth() != picture.getWidth() || pathsDrawn.getHeight() != picture.getHeight())
        pathsDrawn = new BufferedImage(picture.getWidth(), picture.getHeight(), BufferedImage.TYPE_INT_ARGB);
      Graphics2D clear = pathsDrawn.createGraphics();
      clear.setComposite(AlphaComposite.Clear);
      clear.fillRect(0, 0, pathsDrawn.getWidth(), pathsDrawn.getHeight());
      clear.dispose();
      pathsOf = went;
      letGoesDrawn = went.letGoes();
      pathsPlaced = placed;
      piecesDrawn = went.made() - went.since(0).size();
    }
    List<java.awt.geom.Path2D.Double> newer = went.since(piecesDrawn);
    if (!newer.isEmpty()) {
      Graphics2D onto = pathsDrawn.createGraphics();
      onto.setRenderingHints(g.getRenderingHints());
      onto.setTransform(placed);
      java.awt.geom.Path2D.Double line = new java.awt.geom.Path2D.Double();
      for (java.awt.geom.Path2D.Double piece : newer)
        line.append(piece, false);
      pathLines(onto, line);
      onto.dispose();
      piecesDrawn = went.made();
    }
    java.awt.geom.AffineTransform around = g.getTransform();
    g.setTransform(new java.awt.geom.AffineTransform());
    g.drawImage(pathsDrawn, 0, 0, null);
    g.setTransform(around);
    java.awt.geom.Path2D.Double walking = went.walking();
    if (walking != null)
      pathLines(g, walking);
  }

  private static void pathLines(Graphics2D g, java.awt.Shape line) {
    g.setStroke(PATH_GLOW);
    g.setColor(with(PATHS, 0.08f));
    g.draw(line);
    g.setStroke(PATH_LINE);
    g.setColor(with(PATHS, 0.35f));
    g.draw(line);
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
    // the steps go in runs of the same width and brightness, each run one line: a stroke for each of a few widths, made once
    java.awt.geom.Path2D.Double run = null;
    int runLevel = -1;
    for (int at = 1; at < curve.size(); at++) {
      double[] before = curve.get(at - 1), after = curve.get(at);
      double age = Math.min(1, Math.max(0, after[2])); // the machine may count its frames again from the start
      int level = (int) Math.round((1 - age) * fade * (LEVELS - 1));
      if (level != runLevel && run != null)
        trailRun(g, run, runLevel);
      if (level != runLevel || run == null) {
        run = new java.awt.geom.Path2D.Double();
        run.moveTo(before[0], before[1]);
        runLevel = level;
      }
      run.lineTo(after[0], after[1]);
    }
    if (run != null)
      trailRun(g, run, runLevel);
  }

  /** How many widths and brightnesses the trail is drawn in, from gone to the newest. */
  private static final int LEVELS = 16;
  private static final BasicStroke[] TRAIL_GLOW = new BasicStroke[LEVELS], TRAIL_LINE = new BasicStroke[LEVELS];

  static {
    for (int level = 0; level < LEVELS; level++) {
      double young = level / (double) (LEVELS - 1);
      TRAIL_GLOW[level] = new BasicStroke((float) (3.5 * young + 0.5), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
      TRAIL_LINE[level] = new BasicStroke((float) (1.2 * young + 0.3), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
    }
  }

  private static void trailRun(Graphics2D g, java.awt.Shape run, int level) {
    if (level <= 0)
      return;
    float alpha = level / (float) (LEVELS - 1);
    g.setStroke(TRAIL_GLOW[level]);
    g.setColor(with(TRAIL, 0.25f * alpha));
    g.draw(run);
    g.setStroke(TRAIL_LINE[level]);
    g.setColor(with(TRAIL, 0.9f * alpha));
    g.draw(run);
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

  /** A broken ring that turns, a radar sweeping it and corners that open and close: whoever this is may not be the player. */
  private void searching(Graphics2D g, float alpha) {
    double radius = Math.max(halfWide, halfHigh) + 7, turn = drawn * 5.5, sweep = -drawn * 4.5;
    int wedges = 16;
    for (int wedge = 0; wedge < wedges; wedge++) {
      g.setColor(with(colour, 0.4f * alpha * (1 - wedge / (float) wedges)));
      g.fill(new Arc2D.Double(x - radius, y - radius, radius * 2, radius * 2, sweep + wedge * 6, 6, Arc2D.PIE));
    }
    double ahead = Math.toRadians(sweep);
    glow(g, new Line2D.Double(x, y, x + Math.cos(ahead) * radius, y - Math.sin(ahead) * radius), 0.7f, alpha);
    for (int piece = 0; piece < 9; piece++)
      glow(g, new Arc2D.Double(x - radius, y - radius, radius * 2, radius * 2, turn + piece * 40, 20, Arc2D.OPEN), 1.2f, alpha);
    corners(g, 6 + 2 * Math.sin(drawn * 0.08), 1, alpha);
    tag(g, y + radius + 6, y - radius - 6, alpha);
  }

  /** The four corners around the player, this far from them. */
  private void corners(Graphics2D g, double off, double wide, float alpha) {
    double left = x - halfWide * wide - off, right = x + halfWide * wide + off, top = y - halfHigh * wide - off, bottom = y + halfHigh * wide + off, arm = 3.5;
    for (double[] corner : new double[][]{{left, top, 1, 1}, {right, top, -1, 1}, {left, bottom, 1, -1}, {right, bottom, -1, -1}}) {
      glow(g, new Line2D.Double(corner[0], corner[1], corner[0] + arm * corner[2], corner[1]), 1f, alpha);
      glow(g, new Line2D.Double(corner[0], corner[1], corner[0], corner[1] + arm * corner[3]), 1f, alpha);
    }
  }

  private static final Font TAG = new Font(Font.SANS_SERIF, Font.BOLD, 6);

  /** How sure it is, in a word under the sight, or over it where there is no room. */
  private void tag(Graphics2D g, double under, double over, float alpha) {
    String told = tag(certainty);
    if (told.isEmpty())
      return;
    FontMetrics metrics = g.getFontMetrics(TAG);
    double width = metrics.stringWidth(told) + 7, height = 9;
    double left = Math.max(1, Math.min(255 - width, x - width / 2)), top = under + height > 191 ? over - height : under;
    RoundRectangle2D shape = new RoundRectangle2D.Double(left, top, width, height, 4, 4);
    g.setColor(new Color(0, 0, 0, Math.round(200 * alpha)));
    g.fill(shape);
    g.setStroke(new BasicStroke(0.6f));
    g.setColor(with(colour, 0.9f * alpha));
    g.draw(shape);
    g.setFont(TAG);
    g.drawString(told, (float) (left + 3.5), (float) (top + height / 2 + metrics.getAscent() * 0.36));
  }

  /** A ring of two arcs that turn, a faint whole ring, corners around the player and what the game keeps of them. */
  private void sight(Graphics2D g, Sighting.Seen now, float fade) {
    double closing = Math.min(1, (drawn - closingFrom) / (double) CLOSING), wide = 1 + 1.6 * Math.pow(1 - closing, 2);
    float alpha = fade * (float) (0.35 + 0.65 * closing);
    double radius = (Math.max(halfWide, halfHigh) + 5) * wide, turn = drawn * 3.0;
    Ellipse2D whole = new Ellipse2D.Double(x - radius, y - radius, radius * 2, radius * 2);
    boolean sure = certainty == Certainty.SURE;
    glow(g, whole, sure ? 0.6f : 1.1f, sure ? 0.25f * alpha : alpha);
    for (int arc = 0; arc < 2 && sure; arc++)
      glow(g, new Arc2D.Double(x - radius, y - radius, radius * 2, radius * 2, turn + arc * 180, 110, Arc2D.OPEN), 1.1f, alpha);
    for (int tick = 0; tick < 4; tick++) {
      double angle = Math.toRadians(tick * 90 - (sure ? turn * 0.5 : 0)), cos = Math.cos(angle), sin = Math.sin(angle);
      glow(g, new Line2D.Double(x + cos * (radius + 1.5), y + sin * (radius + 1.5), x + cos * (radius + 4.5), y + sin * (radius + 4.5)), 1f, alpha);
    }
    if (sure)
      corners(g, 2, wide, alpha);
    else {
      // the corners closed: a frame that beats slowly
      double beat = 0.5 + 0.5 * Math.sin(drawn * 0.08), off = 2 + beat, across = halfWide * wide + off, down = halfHigh * wide + off;
      glow(g, new RoundRectangle2D.Double(x - across, y - down, across * 2, down * 2, 3, 3), 0.9f, alpha * (float) (0.7 + 0.3 * beat));
    }
    Rectangle2D zone = zone();
    if (rulers)
      rulers(g, zone, alpha);
    if (heading)
      heading(g, radius, alpha);
    if (explored)
      explored(g, now, zone, radius, alpha);
    if (unknown)
      unknown(g, now, radius, alpha);
    label(g, now, radius, closing, alpha);
    double around = explored && now.room() >= 0 ? 17 : 7;
    tag(g, y + radius + around, y - radius - around, alpha);
  }

  /** Where the game is played, in pixels of the screen, as the map has it; the whole screen while it has nothing. */
  private static Rectangle2D zone() {
    LeapMap map = Sighting.map();
    if (map == null)
      return new Rectangle2D.Double(0, 0, 256, 192);
    int[] cut = map.cutFrom(), room = map.nowAt();
    return new Rectangle2D.Double(cut[0], cut[1], room[2], room[3]);
  }

  /** Rulers along the bottom and the left of the room, a tick every two squares, a mark where the player is on each and a faint line to it. */
  private void rulers(Graphics2D g, Rectangle2D zone, float alpha) {
    double bottom = zone.getMaxY() - 1.5, left = zone.getX() + 1.5;
    g.setStroke(new BasicStroke(0.5f));
    g.setColor(with(RULERS, 0.25f * alpha));
    g.draw(new Line2D.Double(zone.getX(), bottom, zone.getMaxX(), bottom));
    g.draw(new Line2D.Double(left, zone.getY(), left, zone.getMaxY()));
    for (double along = zone.getX(); along <= zone.getMaxX(); along += 16)
      g.draw(new Line2D.Double(along, bottom, along, bottom - 2));
    for (double along = zone.getY(); along <= zone.getMaxY(); along += 16)
      g.draw(new Line2D.Double(left, along, left + 2, along));
    g.setStroke(new BasicStroke(0.4f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1f, new float[]{1.5f, 2.5f}, 0));
    g.setColor(with(RULERS, 0.18f * alpha));
    g.draw(new Line2D.Double(x, y + halfHigh + 3, x, bottom - 3));
    g.draw(new Line2D.Double(left + 3, y, x - halfWide - 3, y));
    java.awt.geom.Path2D.Double mark = new java.awt.geom.Path2D.Double();
    mark.moveTo(x, bottom - 3.5);
    mark.lineTo(x - 2.5, bottom);
    mark.lineTo(x + 2.5, bottom);
    mark.closePath();
    mark.moveTo(left + 3.5, y);
    mark.lineTo(left, y - 2.5);
    mark.lineTo(left, y + 2.5);
    mark.closePath();
    g.setColor(with(RULERS, 0.9f * alpha));
    g.fill(mark);
  }

  /** An arc on the ring the way the player goes, the longer and brighter the faster, with a chevron at its middle. */
  private void heading(Graphics2D g, double radius, float alpha) {
    double speed = Math.hypot(goingX, goingY);
    if (speed < 0.15)
      return;
    double angle = Math.toDegrees(Math.atan2(-goingY, goingX)), span = Math.min(120, 25 + speed * 30);
    float strength = (float) Math.min(1, speed / 2) * alpha;
    g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
    g.setColor(with(TRAIL, 0.85f * strength));
    g.draw(new Arc2D.Double(x - radius - 2, y - radius - 2, radius * 2 + 4, radius * 2 + 4, angle - span / 2, span, Arc2D.OPEN));
    double towards = Math.atan2(goingY, goingX), tip = radius + 6, cos = Math.cos(towards), sin = Math.sin(towards);
    java.awt.geom.Path2D.Double chevron = new java.awt.geom.Path2D.Double();
    chevron.moveTo(x + cos * (tip - 2.5) - sin * 2.5, y + sin * (tip - 2.5) + cos * 2.5);
    chevron.lineTo(x + cos * tip, y + sin * tip);
    chevron.lineTo(x + cos * (tip - 2.5) + sin * 2.5, y + sin * (tip - 2.5) - cos * 2.5);
    g.draw(chevron);
  }

  /** An outer ring of segments lit as much of the room as the player went over, and under the ring a dot for each time they came into it. */
  private void explored(Graphics2D g, Sighting.Seen now, Rectangle2D zone, double radius, float alpha) {
    java.util.BitSet over = wentOver.get(now.room());
    if (now.room() < 0 || over == null)
      return;
    int squares = (int) Math.max(1, Math.round(zone.getWidth() / 8) * Math.round(zone.getHeight() / 8));
    // a player goes over a share of a room, never all of it: a third of it is the whole ring
    double share = Math.min(1, over.cardinality() * 3.0 / squares);
    int segments = 24, lit = (int) Math.round(share * segments);
    double outer = radius + 9;
    // a dark track all round, so the ring shows on any room
    g.setStroke(new BasicStroke(3.4f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
    g.setColor(new Color(0, 0, 0, Math.round(140 * alpha)));
    g.draw(new Ellipse2D.Double(x - outer, y - outer, outer * 2, outer * 2));
    for (int segment = 0; segment < segments; segment++) {
      Arc2D piece = new Arc2D.Double(x - outer, y - outer, outer * 2, outer * 2, 90 - segment * 15.0 - 1.5, -12, Arc2D.OPEN);
      if (segment < lit) {
        // from green through yellow to orange as the room is gone over
        Color colour = new Color(Color.HSBtoRGB((float) (0.40 - 0.32 * segment / (segments - 1.0)), 0.85f, 1f));
        g.setStroke(new BasicStroke(4.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
        g.setColor(with(colour, 0.3f * alpha));
        g.draw(piece);
        g.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
        g.setColor(with(colour, 0.95f * alpha));
      } else {
        g.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND));
        g.setColor(with(Color.WHITE, 0.22f * alpha));
      }
      g.draw(piece);
    }
    int times = cameInto.getOrDefault(now.room(), 1), shown = Math.min(times, 9);
    for (int dot = 0; dot < shown; dot++) {
      double at = x + (dot - (shown - 1) / 2.0) * 4;
      g.setColor(with(dot == shown - 1 ? Color.WHITE : VISITS, 0.95f * alpha));
      g.fill(new Ellipse2D.Double(at - 1.3, y + outer + 3, 2.6, 2.6));
    }
  }

  /** A mark outside the ring pointing to the nearest place on the map not walked yet, that breathes. */
  private void unknown(Graphics2D g, Sighting.Seen now, double radius, float alpha) {
    LeapMap map = Sighting.map();
    if (map == null)
      return;
    if (drawn - unknownAt >= 25) {
      unknownAt = drawn;
      int[] room = map.nowAt(), cut = map.cutFrom();
      double fromX = room[0] + now.middleX() - cut[0], fromY = room[1] + now.middleY() - cut[1], nearest = Double.MAX_VALUE;
      towardsTheUnknown = Double.NaN;
      for (int[] square : map.unexplored()) {
        double toX = square[0] + square[2] / 2.0 - fromX, toY = square[1] + square[3] / 2.0 - fromY, far = Math.hypot(toX, toY);
        if (far < nearest) {
          nearest = far;
          towardsTheUnknown = Math.atan2(toY, toX);
        }
      }
    }
    if (Double.isNaN(towardsTheUnknown))
      return;
    float breath = (float) (0.55 + 0.45 * Math.sin(drawn * 0.12));
    double cos = Math.cos(towardsTheUnknown), sin = Math.sin(towardsTheUnknown), base = radius + 13, tip = base + 5;
    java.awt.geom.Path2D.Double mark = new java.awt.geom.Path2D.Double();
    mark.moveTo(x + cos * tip, y + sin * tip);
    mark.lineTo(x + cos * base - sin * 2.8, y + sin * base + cos * 2.8);
    mark.lineTo(x + cos * (base + 1.5), y + sin * (base + 1.5));
    mark.lineTo(x + cos * base + sin * 2.8, y + sin * base - cos * 2.8);
    mark.closePath();
    g.setColor(with(Color.WHITE, 0.25f * alpha * breath));
    g.setStroke(new BasicStroke(2f));
    g.draw(mark);
    g.setColor(with(new Color(0xC0, 0x9C, 0xFF), 0.9f * alpha * breath));
    g.fill(mark);
  }

  /**
   * A card off the ring, joined to it by a line: YOU, then one thing at a time of what was gathered of the
   * player -how far they went, how fast, how long in this room, how many rooms they found, how many times
   * they came into this one-, each for a few seconds, and under it how fast they went lately, as a line.
   * LOCK blinks on it while the sight closes in, and it asks -YOU?- while it is to check; the game's numbers go on it too when asked for.
   */
  private void label(Graphics2D g, Sighting.Seen now, double radius, double closing, float alpha) {
    if (!card && !numbers && closing >= 1)
      return;
    double fromX = x + radius * 0.7, fromY = y - radius * 0.7, toX = fromX + 8, toY = fromY - 10;
    boolean onTheLeft = toX + 56 > 256;
    if (onTheLeft) {
      fromX = x - radius * 0.7;
      toX = fromX - 8;
    }
    boolean below = toY < 14;
    if (below)
      toY = y + radius * 0.7 + 10;
    glow(g, new Line2D.Double(fromX, below ? y + radius * 0.7 : fromY, toX, toY), 0.8f, alpha);
    Font title = new Font(Font.SANS_SERIF, Font.BOLD, 6), small = new Font(Font.SANS_SERIF, Font.BOLD, 4), plain = new Font(Font.MONOSPACED, Font.BOLD, 5);
    String[] fact = fact(now);
    String head = certainty != Certainty.SURE ? "YOU?" : closing < 1 ? (drawn / 4 % 2 == 0 ? "LOCK" : "") : "YOU";
    String numbered = numbers ? String.format("X %03d  Y %03d", now.left(), now.top()) : null;
    FontMetrics titleMetrics = g.getFontMetrics(title), smallMetrics = g.getFontMetrics(small), plainMetrics = g.getFontMetrics(plain);
    double width = Math.max(44, Math.max(smallMetrics.stringWidth(fact[0]) + plainMetrics.stringWidth(fact[1]) + 8, numbered == null ? 0 : plainMetrics.stringWidth(numbered) + 6));
    double height = card ? 24 + (numbered == null ? 0 : 6) : 9;
    double left = onTheLeft ? toX - width : toX, top = toY - (below ? 0 : height);
    RoundRectangle2D shape = new RoundRectangle2D.Double(left, top, width, height, 4, 4);
    g.setColor(new Color(0, 0, 0, (int) (170 * alpha)));
    g.fill(shape);
    g.setStroke(new BasicStroke(0.5f));
    g.setColor(with(colour, 0.8f * alpha));
    g.draw(shape);
    // a band of the accent down the left, and a dot that beats like a heart
    g.setColor(with(colour, 0.9f * alpha));
    g.fill(new RoundRectangle2D.Double(left + 1.5, top + 2, 1, height - 4, 1, 1));
    double beat = 0.8 + 0.4 * Math.max(0, Math.sin(drawn * 0.2));
    g.setColor(with(TRAIL, alpha));
    g.fill(new Ellipse2D.Double(left + width - 5 - beat, top + 3.5 - beat / 2 + 1, beat * 2, beat * 2));
    g.setFont(title);
    g.setColor(with(Color.WHITE, alpha));
    g.drawString(head, (float) (left + 4), (float) (top + 2 + titleMetrics.getAscent() * 0.85));
    if (!card)
      return;
    float shown = (float) Math.min(1, Math.min(factFor / 12.0, (FACT_FRAMES - factFor) / 12.0)) * alpha;
    g.setFont(small);
    g.setColor(with(RULERS, shown));
    g.drawString(fact[0], (float) (left + 4), (float) (top + 14));
    g.setFont(plain);
    g.setColor(with(Color.WHITE, shown));
    g.drawString(fact[1], (float) (left + width - 3 - plainMetrics.stringWidth(fact[1])), (float) (top + 14));
    // how fast lately, a line from the oldest to now, the top the fastest
    double sparkLeft = left + 4, sparkTop = top + 16.5, sparkWidth = width - 8, sparkHigh = 5;
    double fastest = 0.5;
    for (double one : speeds)
      fastest = Math.max(fastest, one);
    java.awt.geom.Path2D.Double spark = new java.awt.geom.Path2D.Double();
    for (int at = 0; at < SPEEDS; at++) {
      double one = speeds[(speedAt + at) % SPEEDS], px = sparkLeft + sparkWidth * at / (SPEEDS - 1.0), py = sparkTop + sparkHigh - sparkHigh * one / fastest;
      if (at == 0)
        spark.moveTo(px, py);
      else
        spark.lineTo(px, py);
    }
    g.setStroke(new BasicStroke(0.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
    g.setColor(with(TRAIL, 0.9f * alpha));
    g.draw(spark);
    if (numbered != null) {
      g.setColor(with(Color.WHITE, 0.7f * alpha));
      g.drawString(numbered, (float) (left + 4), (float) (top + height - 2));
    }
  }

  /** How long each thing on the card is shown, in frames. */
  private static final int FACT_FRAMES = 200;
  /** How many frames of speed the line on the card goes back: four seconds. */
  private static final int SPEEDS = 200;
  private final double[] speeds = new double[SPEEDS];
  private int speedAt, factFor, factShown;
  private double distance;
  private long played, roomSince;

  /** The thing the card shows now, a name and a value, the next every few seconds. */
  private String[] fact(Sighting.Seen now) {
    if (++factFor >= FACT_FRAMES) {
      factFor = 0;
      factShown++;
    }
    double screens = distance / 256, seconds = played / 50.0, average = seconds == 0 ? 0 : screens / seconds * 60;
    long inRoomFor = (played - roomSince) / 50;
    int visits = cameInto.getOrDefault(now.room(), 0);
    List<String[]> facts = new java.util.ArrayList<>(List.of(
        new String[]{"WENT", String.format("%.1f screens", screens)},
        new String[]{"PACE", String.format("%.1f /min", average)},
        new String[]{"PLAYED", String.format("%d:%02d", (long) seconds / 60, (long) seconds % 60)}));
    if (now.room() >= 0) {
      facts.add(new String[]{"IN ROOM", String.format("%d:%02d", inRoomFor / 60, inRoomFor % 60)});
      facts.add(new String[]{"ROOMS", String.valueOf(cameInto.size())});
      facts.add(new String[]{"VISIT", visits <= 1 ? "first" : String.valueOf(visits)});
    }
    return facts.get(factShown % facts.size());
  }

  /** A shape drawn wide and faint, and thin and bright, dark behind for it to be seen on any room: darker while it is not sure. */
  private void glow(Graphics2D g, Shape shape, float width, float alpha) {
    boolean sure = certainty == Certainty.SURE;
    g.setStroke(new BasicStroke(width + (sure ? 1f : 1.6f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
    g.setColor(with(Color.BLACK, (sure ? 0.4f : 0.75f) * alpha));
    g.draw(shape);
    g.setStroke(new BasicStroke(width * 3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
    g.setColor(with(colour, 0.2f * alpha));
    g.draw(shape);
    g.setStroke(new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
    g.setColor(with(colour, 0.95f * alpha));
    g.draw(shape);
  }

  private static Color with(Color colour, float alpha) {
    return new Color(colour.getRed(), colour.getGreen(), colour.getBlue(), Math.max(0, Math.min(255, Math.round(alpha * 255))));
  }
}
