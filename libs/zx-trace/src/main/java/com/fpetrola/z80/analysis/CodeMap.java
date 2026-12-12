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
import com.fpetrola.z80.instructions.impl.Call;
import com.fpetrola.z80.instructions.impl.RST;
import com.fpetrola.z80.instructions.impl.Ret;
import com.fpetrola.z80.instructions.types.AbstractInstruction;
import com.fpetrola.z80.instructions.types.ConditionalInstruction;
import com.fpetrola.z80.instructions.types.Instruction;
import com.fpetrola.z80.opcodes.references.ConditionAlwaysTrue;
import com.fpetrola.z80.spy.ExecutionListener;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * THE MAP OF THE CODE as it ran: what each executed instruction is (a call, a return, a decision)
 * and where it went next, and from that, for every decision, where its two ways meet again -its
 * immediate post-dominator- inside its routine. A call counts as the instruction after it; a return
 * leaves the routine. Where the two ways only meet as the routine returns, the decision governs
 * until its activation is left; where they never meet, it is not known.
 *
 * <p>Code that never returns -the program's main loop, or where the run stopped- would leave every
 * decision in it without a meeting point. So a way to an instruction that never ran counts as a way
 * out, and every closed loop with no way out is given one at its lowest address, which is its head
 * in the shape compilers and hand-written loops leave.
 */
public final class CodeMap implements ExecutionListener {
  /** the two ways only meet as the routine returns: the decision governs until its activation is left. */
  public static final int WHEN_IT_RETURNS = -2;
  /** they never meet, as far as the run showed. */
  public static final int UNKNOWN = -1;
  private static final int EXIT = -3;

  private static final class Site {
    boolean call, ret, decides;
    int length;
    final Set<Integer> next = new TreeSet<>();
  }

  private final State state;
  private final Map<Integer, Site> sites = new HashMap<>();
  private int pc;
  private Map<Integer, Integer> joins;

  public CodeMap(State state) {
    this.state = state;
  }

  @Override
  public void beforeExecution(Instruction instruction) {
    pc = state.getPc().read();
    sites.computeIfAbsent(pc, k -> kindOf(instruction));
  }

  @Override
  public void afterExecution(Instruction instruction) {
    Site site = sites.get(pc);
    int next = ((AbstractInstruction) instruction).getNextPC();
    site.next.add(next != -1 ? next & 0xffff : (pc + site.length) & 0xffff);
    if (site.next.size() > 1 && !site.call && !site.ret)
      site.decides = true;
  }

  private static Site kindOf(Instruction instruction) {
    Site site = new Site();
    site.length = Math.max(1, instruction.getLength());
    site.call = instruction instanceof Call || instruction instanceof RST;
    site.ret = instruction instanceof Ret;
    site.decides = instruction instanceof ConditionalInstruction<?> conditional
        && !(conditional.getCondition() instanceof ConditionAlwaysTrue);
    return site;
  }

  /** whether the instruction at {@code pc} chose between two ways in this run: a condition, or a jump whose target changed. */
  public boolean decides(int pc) {
    Site site = sites.get(pc);
    return site != null && site.decides;
  }

  /** where the two ways of the decision at {@code pc} meet again: an address, {@link #WHEN_IT_RETURNS} or {@link #UNKNOWN}. */
  public int joinOf(int pc) {
    if (joins == null)
      joins = postDominators();
    return joins.getOrDefault(pc, UNKNOWN);
  }

  /** the ways out of an instruction inside its routine. */
  private List<Integer> waysOut(int pc, Site site) {
    List<Integer> out = new ArrayList<>();
    if (site.ret) {
      out.add(EXIT);
      if (site.decides)
        out.add((pc + site.length) & 0xffff);
    } else if (site.call)
      out.add((pc + site.length) & 0xffff);
    else
      site.next.forEach(to -> out.add(sites.containsKey(to) ? to : EXIT));
    if (closesALoop.contains(pc))
      out.add(EXIT);
    return out;
  }

  /** the lowest instruction of every closed loop with no way out, which is given one. */
  private final Set<Integer> closesALoop = new HashSet<>();

  private void openClosedLoops() {
    closesALoop.clear();
    for (Set<Integer> stuck = notReachingTheExit(); !stuck.isEmpty(); stuck = notReachingTheExit())
      for (Set<Integer> loop : sinkComponents(stuck))
        closesALoop.add(loop.stream().min(Integer::compare).orElseThrow());
  }

  private Set<Integer> notReachingTheExit() {
    Map<Integer, List<Integer>> comesFrom = new HashMap<>();
    sites.forEach((pc, site) -> waysOut(pc, site).forEach(to -> comesFrom.computeIfAbsent(to, k -> new ArrayList<>()).add(pc)));
    Set<Integer> reached = new HashSet<>(reversePostorderFromExit(comesFrom));
    Set<Integer> stuck = new HashSet<>(sites.keySet());
    stuck.removeAll(reached);
    return stuck;
  }

