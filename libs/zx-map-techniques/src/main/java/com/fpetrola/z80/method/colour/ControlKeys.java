package com.fpetrola.z80.method.colour;

import java.util.ArrayList;
import java.util.List;

/**
 * Which keys (as {@link com.fpetrola.z80.method.Keys} bits) steer left, right, up and down.
 *
 * <p>The two axes are judged differently. A horizontal step is always judged: it agrees only when the key
 * of its way was held and the opposite one was not, so a box walking with no key held is a miss (as in the
 * prototype). A vertical step is judged only when an up or down key was held: games move bodies up and
 * down on their own (gravity, a jump that goes on after the key, Draconus' fall), so a vertical step with no
 * vertical key is neutral, neither a hit nor a miss. An axis with no keys at all (both bits 0) is never
 * judged.
 */
public record ControlKeys(long left, long right, long up, long down) {
  /** The Kempston joystick: right, left, down and up are bits 40 to 43. */
  public static final ControlKeys KEMPSTON = new ControlKeys(1L << 41, 1L << 40, 1L << 43, 1L << 42);
  /** O, P, Q and A. */
  public static final ControlKeys QAOP = keys(26, 25, 10, 5);
  /** The cursor keys: 5, 8, 7 and 6. */
  public static final ControlKeys CURSOR = keys(19, 22, 23, 24);
  /** The Sinclair joystick on the right: 6, 7, 9 and 8. */
  public static final ControlKeys SINCLAIR = keys(24, 23, 21, 22);
  /** The Sinclair joystick on the left: 1, 2, 4 and 3. */
  public static final ControlKeys SINCLAIR_LEFT = keys(15, 16, 18, 17);
  /**
   * The controls games use most, tried one by one: never ORed together, since the same key is a way in one and another way
   * in the next (6 is down with the cursor and left with Sinclair).
   */
  public static final List<ControlKeys> USUAL = List.of(KEMPSTON, QAOP, CURSOR, SINCLAIR, SINCLAIR_LEFT);

  /**
   * Every two keys of those held, one for left and the other for right, and no way up or down: for a game whose keys are none of
   * the usual (Three Weeks in Paradise walks with Q and W). Only the horizontal steps are judged by them.
   */
  public static List<ControlKeys> sidewaysOf(long held) {
    List<ControlKeys> pairs = new ArrayList<>();
    if (Long.bitCount(held) > MOST_HELD) return pairs;
    for (int left = 0; left < Long.SIZE; left++)
      for (int right = 0; right < Long.SIZE; right++)
        if (left != right && (held >> left & 1) != 0 && (held >> right & 1) != 0) pairs.add(new ControlKeys(1L << left, 1L << right, 0, 0));
    return pairs;
  }

  /** More keys held than this over a stretch is mashing, not steering: no pairs are tried (twelve make 132). */
  private static final int MOST_HELD = 12;

  private static ControlKeys keys(int left, int right, int up, int down) {
    return new ControlKeys(1L << left, 1L << right, 1L << up, 1L << down);
  }

  void judge(Box.Step step, long held, Agreement agreement) {
    judgeAxis(step.dx(), left, right, held, agreement);
    if ((held & (up | down)) != 0) judgeAxis(step.dy(), up, down, held, agreement);
  }

  private void judgeAxis(int d, long negative, long positive, long held, Agreement agreement) {
    if (d == 0 || (negative | positive) == 0) return;
    boolean neg = (held & negative) != 0, pos = (held & positive) != 0;
    agreement.count(d > 0 ? pos && !neg : neg && !pos);
  }
}
