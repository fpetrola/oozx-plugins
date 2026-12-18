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
  private static final int SIDE = 32;
  /** How many frames back the room left is taken from: a game may draw the next one in the frame it moves the player, or one before. */
  private static final int BACK = 3;

  private boolean shown = true;
  private double frames = 24;

  /** The game's zone as it was in the last few pictures -only the zone, not the window-, the newest at {@code next - 1}. */
  private final BufferedImage[] before = new BufferedImage[BACK + 1];
  private int next;
  /** The zone of the room left, while it slides out; null while nothing slides. */
  private BufferedImage leaving;
  private int going = -1;
  /** How many pictures the slide has been going for. */
  private int gone;
  private Sighting.Seen last;
  /** The game what is kept here belongs to. */
  private long generation = Sighting.generation();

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
    return guard.over(screen, picture -> over(picture, context));
  }

  private final MapGuard guard = new MapGuard();

  private BufferedImage over(BufferedImage screen, ScreenContext context) {
    // the game first: what is seen after it can only be of it or of a later one, never the other way round
    long game = Sighting.generation();
    List<Sighting.Seen> seen = Sighting.all();
    if (seen.isEmpty() || game != generation) {
      // no map follows the game, or another game: nothing to slide, and nothing kept
      generation = game;
      java.util.Arrays.fill(before, null);
      leaving = null;
      going = -1;
      last = null;
      if (seen.isEmpty()) return screen;
    }
    Sighting.Seen now = seen.get(seen.size() - 1);
    Rectangle zone = zone(screen);
    if (last != null && now.frame() != last.frame() && left(last, now) && leaving == null) {
      int back = Math.floorMod(next - BACK, before.length);
      leaving = before[back];
      // taken out of the ring: the slide keeps it while the ring goes on
      before[back] = null;
      going = side(last, play());
      gone = 0;
    }
    last = now;
    keep(screen, zone);
    if (leaving == null || leaving.getWidth() != zone.width || leaving.getHeight() != zone.height) {
      leaving = null;
      return screen;
    }
    gone++;
    double eased = eased(gone, frames);
    BufferedImage out = context.buffer("room slide", screen.getWidth(), screen.getHeight());
    Graphics2D pen = out.createGraphics();
    try {
      // only where the game is played slides: the panel stays
      pen.drawImage(screen, 0, 0, null);
      pen.clip(zone);
      int wide = zone.width, high = zone.height;
      if (going < 0) {
        pen.drawImage(leaving, zone.x, zone.y, null);
        pen.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) eased));
        pen.drawImage(screen, 0, 0, null);
      } else {
        int[] way = {going == 0 ? -1 : going == 1 ? 1 : 0, going == 2 ? -1 : going == 3 ? 1 : 0};
        int outX = (int) Math.round(-way[0] * eased * wide), outY = (int) Math.round(-way[1] * eased * high);
        pen.setColor(Color.BLACK);
        pen.fill(zone);
        pen.drawImage(leaving, zone.x + outX, zone.y + outY, null);
        pen.drawImage(screen, outX + way[0] * wide, outY + way[1] * high, null);
      }
    } finally {
      pen.dispose();
    }
    if (eased >= 1)
      leaving = null;
    return out;
  }

  /** How fast the slide closes: a critically damped spring this stiff, times the frames asked for, is within a fifth of a percent of rest when they are up. */
  private static final double STIFFNESS = 9;

  /**
   * How far a slide that takes about these frames has gone after so many: a spring damped just enough not
   * to bounce, worked out in closed form -it never overshoots nor diverges, however short-, at rest when the
   * frames are up.
   */
  static double eased(int gone, double frames) {
    if (gone >= frames)
      return 1;
    double t = STIFFNESS * gone / frames;
    return 1 - (1 + t) * Math.exp(-t);
  }

  /** Whether a slide is going on. */
  boolean sliding() {
    return leaving != null;
  }

  /** Where the game is played on the game's screen, in its pixels: left, top, width, height; the whole screen while there is no map. */
  private static int[] play() {
    LeapMap map = Sighting.map();
    if (map == null)
      return new int[]{0, 0, 256, 192};
    int[] cut = map.cutFrom(), room = map.nowAt();
    return new int[]{cut[0], cut[1], room[2], room[3]};
  }

  /** Where the game is played in the picture, as the map has it; the whole picture while it has nothing. */
  private static Rectangle zone(BufferedImage picture) {
    LeapMap map = Sighting.map();
    if (map == null)
      return new Rectangle(0, 0, picture.getWidth(), picture.getHeight());
    int[] cut = map.cutFrom(), room = map.nowAt();
    double[] placing = Sighting.placing(picture.getWidth(), picture.getHeight());
    int left = (int) Math.round((placing[2] + cut[0]) * placing[0]), top = (int) Math.round((placing[3] + cut[1]) * placing[1]);
    return new Rectangle(left, top, (int) Math.round((placing[2] + cut[0] + room[2]) * placing[0]) - left, (int) Math.round((placing[3] + cut[1] + room[3]) * placing[1]) - top)
        .intersection(new Rectangle(0, 0, picture.getWidth(), picture.getHeight()));
  }

  /** Whether the player left the room between the two: what tells the room says another, or they leapt. */
  private static boolean left(Sighting.Seen was, Sighting.Seen is) {
    if (was.room() >= 0 && is.room() >= 0)
      return was.room() != is.room();
    return Math.hypot(was.middleX() - is.middleX(), was.middleY() - is.middleY()) > 48;
  }

  /**
   * The side the player was by when last seen in the room left, measured from the edges of their box to the
   * edges of where the game is played -left, top, width, height on the game's screen-: 0 left, 1 right, 2 top,
   * 3 bottom; -1 by none, carried. Down and up first when as near: a player falls out by a wall.
   */
  static int side(Sighting.Seen was, int[] play) {
    double toLeft = was.left() - play[0], toRight = play[0] + play[2] - (was.left() + was.width());
    double toTop = was.top() - play[1], toBottom = play[1] + play[3] - (was.top() + was.height());
    double least = Math.min(Math.min(toLeft, toRight), Math.min(toTop, toBottom));
    if (least > SIDE)
      return -1;
    return least == toBottom ? 3 : least == toTop ? 2 : least == toLeft ? 0 : 1;
  }

  /** The game's zone of the screen as it is, kept among the last few. */
  private void keep(BufferedImage screen, Rectangle zone) {
    BufferedImage into = before[next];
    if (into == null || into.getWidth() != zone.width || into.getHeight() != zone.height)
      into = before[next] = new BufferedImage(Math.max(1, zone.width), Math.max(1, zone.height), BufferedImage.TYPE_INT_RGB);
    Graphics2D pen = into.createGraphics();
    pen.drawImage(screen, -zone.x, -zone.y, null);
    pen.dispose();
    next = (next + 1) % before.length;
  }
}
