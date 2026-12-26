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

import com.fpetrola.oozx.games.TheGame;
import com.fpetrola.oozx.plugins.BesideTheGame;
import com.fpetrola.oozx.speccy.devices.spec256.ColoursOfAGame.ColoursSet;
import com.fpetrola.oozx.speccy.machine.SpectrumMachine;
import com.fpetrola.oozx.speccy.modules.display.Colouring;
import com.fpetrola.oozx.speccy.modules.display.Display;
import com.fpetrola.oozx.speccy.modules.display.Painting;
import com.fpetrola.oozx.speccy.modules.display.Picture;
import com.fpetrola.oozx.speccy.modules.memory.SpectrumMemory;
import com.fpetrola.oozx.speccy.modules.z80.Processors;
import com.fpetrola.oozx.speccy.peripherals.AbstractPeripheral;
import com.fpetrola.oozx.speccy.peripherals.FilesOfItsOwn;
import com.google.inject.Inject;
import dev.plugdesk.app.Configuration;
import com.google.inject.Singleton;

import com.fpetrola.oozx.speccy.modules.snapshot.SnapshotFormat;
import java.io.File;
import java.util.stream.Stream;
import java.util.Objects;
import java.util.Optional;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Consumer;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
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
  private static final String ROM = "gfb";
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
  private static final String NONE = "no colours for this game";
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
  /** What was read of the colours of the game loaded, to be laid from memory; nothing while they are off. */
  private volatile Look read;
  /** The set of colours the game playing is painted in. */
  private volatile ColoursSet inUse;
  /** The game of the last snapshot that came by, so colours chosen while it plays are laid on it at once. */
  private volatile TheGame loaded;
  /** Where the colours of the game playing came from, said for the window. */
  private volatile String cameFromSaid = NONE;
  /** Who knows which sets of colours there are for a game. */
  private final ColoursOfAGame coloursOfAGame = new ColoursOfAGame();
  /**
   * The sets there are for the game loaded, looked for the first time they are asked for after it or the chosen one
   * changed, and not again until either does; nothing while they have not been looked for.
   */
  private volatile Sets available;
  private volatile int changes;
  /** The colours picked that are still on their way; anything picked after makes them too late to be put on. */
  private volatile ColoursOfAGame.Elsewhere bringing;
  /** Colours turned off from the window: every game plays as a plain Spectrum, on the machine's own processor. */
  private boolean colourless;

  @Inject
  public Spec256Peripheral(Planes planes, Processors processors, Spec256Core nine, Display display, SpectrumMemory banks,
                           Alignment alignment, Rules rules) {
    super(List.of());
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
   * Whether a game has colours of its own beside it or carried in it. Anything that wants to say a game is in 256
   * colours - a filter, a menu - asks here rather than knowing what the file is called.
   */
  public static boolean hasColours(String url) {
    File file = new File(url);
    return BesideTheGame.kindsBeside(file).contains(COLOURS) || dev.plugdesk.app.Plugins.found(SnapshotFormat.class).stream()
        .anyMatch(format -> format.carriedIn(file).containsKey(COLOURS));
  }

  @Override
  public void beside(TheGame game) {
    loaded = game;
    read = colourless ? null : lookAt(game);
    take(false, false, false);
    lookForTheSets();
  }

  /** Everything there is to read for a game's colours, read once per load or choice. */
  private Look lookAt(TheGame game) {
    List<ColoursSet> own = coloursOfAGame.own(game);
    ColoursSet chosen = coloursOfAGame.chosenBefore(game)
        .map(before -> own.contains(before) ? own.get(own.indexOf(before)) : before).orElse(null);
    if (chosen != null && own.contains(chosen)) {
      return new Look(chosen, new Found(chosen.files(), chosen, "colours from " + chosen.name(), chosen.name(), true));
    }
    File file = new File(ColoursOfAGame.path(game));
    Map<String, byte[]> theGames = coloursOfAGame.byItsName(game);
    if (!own.isEmpty()) theGames = ColoursOfAGame.merged(own.get(0).files(), theGames);
    Found found;
    if (chosen != null) {
      found = new Found(ColoursOfAGame.merged(withoutItsMoment(chosen.files()), theGames), chosen, "colours from " + chosen.name(), chosen.name(), true);
    } else if (!own.isEmpty()) {
      ColoursSet its = own.get(0);
      found = new Found(theGames, its, "colours " + its,
          namedBy(theGames, its.said().equals("beside") || ColoursOfAGame.isNextTo(file, its) ? its.name() : file.getName()), false);
    } else {
      found = ofAnotherCopy(game, theGames, file);
    }
    if (found == null) coloursOfAGame.tellWhatIsNoGamesColours(game);
    return new Look(chosen, found);
  }

  private static String namedBy(Map<String, byte[]> files, String otherwise) {
    byte[] name = files.get(NAME);
    return name == null ? otherwise : new String(name, StandardCharsets.UTF_8);
  }

  /**
   * The game's colours and what goes with them, as they were read. Again, on a game already running, is not a load: the
   * followers start as copies of the machine as it is now and whatever the person set in the window stays, rather than
   * what the snapshot and its file said when it came.
   */
  private void take(boolean again, boolean itsOwnRules, boolean picked) {
    byte[] asThePersonLeftThem = again && playing != null && !itsOwnRules ? rules.said() : null;
    over();
    cameFrom(null, NONE);
    Look look = read;
    if (colourless || look == null || look.found() == null) return;
    Found found = look.found();
    String url = ColoursOfAGame.path(loaded);
    // picked while it plays, or a recording taken again, it has gone on from where its colours were made: the planes catch up
    boolean ofAnotherMoment = found.ofAnotherMoment() || again && (picked || ColoursOfAGame.aRecording(url));
    Function<String, byte[]> beside = found.files()::get;
    byte[] colours = beside.apply(COLOURS);
    if (machine != null && machine.paging().special()) {
      TellsThePerson.that("%s has colours, but the machine is in the +3's all-RAM paging, which they cannot follow: it plays without them".formatted(url));
      return;
    }
    try {
      int top = theBankAtTheTopFor(beside.apply(SNAPSHOT));
      planes.take(colours, top);
      if (ofAnotherMoment) planes.takeWhatTheMachineShows(bank -> banks.ram(bank).bytes, top);
    } catch (IllegalArgumentException notColoursAfterAll) {
      TellsThePerson.that("%s has something called its colours that are not a game's colours: %s".formatted(url, notColoursAfterAll.getMessage()));
      return;
    }
    cameFrom(found.set(), found.said());
    playing = found.playing();
    banksBeside(beside, url);
    takeTheRomFrom(Stream.of(ROM, "gfa", ColoursOfAGame.ANY_ROM).map(beside).filter(Objects::nonNull).findFirst().orElse(null), url);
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
    if (snapshot != null && saysTheBankAtTheTop(snapshot)) return snapshot[SNA_PAGING] & 0x07;
    return machine == null ? 0 : machine.paging().page(3);
  }

  /** Only a 128K snapshot does, and it is all a snapshot beside some colours is read for. */
  static boolean saysTheBankAtTheTop(byte[] snapshot) {
    return snapshot.length == SNA_128K || snapshot.length == SNA_128K_LONGER;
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
    if (planes.romColoured()) files.put(ROM, planes.romFile());
    files.put(SAYS, rules.said());
    for (int number = 0; number < backgrounds.size(); number++) files.put(BACKGROUND.formatted(number), backgrounds.get(number));
    byte[] registers = nine.followers();
    if (registers != null) files.put(REGISTERS, registers);
    return files;
  }

  /** The set chosen for the game loaded, or nothing when the game's own decide. */
  public ColoursSet colouredBy() {
    Look look = read;
    return look == null ? null : look.chosen();
  }

  /**
   * Colours for the game loaded from a file the person picks - a game's colours or a snapshot that carries them, such
   * as an {@code .ezx} - taken as a set picked from the list is, and null to forget the choice. A file that cannot be
   * read or carries no game's colours is told and changes nothing.
   */
  public void colouredBy(File colours) {
    bringing = null;
    if (colours == null) colouredWith(null);
    else coloursOfAGame.in(colours).ifPresent(this::colouredWith);
  }

  /**
   * Colours the game loaded in a set, laid on it at once and kept for that game, with what goes with them - never
   * which game it is nor its followers' registers, which belong to where it came from. Its first own set, or none,
   * lets the game decide again.
   */
  public void colouredWith(ColoursSet set) {
    bringing = null;
    // another set that says how its colours are to be painted says it over what the window had
    boolean itsOwnRules = set != null && !set.equals(inUse) && set.files().containsKey(SAYS);
    // choosing colours is asking for them: off, they come back on
    colourless = false;
    if (loaded == null) {
      if (set != null) TellsThePerson.that("Load the game first: its colours are chosen for it");
      return;
    }
    if (set == null || coloursOfAGame.own(loaded).indexOf(set) == 0) coloursOfAGame.forget(loaded);
    else coloursOfAGame.choose(loaded, set);
    read = lookAt(loaded);
    lookForTheSets();
    // halfway through a recording too: the nine only follow the machine, which goes on as it would (see ARecordingGoesOnWithoutItsColoursTest)
    take(true, itsOwnRules, set != null);
  }

  public TheGame loadedGame() {
    return loaded;
  }

  /** A choice may arrive late: it is for the game it was made on, loaded again or not, and for no other. */
  public Runnable onlyFor(TheGame asked, Runnable choice) {
    return () -> {
      if (loaded == asked || loaded != null && asked != null && loaded.isTheSameAs(asked)) choice.run();
      else {
        setColourless(false);
        TellsThePerson.that("Another game was loaded: the colours picked were for the one before");
      }
    };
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
    bringing = null;
    boolean was = colourless;
    colourless = off;
    if (was == off || loaded == null) return;
    if (off) {
      over();
      cameFrom(null, NONE);
    } else {
      read = lookAt(loaded);
      take(true, false, false);
    }
  }

  /** Every set of colours there is to be read for the game loaded, as {@link ColoursOfAGame} finds them. */
  public List<ColoursSet> coloursAvailable() {
    return sets().here();
  }

  /** Those that have to be brought first. */
  public List<ColoursOfAGame.Elsewhere> coloursElsewhere() {
    return sets().elsewhere();
  }

  /** The sets as last looked for, or nothing where they have to be looked for again: for a window that must not wait. */
  public List<Object> coloursAvailableIfKnown() {
    Sets known = available;
    return known == null ? null : Stream.<Object>concat(known.here().stream(), known.elsewhere().stream()).toList();
  }

  private Sets sets() {
    Sets sets = available;
    if (sets == null) {
      synchronized (this) {
        int asked = changes;
        TheGame game = loaded;
        sets = game == null ? new Sets(List.of(), List.of())
            : new Sets(coloursOfAGame.of(game, this::fitsTheGame), coloursOfAGame.elsewhere(game));
        // a change while they were being looked for makes these old: they are given, not kept
        if (asked == changes) available = sets;
      }
    }
    return sets;
  }

  /**
   * The person picked colours that are somewhere else. The wait starts on the machine's queue, behind whatever was
   * picked before, and only then are they brought, off it, by who can wait for the network.
   */
  public void bring(ColoursOfAGame.Elsewhere far, TheGame game, Consumer<Runnable> onTheMachine, Consumer<Runnable> offIt) {
    onTheMachine.accept(() -> {
      if (bringing != null && bringing.data().name().equals(far.data().name())) return;
      // one of its own for each wait: an earlier one for the same colours is not this one
      ColoursOfAGame.Elsewhere waited = new ColoursOfAGame.Elsewhere(far.data());
      bringing = waited;
      offIt.accept(() -> {
        Optional<ColoursSet> brought = coloursOfAGame.bring(game, waited);
        lookForTheSets();
        onTheMachine.accept(() -> {
          if (bringing != waited) return;
          bringing = null;
          brought.ifPresent(set -> onlyFor(game, () -> colouredWithBrought(set)).run());
        });
      });
    });
  }

  /** Put on without having been seen to fit: all the same, saying so when they do not. */
  private void colouredWithBrought(ColoursSet set) {
    double fits = fitsTheGame(set);
    if (fits < ColoursOfAGame.FITS) TellsThePerson.that("The colours of %s fit only %d%% of this game's memory - another edition, perhaps"
        .formatted(set.name(), Math.round(fits * 100)));
    colouredWith(set);
  }

  private void lookForTheSets() {
    changes++;
    available = null;
  }

  /** Keeps colours off or on for the machines made after this, in the settings file, as their settings read it. */
  public void remember(boolean off) {
    Configuration settings = Configuration.shared();
    settings.setValue(SETTINGS, "colourless", off);
    settings.save();
  }

  private void cameFrom(ColoursSet set, String said) {
    inUse = set;
    cameFromSaid = said;
  }

  private static Map<String, byte[]> withoutItsMoment(Map<String, byte[]> files) {
    Map<String, byte[]> itsOwn = new LinkedHashMap<>(files);
    itsOwn.keySet().removeAll(ColoursOfAGame.OF_ITS_MOMENT);
    return itsOwn;
  }

  private record Sets(List<ColoursSet> here, List<ColoursOfAGame.Elsewhere> elsewhere) {
  }

  private record Look(ColoursSet chosen, Found found) {
  }

  /** Where a game's colours were found; of another moment when they were not made with the snapshot loaded. */
  private record Found(Map<String, byte[]> files, ColoursSet set, String said, String playing, boolean ofAnotherMoment) {
  }

  /** How well colours of another copy fit the memory of the game loaded (see {@link Planes#fitNonZero}). */
  private double fitsTheGame(ColoursSet set) {
    return Planes.fitNonZero(set.colours(), theMemoryOfTheGame(theBankAtTheTopFor(set.files().get(SNAPSHOT))));
  }

  private Found ofAnotherCopy(TheGame game, Map<String, byte[]> own, File file) {
    ColoursSet copy = coloursOfAGame.bestCopyOf(game, this::fitsTheGame);
    if (copy == null) return null;
    Map<String, byte[]> files = ColoursOfAGame.merged(withoutItsMoment(copy.files()), own);
    return new Found(files, copy, "colours of the same game, from " + copy.name(), namedBy(files, file.getName()), true);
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
   * Where this game's colours came from, as the window says it: chosen, beside or inside the game, another copy of
   * the same game, or none at all.
   */
  public String coloursSaid() {
    ColoursOfAGame.Elsewhere waited = bringing;
    if (waited != null) return "bringing " + waited.data().name() + "...";
    if (colourless) return "colours off";
    ColoursSet chosen = colouredBy();
    return chosen != null ? "colours from " + chosen.name() : cameFromSaid;
  }

  /** The set the game is painted in, or nothing. */
  public ColoursSet coloursInUse() {
    return inUse;
  }

  /** The file whose colours they are - the game, a file chosen or another copy - or nothing. */
  public File coloursCameFrom() {
    return inUse == null ? null : inUse.from();
  }

  /** The folder of the snapshot being played, where a file chooser starts out; nothing without one. */
  public File loadedFrom() {
    return loaded == null ? null : new File(ColoursOfAGame.path(loaded)).getAbsoluteFile().getParentFile();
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
    noGame();
    over();
  }

  private void noGame() {
    loaded = null;
    read = null;
    cameFrom(null, NONE);
    lookForTheSets();
  }

  @Override
  public void activate(SpectrumMachine machine) {
    this.machine = machine;
    noGame();
    over();
  }

  @Override
  public void deactivate() {
    over();
  }

  /** Back to the processor the machine was on, and the room the colours took given back. */
  private void over() {
    if (wasOn == null) return;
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

}
