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

import com.fpetrola.z80.method.Timeline;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.IntFunction;

/**
 * The records of a table that go from row to row, each followed by its label: the byte that goes with the record, hardly ever
 * takes a value no row had, and one of whose values only one row holds at a time.
 */
final class FollowedRecords {
  private static final int VALUES = 256, CHANGES = 20, UNKNOWN = -1;
  /** new values a label can take, rows that can share one, and how much of the time one of them has to be in a row alone. */
  private static final double NEW = 0.3, SHARED = 0.12, ALONE = 0.5, ALONE_TO_FOLLOW = 0.3, NEW_WEIGHS = 0.2, KNOWN = 0.8;
  private static final int ROWS_GONE_THROUGH = 5;

  /** A byte of the record of a label, over time. */
  record Followed(int label, int offset, Changes changes) {
  }

  private final SwappedTable table;
  private final Timeline timeline;
  private final int[] start;
  private final boolean[] known;
  final int labelOffset;
  final List<Followed> all;

  private FollowedRecords(SwappedTable table, Timeline timeline, IntFunction<Changes> cells) {
    this.table = table;
    this.timeline = timeline;
    start = new int[table.rows() * table.length()];
    known = new boolean[start.length];
    for (int at = 0; at < start.length; at++) {
      Changes changes = table.start() + at < 0x10000 ? cells.apply(table.start() + at) : null;
      known[at] = changes != null;
      start[at] = changes == null ? UNKNOWN : changes.value(0);
    }
    Labels labels = new Labels();
    replay(labels);
    labelOffset = labels.best();
    if (labelOffset < 0)
      all = List.of();
    else {
      Follower follower = new Follower(labels.toFollow(labelOffset));
      replay(follower);
      all = follower.followed();
    }
  }

  /** @param cells the changes of each cell, null for those that never change */
  static FollowedRecords of(SwappedTable table, Timeline timeline, IntFunction<Changes> cells) {
    return new FollowedRecords(table, timeline, cells);
  }

  private interface Replay {
    /** the cells of the table that changed in a tick, counted from its start, with the table before it, and the values they take. */
    void tick(int tick, int[] table, int[] cells, int[] values, int count);

    void end(int ticks);
  }

  private void replay(Replay replay) {
    int[] now = start.clone(), cells = new int[now.length], values = new int[now.length];
    for (int tick = 1; tick < timeline.ticks(); tick++) {
      int count = 0;
      for (int change = timeline.firstChange(tick); change < timeline.firstChange(tick + 1); change++) {
        int at = timeline.address(change) - table.start();
        if (at >= 0 && at < now.length && known[at]) {
          cells[count] = at;
          values[count++] = timeline.value(change);
        }
      }
      if (count == 0)
        continue;
      replay.tick(tick, now, cells, values, count);
      for (int i = 0; i < count; i++)
        now[cells[i]] = values[i];
    }
    replay.end(timeline.ticks());
  }

  /** the row that alone has the value in a column, -1 when none has it or several do. */
  private int alone(int[] now, int offset, int value) {
    int found = -1;
    for (int row = 0; row < table.rows(); row++)
      if (now[row * table.length() + offset] == value) {
        if (found >= 0)
          return -1;
        found = row;
      }
    return found;
  }

  /** How long each value of each byte is in one row alone, and in several. */
  private final class Labels implements Replay {
    private final int length = table.length();
    private final int[] rows = new int[length * VALUES], since = new int[rows.length], alone = new int[rows.length], shared = new int[rows.length], last = new int[rows.length], gone = new int[rows.length];
    private final int[] changes = new int[length], news = new int[length];
    private int ticks;

    Labels() {
      for (int at = 0; at < start.length; at++)
        if (known[at])
          rows[at % length * VALUES + start[at]]++;
      for (int each = 0; each < rows.length; each++)
        last[each] = rows[each] == 1 ? alone(start, each / VALUES, each % VALUES) : -1;
    }

    public void tick(int tick, int[] table, int[] cells, int[] values, int count) {
      for (int i = 0; i < count; i++) {
        int offset = cells[i] % length;
        changes[offset]++;
        news[offset] += rows[offset * VALUES + values[i]] == 0 ? 1 : 0;
      }
      int[] after = table.clone();
      for (int i = 0; i < count; i++) {
        int offset = cells[i] % length * VALUES;
        count(offset + table[cells[i]], tick);
        count(offset + values[i], tick);
        after[cells[i]] = values[i];
      }
      for (int i = 0; i < count; i++) {
        int offset = cells[i] % length * VALUES;
        rows[offset + table[cells[i]]]--;
        rows[offset + values[i]]++;
      }
      for (int i = 0; i < count; i++) {
        settle(cells[i] % length * VALUES + table[cells[i]], after);
        settle(cells[i] % length * VALUES + values[i], after);
      }
    }

