package com.fpetrola.z80.method.colour;

import java.util.Optional;

/**
 * THE PLAYER IS THE TAG WHOSE BOX MOVES AS THE KEYS SAY. Between two appearances of a tag its box steps;
 * the step agrees when the key of its way was held, and not the opposite one, in the frames between (from a
 * few frames before, as a game moves some frames after it read). The tag that agrees most, with enough
 * steps to tell, is the player; a tag that never moves has no steps and is nobody.
 */
public final class PlayerByBoxes {
  private final ControlKeys controls;
  private final int delay;
  private final int fewestSteps;
  private final double least;

  public PlayerByBoxes(ControlKeys controls, int delay) {
    this(controls, delay, 8, 0.65);
  }

  public PlayerByBoxes(ControlKeys controls, int delay, int fewestSteps, double least) {
    this.controls = controls;
    this.delay = delay;
    this.fewestSteps = fewestSteps;
    this.least = least;
  }

  public Agreement agreementOf(Track track, HeldKeys keys) {
    Agreement agreement = new Agreement();
    track.eachStep((from, to, step) -> controls.judge(step, keys.during(from - delay, to), agreement));
    return agreement;
  }

  public <T> Optional<T> playerOf(BoxesByTag<T> boxes, HeldKeys keys) {
    Best<T> best = new Best<>();
    boxes.eachTrack((tag, track) -> {
      Agreement agreement = agreementOf(track, keys);
      if (agreement.steps() >= fewestSteps && agreement.ratio() >= least && agreement.beats(best.agreement)) {
        best.tag = tag;
        best.agreement = agreement;
      }
    });
    return Optional.ofNullable(best.tag);
  }

  private static final class Best<T> {
    T tag;
    Agreement agreement;
  }
}
