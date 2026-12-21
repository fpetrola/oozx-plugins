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


package com.fpetrola.oozx.speccy.devices.spec256;

import dev.plugdesk.app.TellsThePerson;

import com.fpetrola.oozx.speccy.machine.SpectrumMachine;
import com.fpetrola.oozx.speccy.modules.display.Colouring;
import com.fpetrola.oozx.speccy.modules.display.Display;
import com.fpetrola.oozx.speccy.modules.display.Painting;
import com.fpetrola.oozx.speccy.modules.display.Picture;
import com.fpetrola.oozx.speccy.modules.memory.SpectrumMemory;
import com.fpetrola.oozx.speccy.modules.z80.Processors;
import com.fpetrola.oozx.speccy.peripherals.AbstractPeripheral;
import com.fpetrola.oozx.speccy.peripherals.FilesOfItsOwn;
import com.fpetrola.oozx.speccy.modules.z80.Cpu;
import com.google.inject.Inject;
import com.google.inject.Provider;
import dev.plugdesk.app.Configuration;
import com.google.inject.Singleton;

import com.fpetrola.oozx.formats.SnapshotFormat;
import com.fpetrola.oozx.plugins.TheSameGameElsewhere;
import dev.plugdesk.app.Plugins;
import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/**
 * A game in 256 colours for as long as one is loaded: a snapshot with its colours in a file
 * beside it puts the machine on the nine processors, and anything else puts it back where it was.
 * <p>
 * It has no ports and no machine has it on board. What it is, is a session: it starts when the
 * colours arrive and ends at a reset, at a change of machine, or at the next snapshot, which
 * starts another on nine processors built for it if it brings colours of its own. While it lasts
 * it is also who paints the screen, because the pixels are on its planes and not in the machine's
 * memory.
 */
@Singleton
public class Spec256Peripheral extends AbstractPeripheral implements FilesOfItsOwn, Painting.Line {
  private static final String COLOURS = "gfx";
  private static final String SAYS = "cfg";
  /** The colours of one bank of RAM of a 128K, numbered: {@code .gf0} to {@code .gf7}. They win over the game's file. */
  private static final String BANK = "gf%d";
  /** The 128K snapshot the colours were made with, whose paging says which bank the last third of them is. */
  private static final String SNAPSHOT = "sna";
  private static final int SNA_128K = 131103, SNA_128K_LONGER = 147487, SNA_PAGING = 27 + 0xc000 + 2;
  /**
   * Where a game keeps the colours of the letters and shapes the machine itself draws with.
   * <p>
   * Two spellings for the same thing. One game calls it after the ROM it belongs to, the way a
   * 128K names its two - {@code .gfa} the first and {@code .gfb} the second, which is the one a
   * 48K machine has and so the one to look for first. Another calls it {@code rom0.gfx} and does
   * not put the game's name on it at all.
   */
  private static final String[] ROM_COLOURS = {"gfb", "gfa"};
  private static final String ANY_ROM = "rom0.gfx";
  private static final String BACKGROUND = "b%02d";
  /** Which game the colours are, where a snapshot that carries them says so. */
  private static final String NAME = "name";
  /** What each follower had in its registers, where a snapshot taken while they ran says so. */
  private static final String REGISTERS = "regs";
  /** A background is 320 by 200 of a colour each, laid under the screen and centred on it. */
  private static final int BACKGROUND_WIDTH = 320, BACKGROUND_HEIGHT = 200;
  private static final int BACKGROUND_SIZE = BACKGROUND_WIDTH * BACKGROUND_HEIGHT;
  private static final int LEFT_OF_THE_SCREEN = Display.BORDER_WIDTH_COLS * 8;
  private static final int ABOVE_THE_SCREEN = Display.BORDER_HEIGHT - (Display.SCREEN_HEIGHT - BACKGROUND_HEIGHT) / 2;
  /** How many other copies of the game are worth reading the colours of, each a file of 384K. */
  private static final int COPIES_AT_MOST = 5;
  /**
   * How well colours of another copy have to fit the memory of this one to be taken (see {@link Planes#fitNonZero}):
   * measured over the games of Spec256, the same memory fits above 0.79 and another game or edition below 0.37.
   */
  private static final double FITS = 0.5;
  private static final String BY_NAME = "colours by the game's name", NONE = "no colours for this game";
  /** Where the window's choices are kept between sessions. */
  public static final String SETTINGS = "spec256";

