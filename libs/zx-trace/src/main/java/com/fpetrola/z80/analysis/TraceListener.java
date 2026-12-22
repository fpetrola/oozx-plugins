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

package com.fpetrola.z80.analysis;

import com.fpetrola.z80.cpu.State;
import com.fpetrola.z80.instructions.impl.*;
import com.fpetrola.z80.instructions.types.BlockInstruction;
import com.fpetrola.z80.instructions.types.TargetInstruction;
import com.fpetrola.z80.instructions.types.Instruction;
import com.fpetrola.z80.instructions.types.RepeatingInstruction;
import com.fpetrola.z80.memory.Memory;
import com.fpetrola.z80.minizx.RZXPlayerIO;
import com.fpetrola.z80.opcodeinfo.Z80OpcodeInfo;
import com.fpetrola.z80.opcodes.references.Memory8BitReference;
import com.fpetrola.z80.registers.Register;
import com.fpetrola.z80.registers.RegisterName;
import com.fpetrola.z80.spy.ExecutionListener;

import java.util.*;
import java.util.function.IntSupplier;

/**
 * The per-instruction bridge into the {@link Tracer}, and the per-pc static site catalog: what the
 * replay hears of each instruction (its roles, its equation, the routine it belongs to) and hands on.
 */
public final class TraceListener implements ExecutionListener {
  final Map<Integer, Z80OpcodeInfo> catalog = new HashMap<>();
  final Map<Integer, String> equations = new HashMap<>();
  final Map<Integer, String> methodOf = new HashMap<>();
  /** the calls of this frame, followed by the SP: the routine each pc is in and the caller C1 keys on. */
  private final CallTree calls = new CallTree();
  private int treeFrame = Integer.MIN_VALUE;
  /** the reads and screen writes of this frame, each with the invocation that did it. */
  final FrameAccesses accesses = new FrameAccesses();
  private final IntSupplier frameIndex;
  private FrameEnd frameEnd = (frame, calls, accesses) -> {
  };

  /** told as a frame ends, before its tree and its accesses are forgotten. */
  public interface FrameEnd {
    void ended(int frame, CallTree calls, FrameAccesses accesses);
  }
  final State state;
  private final RZXPlayerIO io;
  private final boolean track;
  final int[] shadowMem = new int[0x10000]; // game memory mirror for TrackLog cell snapshots
  volatile boolean inExecution;
  volatile boolean suppress;
  /** a block copy or compare: kept out of the Tracer (it hears it whole), but each byte is an access of the frame. */
  volatile boolean block;
  /** whether the immediate operands of the instruction running count as reads of the frame (a sprite compiled into code). */
  volatile boolean operandsRead;
  /** whether what a PUSH writes and a POP reads count as accesses of the frame (a sprite moved through a re-pointed stack). */
  volatile boolean stackData;
  volatile int curPc = -1;
  volatile int curLen;
  private int prevPc = -1;
  private int lastFrame = -1;

  TraceListener(State state, RZXPlayerIO io, boolean track) {
    this(state, io, track, io == null ? () -> 0 : io::getCurrentFrameIndex);
  }

  TraceListener(State state, RZXPlayerIO io, boolean track, IntSupplier frameIndex) {
    this.frameIndex = frameIndex;
    this.state = state;
    this.io = io;
    this.track = track;
  }

  void initShadow(Memory memory) {
    int[] data = memory.getData();
    for (int i = 0; i < shadowMem.length; i++)
      shadowMem[i] = data[i];
  }

