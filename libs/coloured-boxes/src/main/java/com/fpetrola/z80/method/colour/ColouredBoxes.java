package com.fpetrola.z80.method.colour;

import dev.crystal.plugins.api.RoleInterface;

import java.io.File;

/**
 * THE BOXES BY COLOUR OF A RECORDING, from whoever can carry colours through it (Spec256): the RAM in zones, each a tag, and where
 * each tag is on the screen frame by frame. It costs tens of seconds, so it is asked in the background and kept. Found among the
 * plugins by whoever wants it - the live map - which then needs not know who answers.
 */
@RoleInterface
public interface ColouredBoxes {
  /**
   * The boxes of the RAM in zones of 1 KB over the frames [from, to) of the recording in the file, the recording played from its
   * start, each track by its {@link ZoneTag}.
   */
  BoxesByTag<ZoneTag> of(File recording, int from, int to);
}
