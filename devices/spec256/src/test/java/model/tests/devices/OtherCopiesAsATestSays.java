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
package model.tests.devices;

import com.fpetrola.oozx.games.TheGame;
import com.fpetrola.oozx.plugins.TheSameGameElsewhere;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Other copies of a game as a test says they are. Found by everyone in this module, so it answers
 * nothing unless a test told it something, and forgets it again when the test is done.
 */
public class OtherCopiesAsATestSays implements TheSameGameElsewhere {
  private static final Map<String, List<String>> COPIES = new ConcurrentHashMap<>();
  private static final List<String> ASKED = new ArrayList<>();

  public static void say(String game, String... copies) {
    COPIES.put(game, List.of(copies));
  }

  public static synchronized List<String> asked() {
    return List.copyOf(ASKED);
  }

  public static synchronized void forget() {
    COPIES.clear();
    ASKED.clear();
  }

  @Override
  public List<String> with(TheGame asked, String kind) {
    String game = asked.origin();
    synchronized (OtherCopiesAsATestSays.class) {
      ASKED.add(game);
    }
    return "gfx".equals(kind) ? COPIES.getOrDefault(game, List.of()) : List.of();
  }
}
