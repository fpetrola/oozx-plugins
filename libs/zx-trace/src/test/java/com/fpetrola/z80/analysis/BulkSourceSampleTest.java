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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Freezes the producer half of the per-fill source sample: the distinct addresses a bulk site
 * copied FROM, which is the one thing {@code src_min}/{@code src_max} cannot report — they say
 * where the source travelled, never in what step.
 */
public class BulkSourceSampleTest {
  private static final int SITE = 0x9b82;

  @BeforeEach
  public void reset() {
    Tracer.reset();
  }

  /** the distinct sources, with how often each happened. */
  @Test
  public void everyDistinctSourceIsKeptWithItsCount() {
    for (int round = 0; round < 3; round++)
      for (int i = 0; i < 4; i++)
        Tracer.bulk(SITE, 39753 + i * 23, 37000, 11);
    assertEquals(4, Tracer.bSrcN[SITE]);
    assertFalse(Tracer.bSrcFull[SITE]);
    for (int i = 0; i < 4; i++) {
      assertEquals(39753 + i * 23, Tracer.bSrcs[SITE][i]);
      assertEquals(3, Tracer.bSrcHits[SITE][i], "each was seen once per round");
    }
  }

  /**
   * The step is 23 and the copy is 11 bytes long: the aggregate says the source spanned 69,
   * which is not a whole number of 11s, and that is exactly the case the sample exists for.
   */
  @Test
  public void theSampleSeparatesTheStepFromTheCopyLength() {
    for (int i = 0; i < 4; i++)
      Tracer.bulk(SITE, 39753 + i * 23, 37000, 11);
    assertEquals(39753, Tracer.bSrcMin[SITE]);
    assertEquals(39753 + 69, Tracer.bSrcMax[SITE]);
    int span = Tracer.bSrcMax[SITE] - Tracer.bSrcMin[SITE];
    assertNotEquals(0, span % 11, "69 is not a whole number of 11s, so the aggregate explains nothing");
    int step = Tracer.bSrcs[SITE][1] - Tracer.bSrcs[SITE][0];
    assertEquals(23, step, "but the sample says the step outright");
    assertEquals(0, span % step, "and then the span IS a whole number of entries");
  }

  /** past the cap the site claims nothing, and says so — the same contract as the read sample. */
  @Test
  public void pastTheCapTheSiteIsSaturatedAndStopsGrowing() {
    for (int i = 0; i < Tracer.SAMPLE_CAP + 50; i++)
      Tracer.bulk(SITE, 1000 + i, 37000, 2);
    assertTrue(Tracer.bSrcFull[SITE]);
    assertTrue(Tracer.bSrcN[SITE] <= Tracer.SAMPLE_CAP, "it stops at the cap, it does not keep growing");
  }

  /** a zero-length copy is not a copy, and a negative site is not a site. */
  @Test
  public void nonCopiesAreNotSampled() {
    Tracer.bulk(SITE, 39753, 37000, 0);
    Tracer.bulk(-1, 39753, 37000, 11);
    assertEquals(0, Tracer.bSrcN[SITE]);
  }

  /** and reset clears it, or the next capture would inherit this one's sources. */
  @Test
  public void resetClearsTheSample() {
    Tracer.bulk(SITE, 39753, 37000, 11);
    assertEquals(1, Tracer.bSrcN[SITE]);
    Tracer.reset();
    assertEquals(0, Tracer.bSrcN[SITE]);
    assertNull(Tracer.bSrcs[SITE]);
    assertFalse(Tracer.bSrcFull[SITE]);
  }
}
