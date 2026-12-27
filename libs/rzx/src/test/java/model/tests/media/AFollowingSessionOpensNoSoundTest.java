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

package model.tests.media;

import com.fpetrola.oozx.rzx.RzxRecorder;
import com.fpetrola.oozx.rzx.RzxSession;
import org.junit.jupiter.api.Test;

import java.io.File;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A session following the game being played is made in the middle of it: to open the card of sound, and to wait for it to drain to close it, stops the game over half a second. */
class AFollowingSessionOpensNoSoundTest {
  @Test
  void theCardIsNotAskedForAtAll() throws Exception {
    File recording = model.harness.TestFiles.testFile("/rzx/jsw-full.rzx");
    int before = AMixerAskedFor.TIMES.get();
    RzxSession played = RzxSession.open(recording);
    assertTrue(AMixerAskedFor.TIMES.get() > before, "one that is heard asks for it, or nothing is told by this");
    played.quiet();
    RzxRecorder recorder = new RzxRecorder(played.getSpeccy());
    for (int frame = 0; frame < 50; frame++) played.playFrame();
    int asked = AMixerAskedFor.TIMES.get();
    RzxSession following = RzxSession.follow(recorder);
    assertEquals(asked, AMixerAskedFor.TIMES.get());
    assertTrue(following.playFrame());
    recorder.stop();
    played.release();
    following.release();
  }
}
