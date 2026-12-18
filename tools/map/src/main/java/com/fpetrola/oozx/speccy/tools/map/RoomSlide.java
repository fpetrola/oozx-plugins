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
import java.awt.image.BufferedImage;
import java.util.List;

/**
 * The camera going with the player into the next room: when they walk out by a side, the room they left
 * slides out that way and the one they came into slides in behind it, the way the player went; when they
 * are carried -a death, a door, a lift- the one fades into the other. The slide is a spring with no bounce: it
 * starts slowly, gathers speed and comes to rest softly, as the minimap moves. Drawn over the window, after
 * the scaler, from what the map that follows the game saw -so only while one does-.
 */
@dev.crystal.plugins.api.Offers(value = "The screen/Room slide", description = "The screen slides the way the player went when they leave a room", icon = "arrows-horizontal")
public class RoomSlide implements ScreenEffect {
  /** How far from a side of the screen the player has to be, in its pixels, for having walked out by it. */
  private static final int SIDE = 40;
  /** How many frames back the room left is taken from: a game may draw the next one in the frame it moves the player, or one before. */
  private static final int BACK = 3;

  private boolean shown = true;
  private double frames = 24;

  private final BufferedImage[] before = new BufferedImage[BACK + 1];
  private int next;
  private BufferedImage leaving;
  private int going = -1;
  /** How far the slide has gone, from 0 to 1, and how fast it goes. */
  private double done, speed;
  private Sighting.Seen last;

  @Override
  public String label() {
    return "Room slide";
  }

  /** After the scaler, on the window's own pixels: a slide a pixel of the window at a time, not one of the game's -three or four of the window's- at a time. */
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
        Knob.switching("room.slide", "Slide between rooms", "The screen slides the way the player went when they leave a room.", "Rooms", true,
            () -> shown, value -> shown = (Boolean) value),
        Knob.number("room.slide.frames", "Slide frames", "About how long the slide takes, in frames: fifty are a second.", "Rooms", 6, 60, 1, 24,
            () -> frames, value -> frames = ((Number) value).doubleValue()));
  }

  @Override
  public BufferedImage apply(BufferedImage screen, ScreenContext context) {
    List<Sighting.Seen> seen = Sighting.all();
    Sighting.Seen now = seen.isEmpty() ? null : seen.get(seen.size() - 1);
    if (now != null && last != null && now.frame() != last.frame() && left(last, now) && leaving == null) {
      leaving = copy(before[Math.floorMod(next - BACK, before.length)], "leaving", context);
      going = side(last);
      done = 0;
      speed = 0;
    }
    if (now != null)
      last = now;
    keep(screen, context);
    if (leaving == null || leaving.getWidth() != screen.getWidth() || leaving.getHeight() != screen.getHeight()) {
      leaving = null;
      return screen;
    }
    // a spring damped just enough not to bounce: it comes to rest in about the frames asked for
    double stiffness = 8 / frames;
    speed += stiffness * stiffness * (1 - done) - 2 * stiffness * speed;
    done += speed;
    boolean resting = 1 - done < 0.002 && Math.abs(speed) < 0.002;
    double eased = resting ? 1 : Math.min(1, done);
    BufferedImage out = context.buffer("room slide", screen.getWidth(), screen.getHeight());
    Graphics2D pen = out.createGraphics();
    try {
      // only where the game is played slides: the panel stays
      pen.drawImage(screen, 0, 0, null);
      Rectangle zone = zone(screen);
      pen.clip(zone);
      int wide = zone.width, high = zone.height;
      if (going < 0) {
        pen.drawImage(leaving, 0, 0, null);
        pen.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) eased));
        pen.drawImage(screen, 0, 0, null);
      } else {
        int[] way = {going == 0 ? -1 : going == 1 ? 1 : 0, going == 2 ? -1 : going == 3 ? 1 : 0};
        int outX = (int) Math.round(-way[0] * eased * wide), outY = (int) Math.round(-way[1] * eased * high);
        pen.setColor(Color.BLACK);
        pen.fill(zone);
        pen.drawImage(leaving, outX, outY, null);
        pen.drawImage(screen, outX + way[0] * wide, outY + way[1] * high, null);
      }
    } finally {
      pen.dispose();
    }
    if (resting)
      leaving = null;
    return out;
  }

  /** Where the game is played in the picture, as the map has it; the whole picture while it has nothing. */
  private static Rectangle zone(BufferedImage picture) {
    LeapMap map = Sighting.map();
    if (map == null)
      return new Rectangle(0, 0, picture.getWidth(), picture.getHeight());
    int[] cut = map.cutFrom(), room = map.nowAt();
    double[] placing = Sighting.placing(picture.getWidth(), picture.getHeight());
    int left = (int) Math.round((placing[2] + cut[0]) * placing[0]), top = (int) Math.round((placing[3] + cut[1]) * placing[1]);
    return new Rectangle(left, top, (int) Math.round((placing[2] + cut[0] + room[2]) * placing[0]) - left, (int) Math.round((placing[3] + cut[1] + room[3]) * placing[1]) - top);
  }

  /** Whether the player left the room between the two: what tells the room says another, or they leapt. */
  private static boolean left(Sighting.Seen was, Sighting.Seen is) {
    if (was.room() >= 0 && is.room() >= 0)
      return was.room() != is.room();
    return Math.hypot(was.middleX() - is.middleX(), was.middleY() - is.middleY()) > 48;
  }

  /** The side the player was by when last seen in the room left: 0 left, 1 right, 2 top, 3 bottom; -1 by none, carried. */
  private static int side(Sighting.Seen was) {
    double toLeft = was.middleX(), toRight = 256 - was.middleX(), toTop = was.middleY(), toBottom = 192 - was.middleY();
    double least = Math.min(Math.min(toLeft, toRight), Math.min(toTop, toBottom));
    if (least > SIDE)
      return -1;
    return least == toLeft ? 0 : least == toRight ? 1 : least == toTop ? 2 : 3;
  }

  /** The screen as it is, kept among the last few. */
  private void keep(BufferedImage screen, ScreenContext context) {
    before[next] = copy(screen, "room slide before " + next, context);
    next = (next + 1) % before.length;
  }

  private static BufferedImage copy(BufferedImage from, String name, ScreenContext context) {
    if (from == null)
      return null;
    BufferedImage into = context.buffer(name, from.getWidth(), from.getHeight());
    Graphics2D pen = into.createGraphics();
    pen.drawImage(from, 0, 0, null);
    pen.dispose();
    return into;
  }
}
