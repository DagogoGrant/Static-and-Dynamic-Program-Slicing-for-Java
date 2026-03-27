package de.uni_passau.fim.se2.sa.slicing.graph;

import de.uni_passau.fim.se2.sa.slicing.cfg.Node;
import de.uni_passau.fim.se2.sa.slicing.cfg.ProgramGraph;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

/** Provides an analysis computing a post-dominator tree for a CFG. */
public class PostDominatorTree extends Graph {

  private Map<Node, Node> immediatePostDominators;
  private ProgramGraph reversedCFG;

  PostDominatorTree(ClassNode pClassNode, MethodNode pMethodNode) {
    super(pClassNode, pMethodNode);
  }

  PostDominatorTree(ProgramGraph pCFG) {
    super(pCFG);
  }

  /**
   * Computes the post-dominator tree of the method.
   *
   * <p>The implementation uses the {@link #cfg} graph as the starting point.
   *
   * @return The post-dominator tree of the control-flow graph
   */
  @Override
  public ProgramGraph computeResult() {
    if (cfg == null) {
      return new ProgramGraph();
    }

    // Step 1: Create reversed CFG
    reversedCFG = reverseGraph(cfg);

    // Step 2: Find EXIT node (node with no successors in original CFG)
    Optional<Node> exitNodeOpt = cfg.getExit();
    if (exitNodeOpt.isEmpty()) {
      return new ProgramGraph();
    }
    Node exitNode = exitNodeOpt.get();

    // Step 3: Initialize post-dominator sets
    Map<Node, java.util.Set<Node>> postDominators = new HashMap<>();
    var allNodes = new HashSet<>(cfg.getNodes());
    for (Node n : cfg.getNodes()) {
      if (n.equals(exitNode)) {
        postDominators.put(n, new HashSet<>(Set.of(exitNode)));
      } else {
        postDominators.put(n, new HashSet<>(allNodes));
      }
    }

    // Step 4: Iteratively compute post-dominators
    boolean changed;
    do {
      changed = false;
      for (Node n : cfg.getNodes()) {
        if (n.equals(exitNode)) continue;
        // Intersect post-dominator sets of all successors
        Set<Node> newSet = new HashSet<>();
        var successors = cfg.getSuccessors(n);
        if (!successors.isEmpty()) {
          newSet.addAll(postDominators.get(successors.iterator().next()));
          for (Node s : successors) {
            newSet.retainAll(postDominators.get(s));
          }
        }
        newSet.add(n);
        if (!newSet.equals(postDominators.get(n))) {
          postDominators.put(n, newSet);
          changed = true;
        }
      }
    } while (changed);

    // Step 5: Compute immediate post-dominator for each node
    immediatePostDominators = new HashMap<>();
    for (Node n : cfg.getNodes()) {
      if (n.equals(exitNode)) {
        immediatePostDominators.put(n, n);
        continue;
      }
      Set<Node> pds = new HashSet<>(postDominators.get(n));
      pds.remove(n);
      // The immediate post-dominator is the closest one in the set
      Node ipdom = null;
      for (Node pd : pds) {
        boolean isImmediate = true;
        for (Node other : pds) {
          if (!other.equals(pd) && postDominators.get(other).contains(pd)) {
            isImmediate = false;
            break;
          }
        }
        if (isImmediate) {
          ipdom = pd;
          break;
        }
      }
      immediatePostDominators.put(n, ipdom);
    }

    // Step 6: Build the post-dominator tree
    ProgramGraph pdt = new ProgramGraph();
    for (Node n : cfg.getNodes()) {
      pdt.addNode(n);
    }
    for (Node n : cfg.getNodes()) {
      Node ipdom = immediatePostDominators.get(n);
      if (ipdom != null && !n.equals(ipdom)) {
        pdt.addEdge(ipdom, n);
      }
    }
    return pdt;
  }
  
  /**
   * Returns the immediate post-dominator of a node.
   */
  public Node getImmediatePostDominator(Node node) {
    if (immediatePostDominators == null) {
      computeResult();
    }
    return immediatePostDominators.get(node);
  }
  
  /**
   * Computes the intersection of two nodes in the post-dominator tree.
   * Uses the "intersect" algorithm from the Cooper, Harvey & Kennedy paper.
   */
  private Node intersect(Node node1, Node node2) {
    Node finger1 = node1;
    Node finger2 = node2;
    
    while (!finger1.equals(finger2)) {
      // Find the node with the higher post-order number
      // Since we don't have post-order numbers, we'll use a simple approach
      // and traverse up the tree until we find a common ancestor
      
      // Move finger1 up if it's not the root
      if (immediatePostDominators.get(finger1) != null && !finger1.equals(immediatePostDominators.get(finger1))) {
        finger1 = immediatePostDominators.get(finger1);
      } else {
        finger2 = immediatePostDominators.get(finger2);
      }
    }
    
    return finger1;
  }
}
