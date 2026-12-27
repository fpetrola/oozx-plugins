package com.fpetrola.oozx.speccy.desktop;

import com.fpetrola.oozx.speccy.peripherals.MachineCore;

import java.nio.file.Path;
import java.util.function.Function;

/** The desk with its machines made from the name of a file, "" for one with none; here because the desk is made in its package. */
public final class DeskFromFiles {
  public static ZXSpectrumDesktopApp making(Function<String, MachineCore> byFile) {
    return new ZXSpectrumDesktopApp(session -> null,
        (game, model, like) -> byFile.apply(game == null ? "" : game.fileHandedTo(Path::toString)));
  }
}
