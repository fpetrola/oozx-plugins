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
package com.fpetrola.z80.method;

/**
 * Where a thing was seen drawn along one way of the screen, by its cell, in pixels: how many it moves for each unit of the cell,
 * where it begins when the cell holds 0, and its size.
 *
 * @param step 0 when not known
 * @param size 0 when where it is drawn is not known
 */
public record DrawnAt(double step, int from, int size) {
  public static final DrawnAt UNKNOWN = new DrawnAt(0, 0, 0);
}
