package de.uni_passau.fim.se2.sa.slicing.graph;

import de.uni_passau.fim.se2.sa.slicing.cfg.Node;
import de.uni_passau.fim.se2.sa.slicing.cfg.ProgramGraph;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

/** Provides an analysis that calculates the program-dependence graph. */
public class ProgramDependenceGraph extends Graph implements Sliceable<Node> {

  private ProgramGraph pdg;
  private final ProgramGraph cdg;
  private final ProgramGraph ddg;

  public ProgramDependenceGraph(ClassNode pClassNode, MethodNode pMethodNode) {
    super(pClassNode, pMethodNode);
    pdg = null;

    if (cfg != null) {
      cdg = new ControlDependenceGraph(pClassNode, pMethodNode).computeResult();
      ddg = new DataDependenceGraph(pClassNode, pMethodNode).computeResult();
    } else {
      cdg = null;
      ddg = null;
    }
  }

  public ProgramDependenceGraph(ClassNode pClassNode, MethodNode pMethodNode, ProgramGraph pPdg) {
    super(pClassNode, pMethodNode);
    pdg = pPdg;
    cdg = null;
    ddg = null;
  }

  public ProgramDependenceGraph(ProgramGraph pProgramGraph) {
    super(pProgramGraph);
    pdg = pProgramGraph;
    cdg = null;
    ddg = null;
  }

  /**
   * Computes the program-dependence graph from a control-flow graph.
   *
   * <p>You may wish to use the {@link ControlDependenceGraph} and {@link DataDependenceGraph} you
   * have already implemented to support computing the program-dependence graph.
   *
   * @return A program-dependence graph.
   */
  @Override
  public ProgramGraph computeResult() {
    if (pdg != null) {
      return pdg;
    }

    if (cfg == null || cdg == null || ddg == null) {
      return new ProgramGraph();
    }

    // Create a new PDG
    pdg = new ProgramGraph();

    // Add all nodes from the CFG
    for (Node node : cfg.getNodes()) {
      pdg.addNode(node);
    }

    // Add all edges from the CDG
    for (Node node : cdg.getNodes()) {
      for (Node successor : cdg.getSuccessors(node)) {
        pdg.addEdge(node, successor);
      }
    }

    // Add all edges from the DDG
    for (Node node : ddg.getNodes()) {
      for (Node successor : ddg.getSuccessors(node)) {
        pdg.addEdge(node, successor);
      }
    }

    return pdg;
  }

  /** {@inheritDoc} */
  @Override
  public Set<Node> backwardSlice(Node pCriterion) {
    if (pdg == null) {
      computeResult();
    }

    Set<Node> slice = new HashSet<>();
    Deque<Node> worklist = new ArrayDeque<>();
    worklist.push(pCriterion);

    while (!worklist.isEmpty()) {
      Node current = worklist.pop();
      if (slice.add(current)) {
        // Add all predecessors to the worklist
        for (Node pred : pdg.getPredecessors(current)) {
          worklist.push(pred);
        }
      }
    }

    return slice;
  }

  /**
   * Returns the ClassNode used to construct this PDG.
   * @return the ClassNode
   */
  public ClassNode getClassNode() {
    return classNode;
  }

  /**
   * Returns the MethodNode used to construct this PDG.
   * @return the MethodNode
   */
  public MethodNode getMethodNode() {
    return methodNode;
  }
}
