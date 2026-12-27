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

/**
 * A way a place can be kept in a cell, and the steps it takes when the cell is read so. What is not kept so moves no more
 * humanly for being read so, and thus every cell can be read in all the ways.
 */
interface Reading {
  /** the way it is read, in words. */
  String name();

  /**
   * @param before the cell before it in memory, or null when that one hardly changes
   * @return the steps, none when the cell is not kept so
   */
  Steps of(Changes cell, Changes before);
}
