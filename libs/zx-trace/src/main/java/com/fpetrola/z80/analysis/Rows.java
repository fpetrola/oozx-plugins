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
 * Where the rows of a trace go: a SQLite file to keep, or straight into the {@link AnalysisDB}
 * the detectors read. One method per table, so a trace read back from its file and one filled in
 * memory are the same maps.
 */
public interface Rows {
  void site(int pc, String routine, int line, String kind, String index, String value, String statement,
            String equation);

  void siteRole(int pc, String channel, String role);

  void stat(AnalysisDB.Stat stat);

  void bulk(AnalysisDB.Bulk bulk);

  /** a data-flow edge. */
  void edge(AnalysisDB.Edge edge);

  /** a control-flow edge. */
  void jump(int src, int dst, long count);

  void flags(int pc, boolean readsFlags, boolean io);

  void interval(int pc, String op, int lo, int hi);

  void caller(int pc, String op, int caller, long count, int addrMin, int addrMax);

  void callerInterval(int pc, String op, int caller, int lo, int hi);

  void sample(int pc, String op, int address, int value, int hits, boolean saturated);

  void bulkSample(int pc, int source, int hits, boolean saturated);

  void targetRange(int pc, String register, int min, int max, long count);

  /** the constant a CP compared against; -1 when it was more than one. */
  void compare(int pc, int value, long count);

  /** every row has arrived. */
  default void done() throws Exception {
  }
}