  private final Planes planes;
  private final Processors processors;
  private final Spec256Core nine;
  private final Display display;
  private final SpectrumMemory banks;
  private final Alignment alignment;
  private final Rules rules;
  private final List<byte[]> backgrounds = new ArrayList<>();
  private int showing;
  private String playing;
  private String wasOn;
  private int bitmap, ink, paper;
  /** The bank whose screen is being painted. */
  private int screen;
  private boolean flashedAway;
  private boolean inItsColours = true;
  private SpectrumMachine machine;
  /** Colours the person chose from the window, which win over the file beside the snapshot; none lets the name decide. */
  private File chosen;
  /** The last snapshot that came by, so colours chosen while it plays are laid on it at once. */
  private String loaded;
  /** Where the colours of the game playing came from, said for the window, and the file they came from where one did. */
  private String cameFromSaid = NONE;
  private File cameFrom;
  /** Each game and copy whose colours did not fit, told once for as long as this lasts rather than at every load. */
  private final java.util.Set<String> toldTheyDoNotFit = new java.util.HashSet<>();
  /** Colours turned off from the window: every game plays as a plain Spectrum, on the machine's own processor. */
  private boolean colourless;
  private final Provider<Cpu> cpu;
  /** R as the nine had it when they hand the machine back, for the processor that takes it. */
  private Integer refreshAtTheChange;

  @Inject
  public Spec256Peripheral(Planes planes, Processors processors, Spec256Core nine, Display display, SpectrumMemory banks,
                           Alignment alignment, Rules rules, Provider<Cpu> cpu) {
    super(List.of());
    this.cpu = cpu;
    // TEMPORARY WORKAROUND for a bug in the oozx core: Processors.runOn -> State.takeFrom -> setRegisters sets bit 7
    // of R when the machine goes from the OOP core (the nine's) to Generated, so a game that reads R would go another
    // way than on a machine that never had colours. R is put back as the nine left it. Remove this listener, the
    // Provider<Cpu> and refreshAtTheChange once the core keeps R across a change of processor.
    // Both this and over() run on the machine's loop thread: the change is made by a loop.later of Processors.use.
    processors.onChanged(() -> {
      Integer r = refreshAtTheChange;
      refreshAtTheChange = null;
      if (r != null) cpu.get().getOoz80().getState().getRegisterR().write(r);
    });
    this.planes = planes;
    this.processors = processors;
    this.nine = nine;
    this.display = display;
    this.banks = banks;
    this.alignment = alignment;
    this.rules = rules;
  }

  /** Every machine, because what decides is the file beside the snapshot and not the hardware. */
  public boolean fitsOn(SpectrumMachine machine) {
    return true;
  }

  /**
   * Whether a game has colours of its own beside it, which is the same question this peripheral
   * asks before taking them: a file with the game's name and {@code .gfx} next to it. Anything
   * that wants to say a game is in 256 colours - a filter, a menu - asks here rather than knowing
   * what the file is called.
   */
  public static boolean hasColours(String url) {
    return withTheSameName(url, "." + COLOURS) != null || SnapshotFormat.carriedBy(new File(url)).containsKey(COLOURS);
  }

  public void beside(String url) {
    loaded = url;
    take(url, chosen == null ? null : stillTheChosenOnes(), false, false);
  }