  /** the strongly connected parts of {@code nodes} that no way leaves for another part: Tarjan's, iteratively. */
  private List<Set<Integer>> sinkComponents(Set<Integer> nodes) {
    Map<Integer, Integer> component = new HashMap<>();
    List<Set<Integer>> components = new ArrayList<>();
    Map<Integer, Integer> index = new HashMap<>(), low = new HashMap<>();
    ArrayDeque<Integer> onStack = new ArrayDeque<>();
    Set<Integer> stacked = new HashSet<>();
    for (int start : new TreeSet<>(nodes)) {
      if (index.containsKey(start))
        continue;
      ArrayDeque<int[]> work = new ArrayDeque<>();
      work.push(new int[]{start, 0});
      while (!work.isEmpty()) {
        int[] top = work.peek();
        int node = top[0];
        if (top[1] == 0 && !index.containsKey(node)) {
          index.put(node, index.size());
          low.put(node, index.get(node));
          onStack.push(node);
          stacked.add(node);
        }
        List<Integer> outs = waysOut(node, sites.get(node)).stream().filter(nodes::contains).toList();
        if (top[1] < outs.size()) {
          int next = outs.get(top[1]++);
          if (!index.containsKey(next))
            work.push(new int[]{next, 0});
          else if (stacked.contains(next))
            low.put(node, Math.min(low.get(node), index.get(next)));
          continue;
        }
        work.pop();
        if (!work.isEmpty())
          low.put(work.peek()[0], Math.min(low.get(work.peek()[0]), low.get(node)));
        if (low.get(node).equals(index.get(node))) {
          Set<Integer> part = new HashSet<>();
          int member;
          do {
            member = onStack.pop();
            stacked.remove(member);
            part.add(member);
            component.put(member, components.size());
          } while (member != node);
          components.add(part);
        }
      }
    }
    List<Set<Integer>> sinks = new ArrayList<>();
    for (int i = 0; i < components.size(); i++) {
      int self = i;
      boolean leaves = components.get(i).stream().anyMatch(node -> waysOut(node, sites.get(node)).stream()
          .anyMatch(to -> nodes.contains(to) && component.get(to) != self));
      if (!leaves)
        sinks.add(components.get(i));
    }
    return sinks;
  }

  /** Cooper, Harvey and Kennedy's dominators, on the graph reversed from its exit. */
  private Map<Integer, Integer> postDominators() {
    openClosedLoops();
    Map<Integer, List<Integer>> comesFrom = new HashMap<>();
    sites.forEach((pc, site) -> waysOut(pc, site).forEach(to -> comesFrom.computeIfAbsent(to, k -> new ArrayList<>()).add(pc)));
    List<Integer> order = reversePostorderFromExit(comesFrom);
    Map<Integer, Integer> index = new HashMap<>();
    for (int i = 0; i < order.size(); i++)
      index.put(order.get(i), i);
    Map<Integer, Integer> idom = new HashMap<>();
    idom.put(EXIT, EXIT);
    for (boolean changed = true; changed; ) {
      changed = false;
      for (int node : order) {
        if (node == EXIT)
          continue;
        Integer chosen = null;
        Site site = sites.get(node);
        for (int out : site == null ? List.<Integer>of() : waysOut(node, site))
          if (idom.containsKey(out))
            chosen = chosen == null ? out : meet(out, chosen, idom, index);
        if (chosen != null && !chosen.equals(idom.get(node))) {
          idom.put(node, chosen);
          changed = true;
        }
      }
    }
    Map<Integer, Integer> joins = new HashMap<>();
    sites.forEach((pc, site) -> {
      if (site.decides && idom.containsKey(pc))
        joins.put(pc, idom.get(pc) == EXIT ? WHEN_IT_RETURNS : idom.get(pc));
    });
    return joins;
  }

  private static int meet(int a, int b, Map<Integer, Integer> idom, Map<Integer, Integer> index) {
    while (a != b) {
      while (index.get(a) > index.get(b))
        a = idom.get(a);
      while (index.get(b) > index.get(a))
        b = idom.get(b);
    }
    return a;
  }

  private static List<Integer> reversePostorderFromExit(Map<Integer, List<Integer>> comesFrom) {
    List<Integer> postorder = new ArrayList<>();
    Set<Integer> seen = new HashSet<>();
    ArrayDeque<int[]> stack = new ArrayDeque<>();
    stack.push(new int[]{EXIT, 0});
    seen.add(EXIT);
    while (!stack.isEmpty()) {
      int[] top = stack.peek();
      List<Integer> from = comesFrom.getOrDefault(top[0], List.of());
      if (top[1] < from.size()) {
        int next = from.get(top[1]++);
        if (seen.add(next))
          stack.push(new int[]{next, 0});
      } else {
        postorder.add(stack.pop()[0]);
      }
    }
    java.util.Collections.reverse(postorder);
    return postorder;
  }
}
