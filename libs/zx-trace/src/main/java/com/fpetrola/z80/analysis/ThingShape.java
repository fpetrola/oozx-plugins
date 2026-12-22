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

/**
 * What "looks like one thing" on the screen (lift's CallGroups rule): a drawing at most {@code maxCols} byte columns wide and
 * {@code maxRows} pixel rows high, with at least {@code minFill} of that box written. The size keeps out the call that paints the
 * room; the fill keeps out a call whose drawings are few bytes spread over a box that would fit a big object.
 */
public record ThingShape(int maxCols, int maxRows, double minFill) {
  /** lift's thresholds, the starting point Fernando approved: 8 cells x 48 rows, 20 % filled (to be measured in phase 4). */
  public ThingShape() {
    this(8, 48, 0.20);
  }

  public boolean fits(ScreenPatch patch) {
    return !patch.isEmpty() && patch.cols() <= maxCols && patch.rows() <= maxRows && patch.size() >= minFill * patch.cols() * patch.rows();
  }
}
