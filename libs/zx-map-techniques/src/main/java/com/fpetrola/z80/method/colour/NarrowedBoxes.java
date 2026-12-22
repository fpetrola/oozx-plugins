package com.fpetrola.z80.method.colour;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.LongSupplier;

/**
 * THE ZONES CUT UNTIL THE PLAYER'S DRAWING IS ALONE, as whoever writes a Spec256 {@code .gfx} does by hand. A zone of 1 KB may
 * hold the player's drawing and an enemy's: its box joins the two and follows neither, so no tag moves as the keys say. The
 * zones whose boxes agree most with the keys - even below what makes a player - are cut in eight and asked again; a part that
 * agrees more than the zone it came from is cut again, down to a smallest part. Every box seen, of any size, is kept: who the
 * player is is {@link PlayerByBoxes}'s to say among them all. Pure: who colours the zones asked is given.
 */
public final class NarrowedBoxes {
  /** A zone is cut in this many parts a step: one run of Spec256 (eight followers). */
  private static final int PARTS = 8;
  /** A tag with fewer steps than this does not move enough to tell (PlayerByBoxes's fewest steps). */
  private static final int FEWEST_STEPS = 8;
  private static final int DELAY = 2;

  /** Colours the zones given, each also complemented, over the stretch already asked. */
  public interface Asker {
    BoxesByTag<ZoneTag> of(List<ZoneTag> zones);
  }

  private final List<ControlKeys> controls;
  private final int candidates;
  private final int smallest;
  private final LongSupplier clock;
  private final long budget;

  /**
   * @param controls   the controls tried, besides every two keys held as left and right
   * @param candidates how many zones are cut on each step, those that agree most: each costs a run
   * @param smallest   no part is cut below this many bytes
   * @param clock      the time now, in milliseconds
   * @param budget     no more is asked once this many milliseconds went by since it started
   */
  public NarrowedBoxes(List<ControlKeys> controls, int candidates, int smallest, LongSupplier clock, long budget) {
    this.controls = List.copyOf(controls);
    this.candidates = candidates;
    this.smallest = smallest;
    this.clock = clock;
    this.budget = budget;
  }

  /** The boxes first seen and those of every part asked, in [from, to). */
  public BoxesByTag<ZoneTag> of(BoxesByTag<ZoneTag> first, HeldKeys keys, int from, int to, Asker asker) {
    long start = clock.getAsLong();
    List<ControlKeys> tried = new ArrayList<>(controls);
    tried.addAll(ControlKeys.sidewaysOf(keys.during(from, to)));
    BoxesByTag<ZoneTag> all = new BoxesByTag<>();
    take(all, first);
    Map<ZoneTag, Agreement> frontier = best(agreements(first, keys, tried), Map.of());
    while (!frontier.isEmpty() && clock.getAsLong() - start < budget) {
      List<ZoneTag> parts = new ArrayList<>();
      Map<ZoneTag, Agreement> parents = new LinkedHashMap<>();
      for (Map.Entry<ZoneTag, Agreement> zone : frontier.entrySet()) {
        if (zone.getKey().to() - zone.getKey().from() < PARTS * smallest) continue;
        for (ZoneTag part : partsOf(zone.getKey())) {
          parts.add(part);
          parents.put(part, zone.getValue());
        }
      }
      if (parts.isEmpty()) break;
      BoxesByTag<ZoneTag> asked = asker.of(parts);
      take(all, asked);
      frontier = best(agreements(asked, keys, tried), parents);
    }
    return all;
  }

  /** The best agreement of each zone, complemented or not, that moves enough to tell. */
  private Map<ZoneTag, Agreement> agreements(BoxesByTag<ZoneTag> boxes, HeldKeys keys, List<ControlKeys> tried) {
    Map<ZoneTag, Agreement> agreed = new LinkedHashMap<>();
    boxes.eachTrack((tag, track) -> {
      ZoneTag zone = new ZoneTag(tag.from(), tag.to(), tag.bank(), false);
      for (ControlKeys control : tried) {
        Agreement agreement = new PlayerByBoxes(control, DELAY).agreementOf(track, keys);
        if (agreement.steps() >= FEWEST_STEPS && agreement.beats(agreed.get(zone))) agreed.put(zone, agreement);
      }
    });
    return agreed;
  }

  /** The zones that agree most, as many as are cut a step, of those that agree more than the zone they came from. */
  private Map<ZoneTag, Agreement> best(Map<ZoneTag, Agreement> agreed, Map<ZoneTag, Agreement> parents) {
    Map<ZoneTag, Agreement> chosen = new LinkedHashMap<>();
    agreed.entrySet().stream()
        .filter(zone -> !parents.containsKey(zone.getKey()) || zone.getValue().beats(parents.get(zone.getKey())))
        .sorted(Comparator.comparingDouble((Map.Entry<ZoneTag, Agreement> zone) -> -zone.getValue().ratio())
            .thenComparingInt(zone -> -zone.getValue().steps()))
        .limit(candidates)
        .forEach(zone -> chosen.put(zone.getKey(), zone.getValue()));
    return chosen;
  }

  private List<ZoneTag> partsOf(ZoneTag zone) {
    int size = Math.max(1, (zone.to() - zone.from() + PARTS - 1) / PARTS);
    List<ZoneTag> parts = new ArrayList<>();
    for (int at = zone.from(); at < zone.to(); at += size) parts.add(new ZoneTag(at, Math.min(zone.to(), at + size), zone.bank(), false));
    return parts;
  }

  private void take(BoxesByTag<ZoneTag> into, BoxesByTag<ZoneTag> boxes) {
    boxes.eachTrack((tag, track) -> track.eachBox((frame, box) -> into.add(frame, tag, box)));
  }
}
