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

/** The value as it is: a leap from one side of the room to the other, as one goes into the next, is no step. */
final class PlainReading implements Reading {
  public String name() {
    return "plain";
  }

  public Steps of(Changes cell, Changes before) {
    int leap = HumanMoves.leapOver(cell.values());
    Steps steps = new Steps(cell.count());
    for (int i = 1; i <= cell.count(); i++)
      if (Math.abs(cell.value(i) - cell.value(i - 1)) <= leap)
        steps.add(cell.tick(i), cell.step(i));
    return steps;
  }
}
