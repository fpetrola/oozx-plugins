package com.fpetrola.oozx.speccy.tools.map;

import com.fpetrola.z80.analysis.RecordCells;
import com.fpetrola.z80.analysis.RecordCells.Labelled;
import com.fpetrola.z80.method.Timeline;
import com.fpetrola.z80.method.techniques.HumanMoves;
import com.fpetrola.z80.method.techniques.HumanPlace;
import com.fpetrola.z80.method.techniques.HumanPlace.InRecord;

/** The cells to try before the keys are followed: those of the moves that are the least to be foretold ({@link HumanMoves#places}). */
final class LeastForetold {
  /** how many different moves: the copies of one another are one. */
  private static final int MOVES = 8;

  private LeastForetold() {
  }

  /** The record a byte was told of. */
  static Labelled labelled(InRecord byte_) {
    return new Labelled(byte_.start(), byte_.length(), byte_.rows(), byte_.labelOffset(), byte_.label());
  }

  /** @param records where a byte of a record that goes from row to row gets its number */
  static int[] cells(Timeline played, RecordCells records) {
    return HumanMoves.places(played).stream().filter(place -> place.rank() <= MOVES).map(HumanPlace::where)
        .mapToInt(where -> where instanceof InRecord record ? records.cellOf(labelled(record), record.offset()) : ((HumanPlace.Cell) where).address()).distinct().toArray();
  }
}
