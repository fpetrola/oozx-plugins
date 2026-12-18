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

import com.fpetrola.z80.method.Blackboard;
import com.fpetrola.z80.method.Capture;
import com.fpetrola.z80.method.Engine;
import com.fpetrola.z80.method.Store;
import com.fpetrola.z80.method.Timeline;

import java.util.HashMap;
import java.util.Map;

/**
 * WHERE THE PLAYER IS KEPT AND WHICH CELLS SAY THE ROOM, by one way of finding the player: watching the screen
 * ({@link PlayerPosition}) or following the keys ({@link PlayerByKeys}). Each way answers by itself, and
 * {@link #against} says which of two answers a map is better made from.
 *
 * @param kept null while the player is not found
 * @param room the cells that say the room; none while they are not found
 * @param sure whether who the player is was proven
 * @param copies of each cell that only repeats another ({@link DerivedCells}), that other
 */
public record PlayerAndRoom(PlayerPosition.Kept kept, int[] room, boolean sure, Map<Integer, Integer> copies) {
  public PlayerAndRoom {
    copies = Map.copyOf(copies);
  }

  public PlayerAndRoom(PlayerPosition.Kept kept, int[] room, boolean sure) {
    this(kept, room, sure, Map.of());
  }

  public static PlayerAndRoom byTheScreen(Timeline timeline, Store results) {
    return of(timeline, new CoordinatesScenario(results));
  }

  /** By the screen, knowing besides the cells the keys say keep the player: of a pair and its copy, the keys'. */
  public static PlayerAndRoom byTheScreen(Timeline timeline, Store results, int keysX, int keysY) {
    return of(timeline, new CoordinatesScenario(results, keysX, keysY));
  }

  public static PlayerAndRoom told(Timeline timeline, Store results, int x, int y) {
    PlayerAndRoom answer = of(timeline, new CoordinatesScenario(results, new PlayerTold(x, y)));
    return new PlayerAndRoom(answer.kept, answer.room, false);
  }

  private static PlayerAndRoom of(Timeline timeline, CoordinatesScenario scenario) {
    Blackboard board = Engine.run(scenario, Capture.ofTimeline(timeline)).board();
    Map<Integer, Integer> copies = new HashMap<>();
    board.ofType("copy_of").forEach(copy -> copies.put(copy.lo(), (Integer) copy.proof().evidence().get("source")));
    return new PlayerAndRoom(PlayerPosition.keptOn(board), RoomCell.on(board), board.ofType("player_x").stream().anyMatch(f -> f.proof().holds()), copies);
  }

  /**
   * This answer, or the other when it is better: one that found the player before one that did not; then the one
   * the room was found with, for a cell that changes just when the player leaves is proof of who leaves; then the
   * one that is sure, and the other when neither is.
   */
  public PlayerAndRoom against(PlayerAndRoom other) {
    if (other == null || other.kept == null)
      return this;
    if (kept == null)
      return other;
    if (room.length == 0 != (other.room.length == 0))
      return room.length > 0 ? this : other;
    return sure ? this : other;
  }

  /**
   * Whether this answer is worth giving up a map made from the one before: always, but when one of its cells is only a
   * copy of the one before's -by what either answer knows- and the keys do not say that copy for that cell: the screen
   * alone takes one or the other as more is played, the copy may be the drawing routine's, that holds other figures
   * too -Three Weeks in Paradise-, and the sight would leap between them. Back from the copy to the cell it repeats is
   * no loss. How sure each answer is counts for nothing here: an early one proven -a cursor of the menu- is no reason
   * to hold on to it.
   *
   * @param keysX the column cell the keys say, -1 when none; it lets only the column go to its copy
   * @param keysY the same for the row
   */
  public boolean replaces(PlayerAndRoom before, int keysX, int keysY) {
    if (before == null || before.kept == null)
      return true;
    if (kept == null)
      return false;
    int[][] axes = {{kept.xCell(), before.kept.xCell(), keysX}, {kept.yCell(), before.kept.yCell(), keysY}};
    for (int[] axis : axes)
      if (axis[0] != axis[1] && axis[0] != axis[2] && (repeats(axis[0], axis[1]) || before.repeats(axis[0], axis[1])))
        return false;
    return true;
  }

  /** whether one of this answer's cells is a copy or the cell a copy repeats. */
  public boolean hasACopy() {
    return kept != null && (copies.containsKey(kept.xCell()) || copies.containsValue(kept.xCell()) || copies.containsKey(kept.yCell()) || copies.containsValue(kept.yCell()));
  }

  /** whether the first cell only repeats the second. */
  private boolean repeats(int copy, int source) {
    return Integer.valueOf(source).equals(copies.get(copy));
  }

  /** whether nothing is left to ask: the player is proven and the room was found. */
  public boolean settled() {
    return kept != null && sure && room.length > 0;
  }
}
