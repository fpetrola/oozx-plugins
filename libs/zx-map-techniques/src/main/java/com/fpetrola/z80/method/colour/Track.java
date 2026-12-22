package com.fpetrola.z80.method.colour;

import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.function.BiConsumer;

/** The boxes of one tag over time, only on the frames it was on screen. */
public final class Track {
  private final NavigableMap<Integer, Box> boxes = new TreeMap<>();

  void add(int frame, Box box) {
    boxes.merge(frame, box, Box::union);
  }

  public Box at(int frame) {
    return boxes.get(frame);
  }

  public int frames() {
    return boxes.size();
  }

  /** Each pair of consecutive appearances: the frame it was seen before, the frame after, and the step between. */
  public void eachStep(StepVisitor visitor) {
    Map.Entry<Integer, Box> before = null;
    for (Map.Entry<Integer, Box> now : boxes.entrySet()) {
      if (before != null) visitor.step(before.getKey(), now.getKey(), before.getValue().stepTo(now.getValue()));
      before = now;
    }
  }

  public void eachBox(BiConsumer<Integer, Box> visitor) {
    boxes.forEach(visitor);
  }

  public interface StepVisitor {
    void step(int from, int to, Box.Step step);
  }
}