  /**
   * The game's colours and what goes with them. Again, on a game already running, is not a load: the followers start
   * as copies of the machine as it is now and whatever the person set in the window stays, rather than what the
   * snapshot and its file said when it came.
   */
  private void take(String url, Function<String, byte[]> chosenOnes, boolean again, boolean itsOwnRules) {
    byte[] asThePersonLeftThem = again && playing != null && !itsOwnRules ? rules.said() : null;
    over();
    cameFrom(null, NONE);
    if (colourless) return;
    Map<String, byte[]> carried = SnapshotFormat.carriedBy(new File(url));
    Function<String, byte[]> own = besideOf(url, carried);
    File byName = withTheSameName(url, "." + COLOURS);
    Found found;
    if (chosenOnes != null) {
      found = new Found(over(chosenOnes, own), chosen, "colours from " + chosen.getName(), true);
    } else if (carried.containsKey(COLOURS)) {
      found = new Found(own, new File(url), "colours carried in " + new File(url).getName(), false);
    } else if (byName != null) {
      found = new Found(own, byName, BY_NAME, false);
    } else {
      found = ofAnotherCopy(url, own);
    }
    if (found == null) return;
    Function<String, byte[]> beside = found.beside();
    byte[] colours = beside.apply(COLOURS);
    if (colours == null) return;
    if (machine != null && machine.paging().special()) {
      TellsThePerson.that("%s has colours, but the machine is in the +3's all-RAM paging, which they cannot follow: it plays without them".formatted(url));
      return;
    }
    try {
      int top = theBankAtTheTopFor(beside.apply(SNAPSHOT));
      planes.take(colours, top);
      if (found.ofAnotherMoment()) planes.takeWhatTheMachineShows(bank -> banks.ram(bank).bytes, top);
    } catch (IllegalArgumentException notColoursAfterAll) {
      TellsThePerson.that("%s has something called its colours that are not a game's colours: %s".formatted(url, notColoursAfterAll.getMessage()));
      return;
    }
    cameFrom(found.from(), found.said());
    File apart = chosen != null ? chosen : cameFrom != null && cameFrom.equals(byName) ? byName : null;
    byte[] name = beside.apply(NAME);
    playing = name != null && chosen == null ? new String(name, StandardCharsets.UTF_8) : (apart != null ? apart : new File(url)).getName();
    banksBeside(beside, url);
    romBeside(beside, url, cameFrom);
    backgroundsBeside(beside);
    rules.read(asThePersonLeftThem != null ? asThePersonLeftThem : beside.apply(SAYS));
    takeWhatTheGameAsksFor();
    nine.followersStartFrom(again ? null : beside.apply(REGISTERS));
    wasOn = processors.current();
    processors.use(Spec256Core.NAME);
    paintFromThePlanes(inItsColours);
  }

  /**
   * Which bank the last third of a game's colours is: the one at the top in the 128K snapshot they were made with,
   * where there is one beside them, or else the one at the top of the machine now.
   */
  private int theBankAtTheTopFor(byte[] snapshot) {
    if (snapshot != null && (snapshot.length == SNA_128K || snapshot.length == SNA_128K_LONGER)) return snapshot[SNA_PAGING] & 0x07;
    return machine == null ? 0 : machine.paging().page(3);
  }

  /**
   * The colours of each bank that has a file of its own, over what the game's file said of it, and the machine's own
   * bytes in every bank that has none. From here on the planes page as the machine does.
   */
  private void banksBeside(Function<String, byte[]> beside, String url) {
    for (int bank = 0; bank < Planes.BANKS; bank++) {
      byte[] colours = beside.apply(BANK.formatted(bank));
      if (colours == null || colours.length == 0) continue; // an empty one is a placeholder, as for the ROM
      try {
        planes.takeTheBank(bank, colours);
      } catch (IllegalArgumentException notThatBanksColours) {
        TellsThePerson.that("%s has colours for bank %d that are not a bank's: %s".formatted(url, bank, notThatBanksColours.getMessage()));
      }
    }
    planes.theRestAsTheMachineHasIt(bank -> banks.ram(bank).bytes);
    SpectrumMachine pagingThis = machine;
    planes.pagedBy(pagingThis == null ? () -> 0 : () -> pagingThis.paging().page(3));
    planes.followThePaging();
  }

  /**
   * What this game keeps beside a snapshot as it stands now, under the endings they are looked for by: its colours as
   * the followers left them, the ROM's, what it says and the pictures under it, which game it is, and what each
   * follower has in its registers.
   */
  @Override
  public Map<String, byte[]> files() {
    if (playing == null) return Map.of();
    Map<String, byte[]> files = new LinkedHashMap<>();
    files.put(NAME, playing.getBytes(StandardCharsets.UTF_8));
    // the machine's top bank, not the planes', which only catch up at the next instruction
    files.put(COLOURS, planes.file(machine == null ? 0 : machine.paging().page(3)));
    if (machine != null && machine.pagesThrough7ffd()) {
      // the one at the top too: a bank's own file wins, so it comes back there whatever a snapshot beside says is at the top
      for (int bank = 0; bank < Planes.BANKS; bank++) {
        if (bank != 5 && bank != 2) files.put(BANK.formatted(bank), planes.bankFile(bank));
      }
    }
    if (planes.romColoured()) files.put(ROM_COLOURS[0], planes.romFile());
    files.put(SAYS, rules.said());
    for (int number = 0; number < backgrounds.size(); number++) files.put(BACKGROUND.formatted(number), backgrounds.get(number));
    byte[] registers = nine.followers();
    if (registers != null) files.put(REGISTERS, registers);
    return files;
  }

