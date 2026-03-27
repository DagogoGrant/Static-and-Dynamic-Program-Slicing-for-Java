package de.uni_passau.fim.se2.sa.slicing.graph;

import br.usp.each.saeg.asm.defuse.Variable;
import de.uni_passau.fim.se2.sa.slicing.cfg.Node;
import de.uni_passau.fim.se2.sa.slicing.cfg.ProgramGraph;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

public class DataDependenceGraph extends Graph {

  DataDependenceGraph(ClassNode pClassNode, MethodNode pMethodNode) {
    super(pClassNode, pMethodNode);
  }

  /**
   * Computes the data-dependence graph from the control-flow graph.
   *
   * <p>This requires the computation of the reaching-definition algorithm. We recommend using the
   * provided {@link DataFlowAnalysis} implementation.
   *
   * <p>Remember that the CFG stores for each node the instruction at that node. With that, calling
   * {@link DataFlowAnalysis#definedBy(String, MethodNode, AbstractInsnNode)} provides a collection
   * of {@link Variable}s that are defined by this particular instruction; calling {@link
   * DataFlowAnalysis#usedBy(String, MethodNode, AbstractInsnNode)} provides a collection of {@link
   * Variable}s that are used by this particular instruction, respectively. From this information
   * you can compute for each node n in the CFG the GEN[n] and KILL[n] sets. Afterwards, it is
   * possible to compute the IN[n] and OUT[n] sets using the reaching-definitions algorithm.
   *
   * <p>Finally, you can compute all def-use pairs and construct the data-dependence graph from
   * these pairs.
   *
   * @return The data-dependence graph for a control-flow graph
   */
  @Override
  public ProgramGraph computeResult() {
    if (cfg == null || classNode == null || methodNode == null) {
      return new ProgramGraph();
    }

    // Step 1: Collect all variables and create a mapping
    Set<String> allVariables = new HashSet<>();
    Map<Node, Set<String>> nodeDefines = new HashMap<>();
    Map<Node, Set<String>> nodeUses = new HashMap<>();
    Map<String, Variable> canonicalVariable = new HashMap<>();
    
    for (Node node : cfg.getNodes()) {
      nodeDefines.put(node, new HashSet<>());
      nodeUses.put(node, new HashSet<>());
      
      AbstractInsnNode instruction = node.getInstruction();
      if (instruction != null) {
        try {
          Collection<Variable> definedVars = DataFlowAnalysis.definedBy(
              classNode.name, methodNode, instruction);
          for (Variable v : definedVars) {
            String key = v.toString();
            nodeDefines.get(node).add(key);
            allVariables.add(key);
            canonicalVariable.putIfAbsent(key, v);
          }
          
          Collection<Variable> usedVars = DataFlowAnalysis.usedBy(
              classNode.name, methodNode, instruction);
          for (Variable v : usedVars) {
            String key = v.toString();
            nodeUses.get(node).add(key);
            allVariables.add(key);
            canonicalVariable.putIfAbsent(key, v);
          }
        } catch (Exception e) {
          // Ignore analysis errors
        }
      }
    }

    // Step 2: Compute reaching definitions using a worklist algorithm
    Map<Node, Map<String, Set<Node>>> reachingDefs = new HashMap<>();
    
    // Initialize
    for (Node node : cfg.getNodes()) {
      reachingDefs.put(node, new HashMap<>());
      for (String var : allVariables) {
        reachingDefs.get(node).put(var, new HashSet<>());
      }
    }
    
    // Use a worklist approach for better convergence
    java.util.Queue<Node> worklist = new java.util.LinkedList<>(cfg.getNodes());
    
    while (!worklist.isEmpty()) {
      Node node = worklist.poll();
      Map<String, Set<Node>> oldReachingDefs = reachingDefs.get(node);
      Map<String, Set<Node>> newReachingDefs = new HashMap<>();
      for (String var : allVariables) {
        // Start with the union of all reaching definitions from predecessors
        Set<Node> union = new HashSet<>();
        for (Node pred : cfg.getPredecessors(node)) {
          union.addAll(reachingDefs.get(pred).get(var));
        }
        // If this node defines the variable, replace with just this node
        if (nodeDefines.get(node).contains(var)) {
          union.clear();
          union.add(node);
        }
        newReachingDefs.put(var, union);
      }
      // Check if changed and add successors to worklist
      if (!newReachingDefs.equals(oldReachingDefs)) {
        reachingDefs.put(node, newReachingDefs);
        worklist.addAll(cfg.getSuccessors(node));
      }
    }

    // Step 3: Build data dependence graph
    ProgramGraph ddg = new ProgramGraph();
    
    // Add all nodes
    for (Node node : cfg.getNodes()) {
      ddg.addNode(node);
    }
    
    // Add edges from definitions to uses
    for (Node node : cfg.getNodes()) {
      // For each variable used at this node
      for (String var : nodeUses.get(node)) {
        // Compute reaching definitions *before* the definition at this node
        Set<Node> reachingDefsBefore = new HashSet<>();
        for (Node pred : cfg.getPredecessors(node)) {
          reachingDefsBefore.addAll(reachingDefs.get(pred).get(var));
        }
        // If this node also defines the variable, do not include itself
        // (since the use is before the def at this node)
        for (Node defNode : reachingDefsBefore) {
          ddg.addEdge(defNode, node);
        }
      }
    }
    
    return ddg;
  }
  
  /**
   * Represents a definition of a variable at a specific node.
   */
  private static class Definition {
    final Node node;
    final Variable variable;
    
    Definition(Node node, Variable variable) {
      this.node = node;
      this.variable = variable;
    }
    
    @Override
    public boolean equals(Object obj) {
      if (this == obj) return true;
      if (obj == null || getClass() != obj.getClass()) return false;
      Definition that = (Definition) obj;
      return node.equals(that.node) && variable.equals(that.variable);
    }
    
    @Override
    public int hashCode() {
      return node.hashCode() * 31 + variable.hashCode();
    }
  }
}
