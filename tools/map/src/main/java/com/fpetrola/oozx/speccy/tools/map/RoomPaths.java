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

import java.awt.geom.Path2D;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/**
 * Everywhere the player went in one room, as one smooth line broken where they leapt, made as they go: what
 * is behind is smoothed once, in pieces of a few dozen places, and kept as it is drawn; only the last piece is
 * smoothed again each time it is asked for. The oldest pieces are let go when there are more places than kept.
 */
final class RoomPaths {
  /** How many places a piece is smoothed with before it is kept as it is: the pieces meet at a place of both. */
  static final int PIECE = 48;

  private final int remembered;
  private final double leap;
  /** The pieces kept, oldest first, and how many places each was made of. */
  private final ArrayDeque<Path2D.Double> pieces = new ArrayDeque<>();
  private final ArrayDeque<Integer> sizes = new ArrayDeque<>();
  private int kept;
  /** How many pieces were ever kept, and how many times the oldest were let go. */
  private int made, letGoes;
  /** All the kept pieces as one line, made again only when the oldest is let go. */
  private Path2D.Double whole = new Path2D.Double();
  /** The places since the last piece was kept: the one still being walked. */
  private final List<double[]> open = new ArrayList<>();

  RoomPaths(int remembered, double leap) {
    this.remembered = remembered;
    this.leap = leap;
  }

  /** The player was here; a gap first when they leapt, or came from further than a leap. */
  void went(double x, double y, boolean leapt) {
    double[] last = open.isEmpty() ? null : open.get(open.size() - 1);
    if (last != null && last[0] == x && last[1] == y && !leapt)
      return;
    if (leapt || last != null && Math.hypot(x - last[0], y - last[1]) > leap) {
      close();
      open.clear();
    }
    open.add(new double[]{x, y});
    if (open.size() >= PIECE) {
      close();
      double[] meeting = open.get(open.size() - 1);
      open.clear();
      open.add(meeting);
    }
  }

  /** The place still being walked kept as a piece of its own, when it is a line. */
  private void close() {
    if (open.size() < 2)
      return;
    Path2D.Double piece = new Path2D.Double();
    onto(piece, PlayerSight.smooth(open));
    pieces.add(piece);
    made++;
    sizes.add(open.size());
    kept += open.size();
    whole.append(piece, false);
    boolean letGo = false;
    while (kept + open.size() > remembered + PIECE && !pieces.isEmpty()) {
      pieces.removeFirst();
      kept -= sizes.removeFirst();
      letGo = true;
    }
    if (letGo) {
      letGoes++;
      whole = new Path2D.Double();
      for (Path2D.Double each : pieces)
        whole.append(each, false);
    }
  }

  /** How many places the line is made of. */
  int places() {
    return kept + open.size();
  }

  /** The kept pieces as one line: the same object while nothing is kept or let go. */
  Path2D.Double kept() {
    return whole;
  }

  /** How many pieces were ever kept: the newest ones are the last pieces kept. */
  int made() {
    return made;
  }

  /** How many times the oldest pieces were let go: what was drawn of them is to be drawn again. */
  int letGoes() {
    return letGoes;
  }

  /** The pieces kept after the first so many ever made, oldest first. */
  List<Path2D.Double> since(int madeBefore) {
    List<Path2D.Double> newer = new ArrayList<>();
    int skip = pieces.size() - Math.max(0, Math.min(pieces.size(), made - madeBefore));
    for (Path2D.Double piece : pieces)
      if (skip-- <= 0)
        newer.add(piece);
    return newer;
  }

  /** The piece still being walked, smooth; null when it is not a line yet. */
  Path2D.Double walking() {
    if (open.size() < 2)
      return null;
    Path2D.Double piece = new Path2D.Double();
    onto(piece, PlayerSight.smooth(open));
    return piece;
  }

  private static void onto(Path2D.Double line, List<double[]> curve) {
    for (int at = 0; at < curve.size(); at++)
      if (at == 0)
        line.moveTo(curve.get(at)[0], curve.get(at)[1]);
      else
        line.lineTo(curve.get(at)[0], curve.get(at)[1]);
  }
}