  /** The colours file chosen from the window, or nothing when the one beside the snapshot decides. */
  public File colouredBy() {
    return chosen;
  }

  /**
   * Colours for the game from a file the person picks, over whatever is beside the snapshot or carried in it, for
   * the game loaded now - laid on it at once - and every one after it, until nothing is chosen and the name decides
   * again. The file is a game's colours or a snapshot that carries them, such as an {@code .ezx}, and what goes with
   * them comes along - a bank's, the ROM's, what it says and the pictures under the screen - where it has them, the
   * game's own where it has not. Never which game it is nor its followers' registers, which belong to that snapshot.
   * A file that cannot be read or carries no game's colours is told and changes nothing.
   */
  public void colouredBy(File colours) {
    Function<String, byte[]> file = null;
    if (colours != null) {
      file = coloursIn(colours, "%s cannot be read for a game's colours: %s", "%s is not a game's colours: they are %d bytes, and it is %d");
      if (file == null) return;
    }
    // another file that says how its colours are to be painted says it over what the window had
    boolean itsOwnRules = file != null && !colours.equals(chosen) && file.apply(SAYS) != null;
    chosen = colours;
    if (loaded == null) return;
    if (aRecording(loaded)) {
      TellsThePerson.that("A recording is playing: the colours change where the recording starts, not in the middle of it");
      return;
    }
    take(loaded, file, true, itsOwnRules);
  }

  /** Whether colours are off, which a new machine reads from the settings. */
  public boolean isColourless() {
    return colourless;
  }

  /**
   * Colours off or on. Off, the game playing goes back to the machine's own processor at once - the eight followers
   * stop, the machine stays where it is, a recording goes on in step - and none loaded after it takes any. On again,
   * the game playing takes its colours as a chosen file is laid on it, from where the machine is; a recording takes
   * them where it starts. What the settings put in when a machine is made too, with nothing loaded yet.
   */
  public void setColourless(boolean off) {
    boolean was = colourless;
    colourless = off;
    if (was == off || loaded == null) return;
    if (off) {
      over();
      cameFrom(null, NONE);
    } else if (aRecording(loaded)) {
      TellsThePerson.that("A recording is playing: the colours come back where the recording starts, not in the middle of it");
    } else {
      take(loaded, chosen == null ? null : stillTheChosenOnes(), true, false);
    }
  }

  /** Keeps colours off or on for the machines made after this, in the settings file, as their settings read it. */
  public void remember(boolean off) {
    Configuration settings = Configuration.shared();
    settings.setValue(SETTINGS, "colourless", off);
    settings.save();
  }

  /** The chosen file as it is now; gone or changed, the person is told and the game's name decides again. */
  private Function<String, byte[]> stillTheChosenOnes() {
    Function<String, byte[]> file = coloursIn(chosen, "%s, the colours chosen, cannot be read any more (%s): the ones by the game's name instead",
        "%s, the colours chosen, is not a game's colours any more: they are %d bytes, and it is %d. The ones by the game's name instead");
    if (file == null) chosen = null;
    return file;
  }

  /**
   * What a chosen file brings, by the same endings as what is beside a game: a snapshot that carries colours brings
   * what it carries, and a file of colours itself brings the files of its own name. Only the colours are checked
   * here, the part that makes it a game's colours at all.
   */
  private static Function<String, byte[]> coloursIn(File colours, String unreadable, String wrongSize) {
    Map<String, byte[]> carried = SnapshotFormat.carriedBy(colours);
    byte[] file = carried.get(COLOURS);
    if (file == null && aSnapshot(colours)) {
      TellsThePerson.that("%s is a snapshot that carries no colours".formatted(colours));
      return null;
    }
    if (file == null) {
      try {
        file = Files.readAllBytes(colours.toPath());
      } catch (IOException notThere) {
        TellsThePerson.that(unreadable.formatted(colours, notThere.getMessage()));
        return null;
      }
    }
    if (file.length != Planes.LENGTH) {
      TellsThePerson.that(wrongSize.formatted(colours, Planes.LENGTH, file.length));
      return null;
    }
    byte[] theColours = file;
    Function<String, byte[]> beside = besideOf(colours.getPath(), carried);
    return ending -> switch (ending) {
      case COLOURS -> theColours;
      case NAME, REGISTERS -> null; // which game and where its followers were belong to that snapshot, not the one loaded
      default -> beside.apply(ending);
    };
  }