  @Override
  public void beforeExecution(Instruction instruction) {
    int pc = state.getPc().read();
    int frame = frameIndex.getAsInt();
    if (frame != treeFrame) {
      if (calls.root() != null && treeFrame != Integer.MIN_VALUE)
        frameEnd.ended(treeFrame, calls, accesses);
      treeFrame = frame;
      calls.newFrame();
      accesses.newFrame();
    }
    calls.step(pc, state.getRegister(RegisterName.SP).read(),
        instruction.getLength());
    Tracer.currentCaller = calls.caller(); // an ISR keeps the caller of what it interrupted
    boolean continuation = pc == prevPc; // LDIR iteration / HALT re-execution
    prevPc = pc;
    Z80OpcodeInfo info = catalog.computeIfAbsent(pc, k -> Z80OpcodeInfo.of(instruction));
    // la constante del CP, del objeto DECODIFICADO que ya esta a mano. No se lee memoria:
    // ConstantOpcodeReference es el inmediato y su read() no toca el bus, asi que no mete
    // eventos falsos en la traza —que es lo que pasaria con un operando (HL).
    // la constante del CP. Medido con sondas, porque nada de esto era adivinable:
    //  - el `instruction` decodificado SI esta a mano en este runner (68 Cp en 120 frames);
    //  - su operando NO es ConstantOpcodeReference sino Memory8BitReference: el inmediato
    //    se modela como una lectura de pc+1;
    //  - y ese fetch esta SUPRIMIDO de la traza (info.suppressMem), asi que no aparece en
    //    site_stats y hay que sacarlo aparte.
    // Se lee del array CRUDO (Memory.getData()), que no dispara listeners: pasar por el
    // bus meteria un evento de lectura falso, justo lo que el resto del pipeline cree que
    // no existe.
    // EL RANGO DEL DESTINO, antes de operar: de ahi y del opcode sale si el `& 0xff` de la
    // traduccion puede dispararse. Solo si el destino es un REGISTRO -- una referencia a
    // memoria leida aca pasaria por el bus y meteria un evento falso, igual que el CP de abajo
    if (instruction instanceof TargetInstruction conDestino
        && conDestino.getTarget() instanceof Register registro)
      Tracer.target(pc, registro.getName(), registro.read());
    // ...y el DJNZ, que decrementa B sin ser una instruccion CON DESTINO: es una condicional, y
    // su B esta en la condicion. Es justo la que produce el `B = B - 1 & 255` de la traduccion
    // -- medido, los 22 sitios de esa forma en el artefacto son todos DJNZ, y sin esta rama la
    // tabla no tenia ninguno de ellos
    if (instruction instanceof DJNZ djnz
        && djnz.getCondition() != null && djnz.getCondition().getB() != null)
      Tracer.target(pc, djnz.getCondition().getB().getName(),
          djnz.getCondition().getB().read());
    if (instruction instanceof Cp cp
        && cp.getSource() instanceof Memory8BitReference ref) {
      int[] datos = ref.getMemory().getData();
      int dir = (pc + ref.getDelta()) & 0xffff;
      if (datos != null && dir < datos.length)
        Tracer.compare(pc, datos[dir]);
    }
    suppress = info.suppressMem;
    block = info.bulk || info.cpBlock || stackData && (info.push || info.pop);
    curPc = pc;
    curLen = Math.max(1, instruction.getLength());
    inExecution = true;
    if (continuation)
      return;
    Tracer.currentFrame = frame;
    if (track) {
      // same ordering contract as the Java runner: FRAME marker (then cell deltas)
      // before the ENTRY that opens the new invocation, path hash per executed pc
      if (Tracer.currentFrame != lastFrame) {
        lastFrame = Tracer.currentFrame;
        TrackLog.onFrame(Tracer.currentFrame, shadowMem);
      }
      TrackLog.onPc(pc, shadowMem);
    }
    Tracer.boundary(pc);
    Tracer.currentPc = pc;
    methodOf.computeIfAbsent(pc, k -> "$" + calls.current().routine());
    for (int slot : info.reads)
      Tracer.regRead(slot);
    if (info.push)
      Tracer.pushProv();
    if (info.pop)
      Tracer.popProv();
    if (info.ioIn)
      Tracer.ioIn();
    if (info.bulk) {
      int[] r = blockRegs(instruction);
      if (r != null) {
        int len = instruction instanceof RepeatingInstruction ? (r[2] == 0 ? 0x10000 : r[2]) : 1;
        int src = info.bulkBackward ? r[0] - (len - 1) : r[0];
        int dst = info.bulkBackward ? r[1] - (len - 1) : r[1];
        Tracer.bulk(pc, src, dst, len);
        if (track)
          TrackLog.bulkCopy(src, dst, len); // graphics-buffer reload: sprite identity source
      }
    }
    if (info.cpBlock) {
      int[] r = blockRegs(instruction);
      if (r != null)
        Tracer.rd(pc, r[0], 0);
    }
    for (int slot : info.writes)
      Tracer.regWrite(slot);
  }