    private void count(int each, int tick) {
      alone[each] += rows[each] == 1 ? tick - since[each] : 0;
      shared[each] += rows[each] > 1 ? tick - since[each] : 0;
      since[each] = tick;
    }

    private void settle(int each, int[] now) {
      int row = rows[each] == 1 ? alone(now, each / VALUES, each % VALUES) : -1;
      if (row < 0 || row == last[each])
        return;
      gone[each] += last[each] < 0 ? 0 : 1;
      last[each] = row;
    }

    public void end(int ticks) {
      this.ticks = ticks;
      for (int each = 0; each < rows.length; each++)
        count(each, ticks);
    }

    /** the byte that is the best label, -1 when none is one. */
    int best() {
      int best = -1;
      double most = 0, itsNews = 0;
      for (int offset = 0; offset < length; offset++) {
        double fresh = (double) news[offset] / Math.max(1, changes[offset]);
        if (changes[offset] < CHANGES || fresh > NEW)
          continue;
        for (int each = offset * VALUES; each < (offset + 1) * VALUES; each++) {
          double good = (double) alone[each] / ticks - NEW_WEIGHS * fresh;
          if (gone[each] >= ROWS_GONE_THROUGH && fits(each, ALONE) && (good > most || good == most && fresh < itsNews)) {
            best = offset;
            most = good;
            itsNews = fresh;
          }
        }
      }
      return best;
    }

    int[] toFollow(int offset) {
      int[] fitting = new int[VALUES];
      int count = 0;
      for (int value = 0; value < VALUES; value++)
        if (fits(offset * VALUES + value, ALONE_TO_FOLLOW))
          fitting[count++] = value;
      return Arrays.copyOf(fitting, count);
    }

    private boolean fits(int each, double leastAlone) {
      return (double) shared[each] / ticks <= SHARED && (double) alone[each] / ticks >= leastAlone;
    }
  }

  /** The bytes of the record of each label, while one row alone has it. */
  private final class Follower implements Replay {
    private final int length = table.length();
    private final int[] labels, row, since;
    private final int[][] heldIn, changes, counts;
    private int[] now = start;

    Follower(int[] labels) {
      this.labels = labels;
      row = new int[labels.length];
      since = new int[labels.length];
      heldIn = new int[labels.length][table.rows()];
      counts = new int[labels.length][length];
      changes = new int[labels.length * length][];
      Arrays.fill(row, -1);
      look(0, null);
    }

    public void tick(int tick, int[] table, int[] cells, int[] values, int count) {
      now = table.clone();
      boolean[] touched = new boolean[FollowedRecords.this.table.rows()];
      for (int i = 0; i < count; i++) {
        now[cells[i]] = values[i];
        touched[cells[i] / length] = true;
      }
      look(tick, touched);
    }

    private void look(int tick, boolean[] touched) {
      for (int each = 0; each < labels.length; each++) {
        int at = alone(now, labelOffset, labels[each]);
        if (at != row[each])
          moved(each, tick, at);
        else if (at < 0 || !touched[at])
          continue;
        for (int offset = 0; at >= 0 && offset < length; offset++)
          if (offset != labelOffset && known[at * length + offset])
            took(each, offset, tick, now[at * length + offset]);
      }
    }

    private void moved(int each, int tick, int to) {
      if (row[each] >= 0)
        heldIn[each][row[each]] += tick - since[each];
      row[each] = to;
      since[each] = tick;
    }

    /** the first value it is seen with comes first, with no change. */
    private void took(int each, int offset, int tick, int value) {
      int series = each * length + offset, count = counts[each][offset];
      if (count > 0 && (changes[series][count - 1] & 0xFF) == value)
        return;
      changes[series] = count == 0 ? new int[64] : count == changes[series].length ? Arrays.copyOf(changes[series], count * 2) : changes[series];
      changes[series][count] = tick << 8 | value;
      counts[each][offset]++;
    }

    public void end(int ticks) {
      for (int each = 0; each < labels.length; each++)
        moved(each, ticks, -1);
    }

    List<Followed> followed() {
      List<Followed> followed = new ArrayList<>();
      for (int each = 0; each < labels.length; each++)
        for (int offset = 0; offset < length; offset++) {
          int count = counts[each][offset];
          int[] its = changes[each * length + offset];
          if (count > Changes.LEAST && mostlyKnown(each, offset))
            followed.add(new Followed(labels[each], offset, new Changes(its[0] & 0xFF, Arrays.copyOfRange(its, 1, count))));
        }
      return followed;
    }

    private boolean mostlyKnown(int each, int offset) {
      int held = 0, knownThen = 0;
      for (int at = 0; at < table.rows(); at++) {
        held += heldIn[each][at];
        knownThen += known[at * length + offset] ? heldIn[each][at] : 0;
      }
      return knownThen >= KNOWN * held;
    }
  }
}
