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
package com.fpetrola.z80.scenario;

import com.fpetrola.z80.method.Timeline;
import com.fpetrola.z80.method.techniques.HumanMoves;
import com.fpetrola.z80.method.techniques.HumanPlace;
import com.fpetrola.z80.method.techniques.HumanPlace.InRecord;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** When a cell of a table moves more humanly than its records, the order keeps the cells; the records are still told to who asks for them. */
class TheRecordsOfATableAreToldBesideTheOrderTest {
  private static final int TABLE = 0x9000, SIZE = 6, TICKS = 8000;
  private static final Timeline PLAYED = played();

  @Test
  void theRecordsTheOrderLeavesOutAreTold() {
    List<HumanPlace> places = HumanMoves.places(PLAYED);
    assertTrue(places.stream().noneMatch(place -> place.where() instanceof InRecord), "the order is of the cells: " + places.get(0));
    List<InRecord> records = HumanMoves.records(PLAYED);
    assertTrue(records.stream().anyMatch(its -> its.start() == TABLE && its.length() == SIZE && its.labelOffset() == 0 && its.label() == 0 && its.offset() == 3), records.toString());
  }

  @Test
  void onlyWhatMovesAsAPersonIsTold() {
    assertTrue(HumanMoves.records(PLAYED).stream().noneMatch(its -> its.offset() == 1 || its.offset() == 5), "neither what never changes nor the drawing");
  }

  @Test
  void withoutATableThereAreNone() {
    assertEquals(List.of(), HumanMoves.records(PLAYED.first(20)));
    assertEquals(List.of(), HumanMoves.records(null));
  }

  /** four records of six cells: label, two that never matter, the column, the row, a drawing. That labelled 0 walks a little and changes rows with the next all the time; in the third row, nearly always, one that walks more, labelled as the last. */
  private static Timeline played() {
    int[] walks = walked(21, 9, 14, 240), rows = walked(22, 9, 14, 100), more = walked(23, 40, 41, 240);
    int[] memory = new int[0x10000], order = {0, 1, 2, 3};
    Timeline.Builder builder = null;
    for (int tick = 0; tick < TICKS; tick++) {
      int first = tick % 9 == 8 ? 0 : tick % 2000 == 1000 ? 2 : -1;
      if (first >= 0) {
        int its = order[first];
        order[first] = order[first + 1];
        order[first + 1] = its;
      }
      for (int at = 0; at < order.length; at++) {
        int[] record = switch (order[at]) {
          case 0 -> new int[]{0, 7, 9, walks[tick], rows[tick], tick / 3 % 4};
          case 1 -> new int[]{1, 8, 10, 100, 30, 40 + tick / 5 % 4};
          case 2 -> new int[]{5, 9, 11, more[tick], 60, 50 + tick / 5 % 4};
          default -> new int[]{5, 10, 12, 130, 90, 60 + tick / 5 % 4};
        };
        System.arraycopy(record, 0, memory, TABLE + at * SIZE, SIZE);
      }
      memory[0x5C00] = ~tick & 1;
      if (builder == null)
        builder = new Timeline.Builder("by hand", address -> memory[address]);
      builder.sample(0, tick, address -> memory[address]);
    }
    return builder.build();
  }

  private static int[] walked(long seed, int longest, int rests, int last) {
    Random random = new Random(seed);
    int[] values = new int[TICKS];
    int holding = 0, resting = 0, way = 1, at = last / 2;
    for (int tick = 0; tick < values.length; tick++) {
      if (holding > 0) {
        holding--;
        at = Math.floorMod(at + way, last + 1);
      } else if (resting > 0)
        resting--;
      else {
        holding = 1 + random.nextInt(longest);
        resting = random.nextInt(rests);
        way = random.nextBoolean() ? 1 : -1;
      }
      values[tick] = at;
    }
    return values;
  }
}
