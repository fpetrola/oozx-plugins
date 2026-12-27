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

import com.fpetrola.z80.analysis.PlayerByTrial.Found;

import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Two searches of the same frames made at once: a quick one, whose answer is told as soon as there is one, and that by the keys,
 * told after it whatever it says, and as soon as without the quick one when it says both cells.
 */
final class QuickAndSure {
  private final Consumer<Found> quickSaid, sureSaid;
  private boolean decided;

  private QuickAndSure(Consumer<Found> quickSaid, Consumer<Found> sureSaid) {
    this.quickSaid = quickSaid;
    this.sureSaid = sureSaid;
  }

  /**
   * @param quick given what tells it to go on; null, or a {@link CancellationException}, for no answer
   * @param sure  when it fails so does this, once the quick one, that is then done again if it had to give up, is told
   */
  static void search(Function<BooleanSupplier, Found> quick, Supplier<Found> sure, Consumer<Found> quickSaid, Consumer<Found> sureSaid) {
    new QuickAndSure(quickSaid, sureSaid).search(quick, sure);
  }

  private void search(Function<BooleanSupplier, Found> quick, Supplier<Found> sure) {
    CompletableFuture<Boolean> over = new CompletableFuture<>();
    Thread beside = new Thread(() -> {
      boolean done = false;
      try {
        done = quickly(quick);
      } finally {
        over.complete(done);
      }
    }, "map-moves");
    beside.setDaemon(true);
    beside.setPriority(Thread.MIN_PRIORITY);
    beside.start();
    Found said;
    try {
      said = sure.get();
    } catch (RuntimeException | LinkageError failed) {
      // it may have been for want of memory: alone there is more
      if (!over.join())
        quickly(quick);
      throw failed;
    }
    if (said.answer().x().isPresent() && said.answer().y().isPresent())
      synchronized (this) {
        decided = true;
      }
    else
      over.join();
    sureSaid.accept(said);
  }

  /** Whether it was done to the end. */
  private boolean quickly(Function<BooleanSupplier, Found> quick) {
    try {
      Found found = quick.apply(() -> !isDecided());
      synchronized (this) {
        if (found != null && !decided)
          quickSaid.accept(found);
      }
      return true;
    } catch (RuntimeException | LinkageError | OutOfMemoryError gaveUp) {
      return false;
    }
  }

  private synchronized boolean isDecided() {
    return decided;
  }
}
