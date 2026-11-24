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
 * The trace of a recording, with nothing written anywhere: the original game replayed on a bare
 * OOZ80 and what the {@link Tracer} heard of it, as the maps the techniques read.
 */
public final class Z80Trace {
  private final Z80Replay replay;

  public Z80Trace(String recording) throws Exception {
    replay = new Z80Replay(recording);
  }

  public Z80Trace(com.fpetrola.z80.ide.rzx.RzxFile recording) {
    replay = new Z80Replay(recording);
  }

  /** the trace into {@code into}, which keeps the tables it was made to keep. */
  public AnalysisDB into(AnalysisDB into) throws Exception {
    TraceListener listener = replay.listen(false);
    replay.run(listener);
    new AnalysisDump(listener.siteLines()).into(into);
    return into;
  }
}
