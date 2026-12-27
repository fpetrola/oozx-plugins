/*
 * Copyright (c) 2023-2026 Fernando Damian Petrola
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.fpetrola.oozx.speccy.tools.map;

import com.fpetrola.z80.analysis.PlayerByTrial.Answer;
import com.fpetrola.z80.analysis.PlayerByTrial.Found;
import com.fpetrola.z80.method.DrawnAt;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.util.Collections;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** What moves as a person is tried while the keys are followed: told when it is known, and never waited for when the keys say both cells. */
@Timeout(20)
class TheQuickSearchDelaysNothingTest {
  private static final Found QUICK = found(1, 2), SURE = found(3, 4), X_ALONE = new Found(answer(3, OptionalInt.empty()), null),
      NOTHING = new Found(new Answer(OptionalInt.empty(), OptionalInt.empty(), DrawnAt.UNKNOWN, DrawnAt.UNKNOWN, 0, "", List.of()), null);
  private final List<Found> said = Collections.synchronizedList(new ArrayList<>());

  @Test
  void theQuickAnswerIsToldBeforeTheKeysAreDone() {
    CountDownLatch told = new CountDownLatch(1);
    QuickAndSure.search(goOn -> QUICK, () -> {
      await(told);
      return SURE;
    }, found -> {
      said.add(found);
      told.countDown();
    }, said::add);
    assertEquals(List.of(QUICK, SURE), said);
  }

  @Test
  void theKeysDoNotWaitForIt() {
    CountDownLatch stopped = new CountDownLatch(1);
    QuickAndSure.search(goOn -> {
      while (goOn.getAsBoolean())
        Thread.onSpinWait();
      stopped.countDown();
      return QUICK;
    }, () -> SURE, said::add, said::add);
    assertEquals(List.of(SURE), said);
    await(stopped);
    assertEquals(List.of(SURE), said, "too late to be told");
  }

  @Test
  void whenTheKeysDoNotSayBothItIsWaitedFor() {
    for (Found less : List.of(X_ALONE, NOTHING)) {
      said.clear();
      CountDownLatch keysDone = new CountDownLatch(1);
      QuickAndSure.search(goOn -> {
        await(keysDone);
        return QUICK;
      }, () -> {
        keysDone.countDown();
        return less;
      }, said::add, said::add);
      assertEquals(List.of(QUICK, less), said);
    }
  }

  @Test
  void whenItSaysNothingOnlyTheKeysAreTold() {
    QuickAndSure.search(goOn -> null, () -> X_ALONE, said::add, said::add);
    assertEquals(List.of(X_ALONE), said);
  }

  @Test
  void whenTheKeysGiveUpItIsDoneAloneIfItGaveUpToo() {
    AtomicInteger times = new AtomicInteger();
    assertThrows(CancellationException.class, () -> QuickAndSure.search(goOn -> {
      if (times.incrementAndGet() == 1)
        throw new CancellationException();
      return QUICK;
    }, () -> {
      throw new CancellationException();
    }, said::add, said::add));
    assertEquals(List.of(QUICK), said);
  }

  private static void await(CountDownLatch latch) {
    try {
      latch.await();
    } catch (InterruptedException e) {
      throw new IllegalStateException(e);
    }
  }

  private static Found found(int x, int y) {
    return new Found(answer(x, OptionalInt.of(y)), null);
  }

  private static Answer answer(int x, OptionalInt y) {
    return new Answer(OptionalInt.of(x), y, DrawnAt.UNKNOWN, DrawnAt.UNKNOWN, 1, "", List.of(x));
  }
}
