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
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The places of a game played in order of how humanly they move, each read in every way a place is known to be kept in. */
final class PlacesInOrder {
  private static final Reading PLAIN = new PlainReading();
  private static final List<Reading> SELDOM = List.of(new ColumnReading(), new RowReading(), new ScreenLineReading());
  /** how many different moves are looked at for copies of one another. */
  private static final int LOOKED_AT = 60;

  private record Found(HumanPlace.Where where, String reading, Unforetold moves, Changes changes) {
    double score() {
      return moves.score();
    }

    Found as(Unforetold original) {
      return new Found(where, reading, original, changes);
    }
  }

  private final Timeline timeline;
  private final Changes[] cells = new Changes[0x10000];

  private PlacesInOrder(Timeline timeline) {
    this.timeline = timeline;
    for (int cell = Screen.END; cell < cells.length; cell++)
      if (timeline.changesOf(cell).length > 0)
        cells[cell] = Changes.of(timeline, cell);
  }

  /** @param followingRecords whether the cells of a table whose records change rows give way to the records themselves */
  static List<HumanPlace> of(Timeline timeline, boolean followingRecords) {
    PlacesInOrder places = new PlacesInOrder(timeline);
    List<Found> found = places.inCells();
    return ranked(copiesAsOne(followingRecords ? places.followingRecords(found) : found));
  }

  /** The bytes of the records of the table there is that move as a person, more so than its cells or not. */
  static List<HumanPlace.InRecord> records(Timeline timeline) {
    PlacesInOrder places = new PlacesInOrder(timeline);
    SwappedTable table = SwappedTable.in(timeline, cell -> places.cells[cell]);
    return table == null ? List.of() : found(table, FollowedRecords.of(table, timeline, cell -> places.cells[cell])).stream()
        .filter(each -> each.score() > HumanPlace.HUMAN).map(each -> (HumanPlace.InRecord) each.where()).toList();
  }

  private List<Found> inCells() {
    List<Found> found = new ArrayList<>();
    for (int cell = Screen.END; cell < cells.length; cell++)
      if (cells[cell] != null && cells[cell].enough())
        found.add(read(new HumanPlace.Cell(cell), cells[cell], cells[cell - 1]));
    return found;
  }

  /** Read the way it moves the most humanly; the plain one only when it is more so than the others. */
  private static Found read(HumanPlace.Where where, Changes changes, Changes before) {
    Found best = null;
    for (Reading reading : SELDOM) {
      Unforetold moves = Unforetold.of(reading.of(changes, before != null && before.enough() ? before : null));
      if (moves != Unforetold.NOTHING && (best == null || moves.score() > best.score()))
        best = new Found(where, reading.name(), moves, changes);
    }
    Unforetold plain = Unforetold.of(PLAIN.of(changes, before));
    return best != null && best.score() >= plain.score() ? best : new Found(where, PLAIN.name(), plain, changes);
  }

  /** When a record moves more humanly than any cell of its table, the bytes followed take the place of the cells they were in. */
  private List<Found> followingRecords(List<Found> found) {
    SwappedTable table = SwappedTable.in(timeline, cell -> cells[cell]);
    if (table == null)
      return found;
    FollowedRecords records = FollowedRecords.of(table, timeline, cell -> cells[cell]);
    List<Found> followed = found(table, records);
    double best = followed.stream().mapToDouble(Found::score).max().orElse(0),
        bestCell = found.stream().filter(each -> table.holds(cellOf(each))).mapToDouble(Found::score).max().orElse(0);
    if (best < Math.max(bestCell, HumanPlace.HUMAN))
      return found;
    boolean[] offsets = new boolean[table.length()];
    records.all.forEach(each -> offsets[each.offset()] = true);
    List<Found> all = new ArrayList<>(found);
    all.removeIf(each -> table.holds(cellOf(each)) && offsets[(cellOf(each) - table.start()) % table.length()]);
    all.addAll(followed);
    return all;
  }

  private static int cellOf(Found found) {
    return ((HumanPlace.Cell) found.where()).address();
  }

  private static List<Found> found(SwappedTable table, FollowedRecords records) {
    Map<Integer, List<FollowedRecords.Followed>> byLabel = new LinkedHashMap<>();
    records.all.forEach(each -> byLabel.computeIfAbsent(each.label(), label -> new ArrayList<>()).add(each));
    List<Found> found = new ArrayList<>();
    byLabel.forEach((label, record) -> {
      List<Found> read = record.stream().map(each -> read(null, each.changes(), null)).toList();
      int column = 0;
      for (int i = 1; i < read.size(); i++)
        if (read.get(i).score() > read.get(column).score())
          column = i;
      int y = OtherCoordinate.of(record.get(column), record);
      for (int i = 0; i < read.size(); i++)
        found.add(new Found(new HumanPlace.InRecord(table.start(), table.length(), table.rows(), records.labelOffset, label, record.get(i).offset(), y),
            read.get(i).reading(), read.get(i).moves(), read.get(i).changes()));
    });
    return found;
  }

  /** Those first in order that are copies of one another take the moves of the first of them. */
  private static List<Found> copiesAsOne(List<Found> found) {
    List<Found> ordered = new ArrayList<>(found);
    ordered.sort(Comparator.comparingDouble(Found::score).reversed());
    Map<Unforetold, Unforetold> seen = new HashMap<>();
    Map<Unforetold, Runs> originals = new LinkedHashMap<>();
    for (int i = 0; i < ordered.size() && ordered.get(i).score() > HumanPlace.HUMAN; i++) {
      Found each = ordered.get(i);
      if (!seen.containsKey(each.moves())) {
        if (seen.size() == LOOKED_AT)
          break;
        Runs runs = Runs.of(each.changes());
        Unforetold original = originals.entrySet().stream().filter(one -> runs.sameAs(one.getValue())).map(Map.Entry::getKey).findFirst().orElse(each.moves());
        originals.putIfAbsent(original, runs);
        seen.put(each.moves(), original);
      }
      ordered.set(i, each.as(seen.get(each.moves())));
    }
    ordered.removeIf(each -> each.score() == 0);
    ordered.sort(Comparator.comparingDouble(Found::score).reversed());
    return ordered;
  }

  private static List<HumanPlace> ranked(List<Found> ordered) {
    List<HumanPlace> places = new ArrayList<>();
    for (int i = 0, to, rank = 0; i < ordered.size(); i = to) {
      to = i + 1;
      while (to < ordered.size() && ordered.get(to).score() == ordered.get(i).score())
        to++;
      rank += (int) ordered.subList(i, to).stream().map(Found::moves).distinct().count();
      for (Found each : ordered.subList(i, to))
        places.add(new HumanPlace(rank, each.score(), each.reading(), each.where()));
    }
    return places;
  }
}
