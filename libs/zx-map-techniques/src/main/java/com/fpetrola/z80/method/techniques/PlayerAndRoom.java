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

/**
 * WHERE THE PLAYER IS KEPT AND WHICH CELLS SAY THE ROOM, by one way of finding the player: watching the screen
 * ({@link PlayerPosition}) or following the keys ({@link PlayerByKeys}). Each way answers by itself, and
 * {@link #against} says which of two answers a map is better made from.
 *
 * @param kept null while the player is not found
 * @param room the cells that say the room; none while they are not found
 * @param sure whether who the player is was proven
 */
public record PlayerAndRoom(PlayerPosition.Kept kept, int[] room, boolean sure) {
  public static PlayerAndRoom byTheScreen(Timeline timeline, Store results) {
    return of(timeline, new CoordinatesScenario(results));
  }

  public static PlayerAndRoom told(Timeline timeline, Store results, int x, int y) {
    PlayerAndRoom answer = of(timeline, new CoordinatesScenario(results, new PlayerTold(x, y)));
    return new PlayerAndRoom(answer.kept, answer.room, false);
  }

  private static PlayerAndRoom of(Timeline timeline, CoordinatesScenario scenario) {
    Blackboard board = Engine.run(scenario, Capture.ofTimeline(timeline)).board();
    return new PlayerAndRoom(PlayerPosition.keptOn(board), RoomCell.on(board), board.ofType("player_x").stream().anyMatch(f -> f.proof().holds()));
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

  /** whether nothing is left to ask: the player is proven and the room was found. */
  public boolean settled() {
    return kept != null && sure && room.length > 0;
  }
}
