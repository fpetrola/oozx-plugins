package com.fpetrola.z80.method.colour;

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
