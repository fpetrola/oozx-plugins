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
package com.fpetrola.z80.analysis;

import com.fpetrola.z80.method.colour.Box;
import com.fpetrola.z80.method.colour.ZoneTag;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Phase 3 of the player's full drawing, one frame at a time: given the zone the colour search found and the player's box,
 * (a) among the calls that read the zone, the one whose screen writes - its own, or those copied from a buffer it filled - land
 * most in the box; (b) climbed by lift's rule: the highest caller that still looks like one thing ({@link ThingShape}), stopping
 * below a caller that calls the same routine twice (each of those calls is one object); (c) every read under it as parts.
 * The zone's bank is not looked at: reads are by address. A screen write copied from a buffer names only who filled the byte
 * read last before it ({@link FrameAccesses}).
 */
public final class PlayerDrawingSearch {
  private final ThingShape shape;
  private final int tolerance;

  /** tolerance: pixels the box is grown by on every side to count a write as inside. */
  public PlayerDrawingSearch(ThingShape shape, int tolerance) {
    this.shape = shape;
    this.tolerance = tolerance;
  }

  public PlayerDrawing in(FrameAccesses accesses, ZoneTag zone, Box box) {
    Map<Invocation, ScreenPatch> drawn = new HashMap<>();
    accesses.forEachScreenWrite((address, by, filler) -> {
      drawn.computeIfAbsent(by, k -> new ScreenPatch()).add(address);
      if (filler != null && filler != by)
        drawn.computeIfAbsent(filler, k -> new ScreenPatch()).add(address);
    });
    Set<Invocation> readers = new HashSet<>();
    accesses.forEachRead((address, by, written) -> {
      if (address >= zone.from() && address < zone.to())
        readers.add(by);
    });
    Invocation reader = null;
    int best = 0;
    for (Invocation r : readers) {
      ScreenPatch patch = drawn.get(r);
      int inside = patch == null ? 0 : patch.inside(box, tolerance);
      if (inside > best || inside == best && inside > 0 && r.ordinal() < reader.ordinal()) {
        best = inside;
        reader = r;
      }
    }
    if (reader == null)
      return new PlayerDrawing();
    Climb climb = climb(reader, drawn);
    return new PlayerDrawing(reader, climb, parts(accesses, climb.object()));
  }

  private Climb climb(Invocation reader, Map<Invocation, ScreenPatch> drawn) {
    if (!shape.fits(under(reader, drawn)))
      return new Climb(reader, Climb.Stop.NO_CUT);
    Invocation node = reader;
    while (true) {
      Invocation parent = node.parent();
      if (parent == null)
        return new Climb(node, Climb.Stop.ROOT);
      if (callsTwice(parent, node.routine()))
        return new Climb(node, Climb.Stop.SAME_ROUTINE_TWICE);
      if (!shape.fits(under(parent, drawn)))
        return new Climb(node, Climb.Stop.TOO_BIG_OR_SPARSE);
      node = parent;
    }
  }

  private boolean callsTwice(Invocation parent, int routine) {
    int n = 0;
    for (Invocation child : parent.children())
      if (child.routine() == routine && ++n >= 2)
        return true;
    return false;
  }

  /** what the call and every call under it drew. */
  private ScreenPatch under(Invocation node, Map<Invocation, ScreenPatch> drawn) {
    ScreenPatch all = new ScreenPatch();
    for (Invocation n : subtree(node)) {
      ScreenPatch own = drawn.get(n);
      if (own != null)
        all.addAll(own);
    }
    return all;
  }

  private Set<Invocation> subtree(Invocation node) {
    Set<Invocation> all = new HashSet<>();
    List<Invocation> pending = new ArrayList<>(List.of(node));
    while (!pending.isEmpty()) {
      Invocation n = pending.remove(pending.size() - 1);
      all.add(n);
      pending.addAll(n.children());
    }
    return all;
  }

  private List<MemoryPart> parts(FrameAccesses accesses, Invocation object) {
    Set<Invocation> under = subtree(object);
    int[] reads = new int[0x10000];
    boolean[] written = new boolean[0x10000];
    accesses.forEachRead((address, by, writtenThisFrame) -> {
      if (under.contains(by)) {
        reads[address]++;
        written[address] |= writtenThisFrame;
      }
    });
    List<MemoryPart> parts = new ArrayList<>();
    for (int a = 0; a < 0x10000; ) {
      if (reads[a] == 0) {
        a++;
        continue;
      }
      int from = a, count = 0;
      boolean mark = written[a];
      while (a < 0x10000 && reads[a] > 0 && written[a] == mark)
        count += reads[a++];
      parts.add(new MemoryPart(from, a, count, mark));
    }
    return parts;
  }
}