  @Override
  public void afterExecution(Instruction instruction) {
    inExecution = false;
    calls.after(state.getRegister(RegisterName.SP).read());
    suppress = false;
    block = false;
    int pc = Tracer.currentPc;
    if (!equations.containsKey(pc))
      equations.put(pc, Z80OpcodeInfo.equation(instruction));
  }

  /**
   * who to tell as each frame ends (one at a time; the last one set wins). A frame ends when the
   * next one starts, so the last frame of a replay is only told by {@link #finish()}.
   */
  public void onFrameEnd(FrameEnd frameEnd) {
    this.frameEnd = frameEnd;
  }

  /** the replay ended: tells the frame running now, once; a later instruction starts a new one. */
  public void finish() {
    if (calls.root() != null && treeFrame != Integer.MIN_VALUE) {
      frameEnd.ended(treeFrame, calls, accesses);
      treeFrame = Integer.MIN_VALUE;
    }
  }

  /** a data read heard during the instruction running now. */
  void read(int address) {
    if (calls.current() != null)
      accesses.read(address, calls.current());
  }

  /** a data write heard during the instruction running now. */
  void write(int address) {
    if (calls.current() != null)
      accesses.write(address, calls.current());
  }

  /** the calls of the frame running now. */
  public CallTree calls() {
    return calls;
  }

  /** {HL, DE, BC} of a block instruction (the repeating wrapper unwraps to its Ldi/Cpi). */
  private int[] blockRegs(Instruction instruction) {
    Instruction inner = instruction instanceof RepeatingInstruction rep
        ? rep.getInstructionToRepeat() : instruction;
    if (inner instanceof Ldi ldi)
      return new int[]{ldi.getHl().read(), ldi.getDe().read(),
          ldi.getBc().read()};
    if (inner instanceof BlockInstruction blk)
      return new int[]{blk.getHl().read(), 0, blk.getBc().read()};
    return null;
  }

  /** the site table, one line per site, sorted by pc. */
  public List<String> siteLines() {
    List<String> lines = new ArrayList<>();
    lines.add("[");
    List<Integer> pcs = new ArrayList<>(catalog.keySet());
    Collections.sort(pcs);
    for (int i = 0; i < pcs.size(); i++) {
      int pc = pcs.get(i);
      Z80OpcodeInfo info = catalog.get(pc);
      String eq = equations.getOrDefault(pc, "");
      StringBuilder sb = new StringBuilder();
      sb.append("  {\"pc\": ").append(pc)
          .append(", \"method\": \"").append(esc(methodOf.getOrDefault(pc, "?"))).append('"')
          .append(", \"line\": 0")
          .append(", \"kind\": \"").append(info.kind).append('"')
          .append(", \"stmt\": \"").append(esc(eq)).append('"');
      String roles = info.rolesString();
      if (roles != null)
        sb.append(", \"roles\": \"").append(esc(roles)).append('"');
      sb.append(", \"equation\": \"").append(esc(eq)).append("\"}")
          .append(i < pcs.size() - 1 ? "," : "");
      lines.add(sb.toString());
    }
    lines.add("]");
    return lines;
  }

  private static String esc(String s) {
    return s.replace("\\", "\\\\").replace("\"", "\\\"");
  }
}