  private static boolean aSnapshot(File file) {
    for (SnapshotFormat format : Plugins.found(SnapshotFormat.class)) {
      if (format.reads(file)) return true;
    }
    return false;
  }

  private void cameFrom(File file, String said) {
    cameFrom = file;
    cameFromSaid = said;
  }

  /**
   * The colours of another copy of the same game on this machine, for a game that has none chosen, carried or of its
   * own name, and what that copy has with them - never which game it says it is nor its followers' registers. Whoever
   * knows which files are the same game says which; of those, the colours that best fit the memory of the game loaded,
   * and none if even the best fit too little - another edition under the same name, or a mistake of whoever said so,
   * which is told once.
   */
  /** Colours found for a game, with what comes with them, the file they came from and how the window says so. */
  /** Where a game's colours were found; of another moment when they were not made with the snapshot loaded. */
  private record Found(Function<String, byte[]> beside, File from, String said, boolean ofAnotherMoment) {
  }

  private Found ofAnotherCopy(String url, Function<String, byte[]> own) {
    List<String> copies = new ArrayList<>();
    for (TheSameGameElsewhere who : Plugins.found(TheSameGameElsewhere.class)) {
      try {
        for (String copy : who.with(url, COLOURS)) {
          if (copy != null && !copies.contains(copy)) copies.add(copy);
        }
      } catch (RuntimeException notAnswered) {
        System.err.println("Spec256: no other copies of " + url + ": " + notAnswered);
      }
    }
    if (copies.isEmpty()) return null;
    String best = null;
    Function<String, byte[]> theirs = null;
    byte[] theirColours = null;
    double fit = -1;
    for (String copy : copies.subList(0, Math.min(COPIES_AT_MOST, copies.size()))) {
      Function<String, byte[]> beside = besideOf(copy, SnapshotFormat.carriedBy(new File(copy)));
      byte[] colours = beside.apply(COLOURS);
      if (colours == null || colours.length != Planes.LENGTH) continue;
      double fits = Planes.fitNonZero(colours, theMemoryOfTheGame(theBankAtTheTopFor(beside.apply(SNAPSHOT))));
      if (fits > fit) {
        fit = fits;
        best = copy;
        theirs = beside;
        theirColours = colours;
      }
    }
    if (best == null) return null;
    if (fit < FITS) {
      if (toldTheyDoNotFit.add(url + "\n" + best)) TellsThePerson.that("%s is the same game, but its colours fit only %d%% of this one's memory - another edition, perhaps: it plays without them"
          .formatted(best, Math.round(fit * 100)));
      return null;
    }
    File from = new File(best);
    File folder = from.getAbsoluteFile().getParentFile();
    Function<String, byte[]> those = theirs;
    byte[] coloursOfThose = theirColours;
    return new Found(over(ending -> switch (ending) {
      case COLOURS -> coloursOfThose;
      case NAME, REGISTERS -> null; // which game and where its followers were belong to that copy, not the one loaded
      default -> those.apply(ending);
    }, own), from, "colours of the same game, from " + (folder == null ? "" : folder.getName() + File.separator) + from.getName(), true);
  }

  /**
   * What the machine has in banks 5, 2 and the one the colours lay their last third on - the one at the top in the
   * snapshot they were made with, as {@link Planes#take} is told - the order a game's colours have them in.
   */
  private byte[] theMemoryOfTheGame(int top) {
    byte[] memory = new byte[3 * 0x4000];
    int[] order = {5, 2, top};
    for (int third = 0; third < order.length; third++) System.arraycopy(banks.ram(order[third]).bytes, 0, memory, third * 0x4000, 0x4000);
    return memory;
  }

  /**
   * Where this game's colours came from, as the window says it: chosen, carried in the snapshot, by its name, another
   * copy of the same game, or none at all.
   */
  public String coloursSaid() {
    if (colourless) return "colours off";
    if (chosen != null) return "colours from " + chosen.getName();
    return loaded == null ? BY_NAME : cameFromSaid;
  }

  /** The file this game's colours came from - the chosen one, the snapshot, the one by its name or another copy - or nothing. */
  public File coloursCameFrom() {
    if (chosen != null) return chosen;
    return loaded == null ? null : cameFrom;
  }

