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

import java.util.function.IntUnaryOperator;

/**
 * Where something that moves is kept, and how humanly it moves.
 *
 * @param rank how many different moves are as humanly made as this one or more, itself among them; copies of one another have one
 * @param score how little its moves can be foretold; from {@link #HUMAN} on they are as a person's
 * @param reading the way its value is kept, in words
 */
public record HumanPlace(int rank, double score, String reading, Where where) {
  /** what 95 of 100 mechanical moves do not come to. */
  public static final double HUMAN = 2.59;

  public boolean human() {
    return score > HUMAN;
  }

  public sealed interface Where {
    int NOWHERE = -1;

    /** the cell it is in with memory as it is now, {@link #NOWHERE} when it is in none or it cannot be told. */
    int address(IntUnaryOperator memory);
  }

  public record Cell(int address) implements Where {
    public int address(IntUnaryOperator memory) {
      return address;
    }
  }

  /**
   * A byte of a record that goes from one row of a table to another: the record is the one whose label is of that value.
   *
   * @param start the first cell of the table
   * @param length the cells of a row
   * @param offset of the byte in the row
   * @param y the byte of the same record that moves as its other coordinate, {@link #NOWHERE} when there is none
   */
  public record InRecord(int start, int length, int rows, int labelOffset, int label, int offset, int y) implements Where {
    public int address(IntUnaryOperator memory) {
      int row = row(memory);
      return row < 0 ? NOWHERE : start + row * length + offset;
    }

    /** where the other coordinate is now. */
    public int addressOfY(IntUnaryOperator memory) {
      int row = row(memory);
      return row < 0 || y < 0 ? NOWHERE : start + row * length + y;
    }

    private int row(IntUnaryOperator memory) {
      int found = NOWHERE;
      for (int row = 0; row < rows; row++)
        if ((memory.applyAsInt(start + row * length + labelOffset) & 0xFF) == label) {
          if (found >= 0)
            return NOWHERE;
          found = row;
        }
      return found;
    }
  }
}
