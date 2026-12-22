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
  /** whether a line of a step wider than a pixel holds the box anywhere in that step: see {@link #withinTheStep}. */
  private final boolean withinTheStep;
  /** whether the column packed in a screen address is tried: only across, its low bits are never a row. */
  private final boolean packed;
  private final double screenGain;
  /** the plain slopes and those of three by pixels, plainest first; neither packed nor those of three by columns. */
  private final int[] slopes;

  /** with the knobs of {@link ScreenAxis}. */
  public PixelLines() {
    this((int) ScreenAxis.knob("pixels.tolerance"));
  }

  public PixelLines(int tolerance) {
    this(tolerance, false, false);
  }

  private PixelLines(int tolerance, boolean withinTheStep, boolean packed) {
    this.tolerance = tolerance;
    this.withinTheStep = withinTheStep;
    this.packed = packed;
    // within the step, the column packed in a screen address too, by columns of eight (Jet Set Willy's 85D3): last, the least plain
    this.slopes = IntStream.concat(IntStream.range(0, Line.OF_THREE_BY_COLUMNS).filter(s -> s != Line.PACKED),
        packed ? IntStream.of(Line.PACKED) : IntStream.empty()).toArray();
    this.screenSamples = (int) ScreenAxis.knob("pixels.screen.samples");
    this.screenGain = ScreenAxis.knob("pixels.screen.gain");
  }

  /**
   * Lines whose value moves the box a step wider than a pixel -columns of eight, 8 * v- say only which step it is in: the box may
   * be anywhere from where the line puts it to the end of that step (and the tolerance either way). The fine place is in another
   * cell, or the sprite is drawn shifted inside its column (Saboteur 2's 96D3, Saboteur's 9C41). Only for who asks: the screen
   * axis keeps its lines to the pixel, and what the map tells stays as it was.
   */
  public static PixelLines withinTheStep() {
    return withinTheStep((int) ScreenAxis.knob("pixels.tolerance"));
  }

  /** {@link #withinTheStep()} with a tolerance of its own. */
  public static PixelLines withinTheStep(int tolerance) {
    return new PixelLines(tolerance, true, true);
  }

  /** {@link #withinTheStep()} for the top of a box: no column packed in an address (Jet Set Willy's 8102 fit a row that way). */
  public static PixelLines rowsWithinTheStep() {
    return rowsWithinTheStep((int) ScreenAxis.knob("pixels.tolerance"));
  }

  /** {@link #rowsWithinTheStep()} with a tolerance of its own. */
  public static PixelLines rowsWithinTheStep(int tolerance) {
    return new PixelLines(tolerance, true, false);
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
    int at = bare(slope, value) + b;
    if (near(slope, pixel - at))
      return true;
    return at >= WIDE && near(slope, pixel - (bare(slope, value - 256) + b));
  }

  /** whether a box this far past where the line puts it follows it: within the tolerance, or within the step and the tolerance. */
  private boolean near(int slope, int past) {
    return past >= -tolerance && past <= wider(slope) + tolerance;
  }

  /** how many pixels past where the line puts it a box may still be in the line's step: none unless asked. */
  private int wider(int slope) {
    if (!withinTheStep)
      return 0;
    return Math.max(1, Math.abs(bare(slope, 16) - bare(slope, 0)) / 16) - 1;
  }

  /** the value as a slope reads it, in pixels: the packed column is a column of eight. */
  private static int bare(int slope, int value) {
    return slope == Line.PACKED ? 8 * Line.bare(false, slope, value) : Line.bare(false, slope, value);
  }

  private int[] tally(int[] values, int[] pixels, int[] screens, int screen, int slope) {
    int[] hits = new int[2 * MIDDLE];
    for (int k = 0; k < values.length; k++) {
      if (screens != null && screens[k] != screen)
        continue;
      int d = pixels[k] - bare(slope, values[k] & 0xff);
      for (int o = Math.max(d - wider(slope) - tolerance + MIDDLE, 0); o <= Math.min(d + tolerance + MIDDLE, hits.length - 1); o++)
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
      return "x = " + (slope == Line.PACKED ? "8 * (v & 31)" : Line.formula(slope)) + (byScreen ? " + b by screen" : offset == 0 ? "" : offset > 0 ? " + " + offset : " - " + -offset);
    }
  }
}