  /** What the first has, and what it has not from the second. */
  private static Function<String, byte[]> over(Function<String, byte[]> first, Function<String, byte[]> second) {
    return ending -> {
      byte[] there = first.apply(ending);
      return there != null ? there : second.apply(ending);
    };
  }

  /** A recording is opened by its own name, and puts its colours on from where it starts every time it does. */
  private static boolean aRecording(String url) {
    return url.toLowerCase(java.util.Locale.ROOT).endsWith(".rzx");
  }

  /** The folder of the snapshot being played, where a file chooser starts out; nothing without one. */
  public File loadedFrom() {
    return loaded == null ? null : new File(loaded).getAbsoluteFile().getParentFile();
  }

  /** Whether the screen is the game's colours or the ones the machine itself would show. */
  public boolean inItsColours() {
    return inItsColours;
  }

  /**
   * The switch every Spec256 emulator has: the same game either way and the followers keep
   * running, so it is only a question of who paints and out of which palette.
   */
  public void inItsColours(boolean colourful) {
    inItsColours = colourful;
    if (playing != null) paintFromThePlanes(colourful);
  }

  private void paintFromThePlanes(boolean colourful) {
    display.painting.line(colourful ? this : null);
    if (colourful) theTwoHundredAndFiftySixColours();
    else display.picture().sinclairColours();
    display.refreshAll();
  }

  /**
   * The eight pixels of each dirty column, a colour each, taken one bit out of each of the eight
   * planes, and then whatever the game's own rules have to say about how they meet the attribute.
   */
  public void paint(int y, int bits) {
    byte[] shown = banks.shown().bytes;
    screen = banks.shown().pageNum;
    boolean reversed = display.colouring.reversed();
    Picture canvas = display.picture();
    int row = (y + Display.BORDER_HEIGHT) * Picture.STRIDE;
    for (; bits != 0; bits &= bits - 1) {
      int x = Integer.numberOfTrailingZeros(bits);
      int at = display.layout.pixelsAt(y, x);
      byte attribute = shown[display.layout.colourAt(y, x)];
      bitmap = shown[at] & 0xff;
      ink = attributeColour(attribute, attribute & 0x07);
      paper = attributeColour(attribute, (attribute >> 3) & 0x07);
      flashedAway = rules.pictureThroughTheFlash && Colouring.flashes(attribute) && reversed;
      int pixel = row + (x + Display.BORDER_WIDTH_COLS) * 8;
      for (int i = 0; i < 8; i++) {
        canvas.pixels[pixel + i] = rgbOf(at, x, y, i);
      }
    }
  }

  /** The planes move where the machine's memory does not, so no write says which pixel changed. */
  @Override
  public boolean allOfItEveryFrame() {
    return true;
  }

  /** One of the machine's own sixteen, which is what the game's colours are mixed with. */
  private int attributeColour(byte attribute, int which) {
    return Picture.SINCLAIR[rules.brightInTheMix && (attribute & 0x40) != 0 ? which + 8 : which];
  }

  /**
   * What one pixel comes out as. The colour on the planes to begin with, then the game's rules:
   * which colours the cell's own ink and paper stand in for, which ones let the picture under the
   * screen through, and which ones are mixed half and half with what the machine would have
   * painted there.
   */
  private int rgbOf(int at, int x, int y, int pixel) {
    int colour = planes.colourIn(screen, at, pixel);
    int rgb = display.picture().palette[colour];
    boolean underneath = !backgrounds.isEmpty();
    boolean covered = rules.hiddenWhereInkIsPaper && ink == paper && planes.noColoursOfItsOwnIn(screen, at);
    boolean draw = true;
    if (!underneath) {
      if (covered) {
        rgb = ink;
      } else if (rules.paperForNoneInkForAll) {
        if (colour == 0) rgb = paper;
        else if (colour == 255) rgb = ink;
      }
    } else if (rules.paperForNoneInkForAll) {
      if (colour == 0) rgb = paper;
      else if (colour == 255) rgb = ink;
      else draw = !(flashedAway || covered);
    } else {
      draw = !(flashedAway || covered || colour == 0 || (rules.backgroundOverTheLast && colour == 255));
    }
    if (draw && rules.mixed(colour)) {
      rgb = halfway((bitmap & (0x80 >> pixel)) != 0 ? ink : paper, rgb);
    }
    return draw ? rgb : under(x, y, pixel);
  }

