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

import com.fpetrola.z80.method.Blackboard;
import com.fpetrola.z80.method.Capture;
import com.fpetrola.z80.method.Technique;
import com.fpetrola.z80.method.Trace;
import com.fpetrola.z80.method.techniques.DispatchCascade;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.NavigableSet;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * THE SEVENTH PORT, and the first of the TRACE pipeline. What made it possible is the
 * {@link Trace} port: the technique follows {@code read -> compare -> branch -> destination}
 * over an interface with six methods and does not know there is an {@code AnalysisDB} on the
 * other side.
 *
 * <p>The proof that it deduces the same is elsewhere -{@code DispatchFinderTest} passing
 * untouched and the report over the DD trace coming out byte-identical, 19 cells that decide-.
 * What this test adds is the port's own contract, and in particular the answer for a run with
 * NO trace: a technique that needs the other pipeline says so instead of pretending it found
 * nothing. That distinction is the whole reason {@code noData} exists.
 *
 * <p>The trace here is written by hand rather than read from a database, which is the other
 * thing the port buys: three links of the chain can be stated in twenty lines and checked
 * without a 35 MB file.
 */
class PortedDispatchTest {
  /** a cascade written by hand: one read, two compares, three branches, three destinations. */
  private Trace cascade() {
    return new Trace() {
      public List<Site> reads() {
        return List.of(new Site(100, 0x8100, 0x8100));
      }

      public Site writeAt(int pc) {
        return null;
      }

      public List<Edge> edgesOut(int pc) {
        return switch (pc) {
          case 100 -> List.of(new Edge(100, 200, "VAL", 10));   // read -> compare
          case 200 -> List.of(new Edge(200, 300, "COND", 10), new Edge(200, 310, "COND", 10),
              new Edge(200, 320, "COND", 10));                  // compare -> branches
          default -> List.of();
        };
      }

      public List<Edge> cfgOut(int pc) {
        return switch (pc) {
          case 300 -> List.of(new Edge(300, 301, "", 5), new Edge(300, 900, "", 9));
          case 310 -> List.of(new Edge(310, 311, "", 5), new Edge(310, 910, "", 9));
          case 320 -> List.of(new Edge(320, 321, "", 5), new Edge(320, 920, "", 9));
          default -> List.of();
        };
      }

      public String routineOf(int pc) {
        return "$rutina";
      }

      public NavigableSet<Integer> sites() {
        return new TreeSet<>(List.of(100, 200, 300, 301, 310, 311, 320, 321, 900, 910, 920));
      }

      public Integer compareValue(int pc) {
        return pc == 200 ? 7 : null;
      }
    };
  }

  private Capture withTrace(Trace trace) {
    return new Capture() {
      public Trace trace() {
        return trace;
      }

      public int frames() {
        return 0;
      }

      public List<Profile> profiles() {
        return List.of();
      }

      public Profile profile(int addr) {
        return new Profile(addr, 0, 0, -1, -1, -1);
      }

      public List<Event> events() {
        return List.of();
      }

      public int[] leaves(int set) {
        return new int[0];
      }

      public List<Access> accesses() {
        return List.of();
      }

      public List<Instance> instances() {
        return List.of();
      }
    };
  }

  @Test
  void aCascadeOfThreeIsADispatch() {
    List<DispatchCascade.Dispatch> d = new DispatchCascade().analyze(cascade());

    assertEquals(1, d.size(), "one cell decides");
    assertEquals(0x8100, d.get(0).cell());
    assertEquals(3, d.get(0).exits(), "three destinations, one per branch");
  }

  /**
   * The fall-through is not a destination. Of the two exits the cfg records, one is the site
   * next in program order -"the condition did not hold"- and taking it as the destination would
   * make a value point at the next compare of the same cascade.
   */
  @Test
  void theFallThroughIsNotADestination() {
    List<DispatchCascade.Dispatch> d = new DispatchCascade().analyze(cascade());

    assertTrue(d.get(0).destinations().containsAll(List.of(900, 910, 920)),
        "the handlers: " + d.get(0).destinations());
    assertFalse(d.get(0).destinations().contains(301), "301 is the fall-through of 300");
  }

  /** the value comes from the CP that ORIGINATES the COND edge, so it comes out exact. */
  @Test
  void theValueComesFromTheCompare() {
    List<DispatchCascade.Dispatch> d = new DispatchCascade().analyze(cascade());

    assertEquals(1, d.get(0).withValue(), "one compare, one value");
    assertTrue(d.get(0).valueToDestination().containsKey(7), d.get(0).valueToDestination() + "");
  }

  /** a run with no trace says so: it did not find nothing, it could not look. */
  @Test
  void withoutATrace_presentsItselfAsNoData() {
    Technique.Result r = new DispatchCascade().run(withTrace(null), Blackboard.EMPTY);

    assertFalse(r.ran());
    assertTrue(r.noData().contains("has no trace attached"), r.noData());
  }

  @Test
  void withATrace_itRuns() {
    Technique.Result r = new DispatchCascade().run(withTrace(cascade()), Blackboard.EMPTY);

    assertTrue(r.ran());
    assertEquals(1, r.facts().size());
    assertEquals("deciding_cell", r.facts().get(0).type());
  }
}
