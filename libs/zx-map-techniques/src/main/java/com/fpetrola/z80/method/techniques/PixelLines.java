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
package com.fpetrola.z80.method.techniques;

import com.fpetrola.z80.method.techniques.Screen.Line;

import java.util.stream.IntStream;

/**
 * HOW A CELL IS READ AGAINST A BOX EXACT TO THE PIXEL: the boxes the colours give are measured in pixels, not in the columns of
 * eight {@link ScreenAxis} reads the screen by, so they are fitted here apart and nothing told by columns changes. The slopes are
 * the plain ones and those of three -Switchblade's 5D01 is 1.5 pixels a unit, 5D2A 3-; a change counts for every offset within
 * the tolerance of where it puts the box. The most changes followed wins, the plainest slope and the lowest offset on a tie.
 */
public final class PixelLines {
  private static final int MIDDLE = ScreenAxis.MIDDLE, WIDE = 256;
  private final int tolerance, screenSamples;
  private final double screenGain;
  /** the plain slopes and those of three by pixels, plainest first; neither packed nor those of three by columns. */
  private final int[] slopes = IntStream.range(0, Line.OF_THREE_BY_COLUMNS).filter(s -> s != Line.PACKED).toArray();

  /** with the knobs of {@link ScreenAxis}. */
  public PixelLines() {
    this((int) ScreenAxis.knob("pixels.tolerance"));
  }

  public PixelLines(int tolerance) {
    this.tolerance = tolerance;
    this.screenSamples = (int) ScreenAxis.knob("pixels.screen.samples");
    this.screenGain = ScreenAxis.knob("pixels.screen.gain");
  }

  /** how far a box may be from where a line puts it and still follow it, in pixels. */
  public int tolerance() {
    return tolerance;
  }

  /**
   * the line that follows the most changes. A value read past the right end of the screen by that line -a byte that went round,
   * Draconus's 255 for -1- is asked once more as the value less 256; no other change gets a second chance.
   */
  public PixelFit fit(int[] values, int[] pixels) {
    int slope = 0, offset = 0, most = -1;
    for (int s : slopes) {
      int[] hits = tally(values, pixels, null, -1, s);
      for (int o = 0; o < hits.length; o++)
        if (hits[o] > most) {
          most = hits[o];
          slope = s;
          offset = o;
        }
    }
    int b = offset - MIDDLE, followed = 0;
    for (int k = 0; k < values.length; k++)
      if (follows(slope, b, values[k] & 0xff, pixels[k]))
        followed++;
    return new PixelFit(slope, b, followed, values.length, false);
  }

  /**
   * {@link #fit} with an offset of its own at every screen -a game that scrolls keeps the slope and moves b-. The slope is the one
   * b of all's; a screen with too few changes keeps that b; and a b by screen is taken only when it follows clearly more.
   */
  public PixelFit fitByScreen(int[] values, int[] pixels, int[] screens) {
    PixelFit one = fit(values, pixels);
    int followed = 0;
    for (int screen : IntStream.of(screens).distinct().toArray()) {
      int[] hits = tally(values, pixels, screens, screen, one.slope());
      int own = IntStream.of(hits).max().orElse(0), samples = (int) IntStream.of(screens).filter(s -> s == screen).count();
      int all = 0;
      for (int k = 0; k < values.length; k++)
        if (screens[k] == screen && follows(one.slope(), one.offset(), values[k] & 0xff, pixels[k]))
          all++;
      followed += samples >= screenSamples ? Math.max(own, all) : all;
    }
    return followed - one.hits() >= screenGain * values.length ? new PixelFit(one.slope(), 0, followed, values.length, true) : one;
  }

  private boolean follows(int slope, int b, int value, int pixel) {
    int at = Line.bare(false, slope, value) + b;
    if (Math.abs(pixel - at) <= tolerance)
      return true;
    return at >= WIDE && Math.abs(pixel - (Line.bare(false, slope, value - 256) + b)) <= tolerance;
  }

  private int[] tally(int[] values, int[] pixels, int[] screens, int screen, int slope) {
    int[] hits = new int[2 * MIDDLE];
    for (int k = 0; k < values.length; k++) {
      if (screens != null && screens[k] != screen)
        continue;
      int d = pixels[k] - Line.bare(false, slope, values[k] & 0xff);
      for (int o = Math.max(d - tolerance + MIDDLE, 0); o <= Math.min(d + tolerance + MIDDLE, hits.length - 1); o++)
        hits[o]++;
    }
    return hits;
  }

  /** a line by pixels from a cell to the left -or the top- of a box: its slope, its offset unless it has one by screen, and how many changes it follows. */
  public record PixelFit(int slope, int offset, int hits, int samples, boolean byScreen) {
    public double share() {
      return samples == 0 ? 0 : (double) hits / samples;
    }

    public String said() {
      return "x = " + Line.formula(slope) + (byScreen ? " + b by screen" : offset == 0 ? "" : offset > 0 ? " + " + offset : " - " + -offset);
    }
  }
}