  /** The picture that lies under the screen, at the pixel the screen has there, or nothing. */
  private int under(int x, int y, int pixel) {
    int row = y + ABOVE_THE_SCREEN, column = x * 8 + pixel + LEFT_OF_THE_SCREEN;
    if (row < 0 || row >= BACKGROUND_HEIGHT || column < 0 || column >= BACKGROUND_WIDTH) return 0;
    return display.picture().palette[backgrounds.get(showing)[row * BACKGROUND_WIDTH + column] & 0xff];
  }

  private static int halfway(int one, int other) {
    return ((one >> 16 & 0xff) + (other >> 16 & 0xff)) / 2 << 16
        | ((one >> 8 & 0xff) + (other >> 8 & 0xff)) / 2 << 8
        | ((one & 0xff) + (other & 0xff)) / 2;
  }

  /**
   * How many cells of the screen have no colours of their own, out of the 768 there are. A shape
   * that looks white and black is either a white shape the game drew that way or a shape whose
   * colours never arrived, and this is the difference.
   */
  /** The colour one pixel of a bank has on the planes, the leftmost of a byte being the first: for whoever measures. */
  public int colourIn(int bank, int offset, int pixel) {
    return planes.colourIn(bank, offset, pixel);
  }

  public int cellsWithNoColours() {
    int without = 0;
    for (int line = 0; line < Display.HEIGHT; line += 8) {
      for (int column = 0; column < Display.SCREEN_WIDTH_COLS - 2 * Display.BORDER_WIDTH_COLS; column++) {
        if (noColoursAnywhereIn(line, column)) without++;
      }
    }
    return without;
  }

  private boolean noColoursAnywhereIn(int line, int column) {
    boolean anything = false;
    int screen = banks.shown().pageNum;
    for (int within = 0; within < 8; within++) {
      int at = display.layout.pixelsAt(line + within, column);
      if (!planes.noColoursOfItsOwnIn(screen, at)) {
        if (planes.colourIn(screen, at, 0) != 0 || banks.shown().bytes[at] != 0) return false;
      } else {
        anything = true;
      }
    }
    return anything;
  }

  /** How many pictures lie under this game's screen, and which of them is showing. */
  public int backgrounds() {
    return backgrounds.size();
  }

  public int showing() {
    return showing;
  }

  public void show(int background) {
    if (background < 0 || background >= backgrounds.size()) return;
    showing = background;
    display.refreshAll();
  }

  /**
   * The colours of the ROM, which are not named after the game: every one of them that has any
   * calls the file the same thing, because the ROM is the machine's and not the game's.
   */
  private void romBeside(Function<String, byte[]> beside, String url, File coloursFrom) {
    for (String ending : ROM_COLOURS) {
      if (takeTheRomFrom(beside.apply(ending), url)) return;
    }
    // beside the file the colours came from first, which may be in another folder than the game
    if (coloursFrom != null && anyRomIn(coloursFrom.getAbsoluteFile().getParentFile(), url)) return;
    anyRomIn(new File(url).getAbsoluteFile().getParentFile(), url);
  }

  private boolean anyRomIn(File folder, String url) {
    File[] there = folder == null ? null : folder.listFiles();
    if (there == null) return false;
    for (File file : there) {
      if (file.getName().equalsIgnoreCase(ANY_ROM) && takeTheRomFrom(read(file), url)) return true;
    }
    return false;
  }

  private boolean takeTheRomFrom(byte[] colours, String url) {
    if (colours == null || colours.length == 0) return false; // an empty one is a placeholder, not wrong colours
    try {
      planes.takeTheRom(colours);
      return true;
    } catch (IllegalArgumentException notTheRomsColours) {
      TellsThePerson.that("%s has ROM colours that are not this ROM's: %s".formatted(url, notTheRomsColours.getMessage()));
      return false;
    }
  }

  /**
   * The pictures that lie under the screen, in files named after the game and numbered. Whatever
   * is not the right size is somebody else's file with an unlucky name.
   */
  private void backgroundsBeside(Function<String, byte[]> beside) {
    backgrounds.clear();
    showing = 0;
    for (int number = 0; number < 100; number++) {
      byte[] picture = beside.apply(BACKGROUND.formatted(number));
      if (picture != null && picture.length == BACKGROUND_SIZE) backgrounds.add(picture);
    }
  }

