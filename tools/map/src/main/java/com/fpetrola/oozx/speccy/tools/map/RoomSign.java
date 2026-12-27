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
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A sign as the player comes into a room: its number -in the order the rooms were found- and how many
 * times they have been in it, or that it was never seen before. It drops in at the top of where the game is
 * played, stays a moment and goes. Only where something tells the room, while the map
 * follows the game and once it is hardly anybody else than the player that is seen.
 */
@dev.crystal.plugins.api.Offers(value = "The screen/Room sign", description = "A sign with the room's number and visits as the player comes into it", icon = "flag")
public class RoomSign implements ScreenEffect {
  private static final Color ACCENT = new Color(0x3F, 0xE0, 0xFF), NEW = new Color(0xFF, 0xB0, 0x20);
  /** Frames the sign drops in in, and goes in. */
  private static final int COMING = 12;

  private boolean shown = true;
  private double seconds = 2;

  /** The rooms by what tells them, numbered as they were found, and how many times each was come into. */
  private final Map<Long, Integer> numbered = new HashMap<>(), visits = new HashMap<>();
  private long room = Long.MIN_VALUE;
  private int shownFor = Integer.MAX_VALUE, number, visit;
  private boolean found;
  /** Whether the next room told is the one the player was in when they began to be believed: it counts, but they did not come into it. */
  private boolean alreadyIn = true;
  private final SteadySight player = new SteadySight();

  /** The number of the room the sign was last made for. */
  int number() {
    return number;
  }

  /** How many times the room the sign was last made for was come into. */
  int visit() {
    return visit;
  }

  @Override
  public String label() {
    return "Room sign";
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
        Knob.switching("room.sign", "Room sign", "A sign with the room's number and visits as the player comes into it.", "Rooms", true,
            () -> shown, value -> shown = (Boolean) value),
        Knob.number("room.sign.seconds", "Sign seconds", "How long the sign stays.", "Rooms", 0.5, 6, 0.5, 2,
            () -> seconds, value -> seconds = ((Number) value).doubleValue()));
  }

  @Override
  public BufferedImage apply(BufferedImage screen, ScreenContext context) {
    return guard.over(screen, this::over);
  }

  private final MapGuard guard = new MapGuard();

  private BufferedImage over(BufferedImage screen) {
    List<Sighting.Seen> seen = player.look();
    if (player.isAnother()) {
      numbered.clear();
      visits.clear();
      room = Long.MIN_VALUE;
    }
    if (player.startsAfresh()) {
      shownFor = Integer.MAX_VALUE;
      alreadyIn = true;
    }
    if (seen.isEmpty()) return screen;
    long now = seen.get(seen.size() - 1).room();
    if (now >= 0 && now != room) {
      room = now;
      found = !numbered.containsKey(now);
      number = numbered.computeIfAbsent(now, key -> numbered.size() + 1);
      visit = visits.merge(now, 1, Integer::sum);
      if (!alreadyIn) shownFor = 0;
    }
    if (now >= 0) alreadyIn = false;
    int lasts = (int) Math.round(seconds * 50);
    if (shownFor > lasts)
      return screen;
    shownFor++;
    double in = Math.min(1, shownFor / (double) COMING), out = Math.min(1, (lasts - shownFor) / (double) COMING);
    float alpha = (float) Math.max(0, Math.min(in, out));
    double drop = 1 - Math.pow(1 - in, 3);
    Graphics2D pen = screen.createGraphics();
    try {
      pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      pen.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
      Rectangle2D zone = zone(screen);
      double size = zone.getWidth() / 22;
      String title = "ROOM " + number, said = found ? "FOUND" : ordinal(visit) + " VISIT";
      Font big = new Font(Font.SANS_SERIF, Font.BOLD, (int) Math.round(size)), small = new Font(Font.SANS_SERIF, Font.BOLD, (int) Math.round(size * 0.5));
      FontMetrics bigMetrics = pen.getFontMetrics(big), smallMetrics = pen.getFontMetrics(small);
      double gap = size * 0.6, width = bigMetrics.stringWidth(title) + gap + smallMetrics.stringWidth(said) + size * 1.4, height = size * 1.6;
      double left = zone.getCenterX() - width / 2, top = zone.getY() + size * 0.6 - (1 - drop) * (height + size);
      RoundRectangle2D sign = new RoundRectangle2D.Double(left, top, width, height, height * 0.4, height * 0.4);
      pen.setColor(new Color(0, 0, 0, Math.round(190 * alpha)));
      pen.fill(sign);
      Color accent = found ? NEW : ACCENT;
      pen.setStroke(new BasicStroke((float) Math.max(1, size * 0.06)));
      pen.setColor(with(accent, 0.8f * alpha));
      pen.draw(sign);
      pen.setColor(with(accent, alpha));
      pen.fill(new RoundRectangle2D.Double(left + size * 0.35, top + height * 0.25, size * 0.12, height * 0.5, size * 0.12, size * 0.12));
      double baseline = top + height / 2 + bigMetrics.getAscent() * 0.36;
      pen.setFont(big);
      pen.setColor(with(Color.WHITE, alpha));
      pen.drawString(title, (float) (left + size * 0.75), (float) baseline);
      pen.setFont(small);
      // a room never seen before flashes as it comes
      boolean flash = found && shownFor < 30 && shownFor / 5 % 2 == 1;
      pen.setColor(with(flash ? Color.WHITE : accent, alpha));
      pen.drawString(said, (float) (left + size * 0.75 + bigMetrics.stringWidth(title) + gap), (float) baseline);
    } finally {
      pen.dispose();
    }
    return screen;
  }

  /** Where the game is played in the window, as the map has it; the whole window while it has nothing. */
  private static Rectangle2D zone(BufferedImage screen) {
    LeapMap map = Sighting.map();
    double[] placing = Sighting.placing(screen.getWidth(), screen.getHeight());
    if (map == null)
      return new Rectangle2D.Double(placing[2] * placing[0], placing[3] * placing[1], 256 * placing[0], 192 * placing[1]);
    int[] cut = map.cutFrom(), at = map.nowAt();
    return new Rectangle2D.Double((placing[2] + cut[0]) * placing[0], (placing[3] + cut[1]) * placing[1], at[2] * placing[0], at[3] * placing[1]);
  }

  private static String ordinal(int number) {
    int last = number % 10, tens = number % 100;
    return number + (tens >= 11 && tens <= 13 ? "TH" : last == 1 ? "ST" : last == 2 ? "ND" : last == 3 ? "RD" : "TH");
  }

  private static Color with(Color colour, float alpha) {
    return new Color(colour.getRed(), colour.getGreen(), colour.getBlue(), Math.max(0, Math.min(255, Math.round(alpha * 255))));
  }
}
