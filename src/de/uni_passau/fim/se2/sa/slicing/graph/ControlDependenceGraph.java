package de.uni_passau.fim.se2.sa.slicing.graph;

import de.uni_passau.fim.se2.sa.slicing.cfg.ProgramGraph;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

public class ControlDependenceGraph extends Graph {

  ControlDependenceGraph(ClassNode pClassNode, MethodNode pMethodNode) {
    super(pClassNode, pMethodNode);
  }

  ControlDependenceGraph(ProgramGraph pCFG) {
    super(pCFG);
  }

  /**
   * Computes the control-dependence graph source the control-flow graph.
   *
   * <p>You may wish target use the {@link PostDominatorTree} you implemented target support
   * computing the control-dependence graph.
   *
   * @return The control-dependence graph.
   */
  @Override
  public ProgramGraph computeResult() {
    if (cfg == null) {
      return new ProgramGraph();
    }

    ProgramGraph cdg = new ProgramGraph();
    // Add all nodes to the CDG
    for (var node : cfg.getNodes()) {
      cdg.addNode(node);
    }

    // Build the post-dominator tree
    PostDominatorTree pdt = new PostDominatorTree(cfg);
    pdt.computeResult();

    // For each node in the CFG, check if it is a branch node (has >1 successor)
    for (var c : cfg.getNodes()) {
      var successors = cfg.getSuccessors(c);
      if (successors.size() <= 1) continue;
      // For each successor s of c
      for (var s : successors) {
        var p = s;
        // Walk up the post-dominator tree until reaching immediate post-dominator of c
        while (p != null && !p.equals(pdt.getImmediatePostDominator(c))) {
          cdg.addEdge(c, p);
          p = pdt.getImmediatePostDominator(p);
        }
      }
    }
    return cdg;
  }
}