  /**
   * The colours a Spec256 game is painted in. They belong to the format rather than to the game,
   * so they are the emulator's and are the same for every one of them.
   */
  private void theTwoHundredAndFiftySixColours() {
    try (InputStream from = Spec256Peripheral.class.getResourceAsStream("/spec256/spec256.pal")) {
      byte[] palette = from.readAllBytes();
      for (int colour = 0; colour < palette.length / 3; colour++) {
        display.picture().colour(colour, (palette[colour * 3] & 0xff) << 16
            | (palette[colour * 3 + 1] & 0xff) << 8 | (palette[colour * 3 + 2] & 0xff));
      }
    } catch (IOException | NullPointerException itIsNotThere) {
      TellsThePerson.thisBuildCannot("the 256 colours of a Spec256 game are not in this build: %s".formatted(itIsNotThere));
    }
  }

  private static String withoutItsEnding(String name) {
    int dot = name.lastIndexOf('.');
    return dot < 0 ? name : name.substring(0, dot);
  }

  /** Which game's colours are loaded, or nothing, for whoever is showing what is going on. */
  public String playing() {
    return playing;
  }

  /** What this game said about its colours, and what its followers take, for whoever shows them. */
  public Rules rules() {
    return rules;
  }

  public Alignment alignment() {
    return alignment;
  }

  /**
   * The letters a game's file gives for what its followers take, as they stand - a game that
   * brought no file says the default. Said again from a window they replace what the file said,
   * because most games need a line of their own and few bring one.
   */
  public String registersTaken() {
    return rules.registersTaken;
  }

  public void registersTaken(String letters) {
    alignment.says(letters);
    rules.registersTaken = letters;
    takeWhatTheGameAsksFor();
  }

  /** Whether a follower reads where the machine reads, except from a table every plane shares. */
  public boolean readsWhereTheMachineReads() {
    return rules.readingWhereTheMachineReads;
  }

  public void readsWhereTheMachineReads(boolean whereTheMachineReads) {
    rules.readingWhereTheMachineReads = whereTheMachineReads;
    display.refreshAll();
  }

  private void takeWhatTheGameAsksFor() {
    alignment.says(rules.registersTaken);
  }

  @Override
  public void machineWasReset(boolean hard) {
    loaded = null;
    over();
  }

  @Override
  public void activate(SpectrumMachine machine) {
    this.machine = machine;
    loaded = null;
    over();
  }

  @Override
  public void deactivate() {
    over();
  }

  /** Back to the processor the machine was on, and the room the colours took given back. */
  private void over() {
    if (wasOn == null) return;
    // only where the change will really happen, or it would be left for another change later (see the workaround above)
    boolean aChange = Spec256Core.NAME.equals(processors.current()) && !Spec256Core.NAME.equals(wasOn) && cpu.get().getOoz80() != null;
    refreshAtTheChange = aChange ? cpu.get().getOoz80().getState().getRegisterR().read() : null;
    processors.use(wasOn);
    wasOn = null;
    playing = null;
    backgrounds.clear();
    planes.blank();
    rules.asTheyComeByDefault();
    takeWhatTheGameAsksFor();
    display.painting.line(null);
    display.picture().sinclairColours();
    display.refreshAll();
  }

  /**
   * What a game keeps beside it, asked for by the ending such a file has: what the snapshot itself
   * carries, or else a file of the same name next to it.
   */
  private static Function<String, byte[]> besideOf(String url, Map<String, byte[]> carried) {
    return ending -> carried.containsKey(ending) ? carried.get(ending) : read(withTheSameName(url, "." + ending));
  }

  private static byte[] read(File file) {
    if (file == null) return null;
    try {
      return Files.readAllBytes(file.toPath());
    } catch (IOException unreadable) {
      TellsThePerson.that("%s is beside the game but cannot be read: %s".formatted(file, unreadable.getMessage()));
      return null;
    }
  }

  /**
   * The colours of this game: the same name as the snapshot with another ending. Which letters
   * they are written in is the operating system's business and not the game's.
   */
  private static File withTheSameName(String url, String ending) {
    File snapshot = new File(url);
    File where = snapshot.getParentFile();
    if (where == null) return null;
    String wanted = withoutItsEnding(snapshot.getName()) + ending;
    File[] beside = where.listFiles();
    if (beside == null) return null;
    for (File file : beside) {
      if (file.getName().equalsIgnoreCase(wanted)) return file;
    }
    return null;
  }
}
