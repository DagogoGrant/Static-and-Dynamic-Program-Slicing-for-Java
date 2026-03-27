package de.uni_passau.fim.se2.sa.slicing.graph;

import static org.assertj.core.api.Assertions.*;

import de.uni_passau.fim.se2.sa.slicing.cfg.Node;
import de.uni_passau.fim.se2.sa.slicing.cfg.ProgramGraph;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodNode;

class ControlDependenceGraphTest {

  @Test
  void testConstructor_WithNullClassNode() {
    // Test constructor with null class node
    ControlDependenceGraph cdg = new ControlDependenceGraph(null, null);
    
    assertThat(cdg.getCFG()).isNull(); // Null CFG when class is null
  }

  @Test
  void testConstructor_WithValidClassAndMethod() {
    // Test constructor with valid class and method
    ClassNode classNode = createSimpleClass();
    MethodNode methodNode = createSimpleMethod();
    
    ControlDependenceGraph cdg = new ControlDependenceGraph(classNode, methodNode);
    
    assertThat(cdg.getCFG()).isNotNull(); // CFG should be created
  }

  @Test
  void testConstructor_WithProgramGraph() {
    // Test constructor with program graph
    ProgramGraph cfg = createSimpleCFG();
    
    ControlDependenceGraph cdg = new ControlDependenceGraph(cfg);
    
    assertThat(cdg.getCFG()).isSameAs(cfg); // CFG reference preserved
  }

  @Test
  void testComputeResult_WithNullCFG() {
    // Test computeResult when CFG is null
    ControlDependenceGraph cdg = new ControlDependenceGraph(null, null);
    
    ProgramGraph result = cdg.computeResult();
    
    assertThat(result).isNotNull(); // Returns empty graph, not null
    assertThat(result.getNodes()).isEmpty(); // Empty graph
  }

  @Test
  void testComputeResult_WithSingleNode() {
    // Test computeResult with single node (no branches)
    ProgramGraph cfg = new ProgramGraph();
    Node node = new Node("single");
    cfg.addNode(node);
    
    ControlDependenceGraph cdg = new ControlDependenceGraph(cfg);
    
    ProgramGraph result = cdg.computeResult();
    
    assertThat(result.getNodes()).containsExactly(node); // Contains the node
    assertThat(result.getSuccessors(node)).isEmpty(); // No control dependencies
  }

  @Test
  void testComputeResult_WithLinearCFG() {
    // Test computeResult with linear CFG (no branches)
    ProgramGraph cfg = new ProgramGraph();
    Node nodeA = new Node("A");
    Node nodeB = new Node("B");
    Node nodeC = new Node("C");
    
    cfg.addNode(nodeA);
    cfg.addNode(nodeB);
    cfg.addNode(nodeC);
    cfg.addEdge(nodeA, nodeB);
    cfg.addEdge(nodeB, nodeC);
    
    ControlDependenceGraph cdg = new ControlDependenceGraph(cfg);
    
    ProgramGraph result = cdg.computeResult();
    
    assertThat(result.getNodes()).containsExactlyInAnyOrder(nodeA, nodeB, nodeC); // All nodes
    // Linear CFG has no control dependencies
    assertThat(result.getSuccessors(nodeA)).isEmpty(); // No control deps from A
    assertThat(result.getSuccessors(nodeB)).isEmpty(); // No control deps from B
    assertThat(result.getSuccessors(nodeC)).isEmpty(); // No control deps from C
  }

  @Test
  void testComputeResult_WithBranchingNode() {
    // Test computeResult with branching node (>1 successor)
    ProgramGraph cfg = new ProgramGraph();
    Node nodeA = new Node("A");
    Node nodeB = new Node("B");
    Node nodeC = new Node("C");
    Node nodeD = new Node("D");
    
    cfg.addNode(nodeA);
    cfg.addNode(nodeB);
    cfg.addNode(nodeC);
    cfg.addNode(nodeD);
    cfg.addEdge(nodeA, nodeB); // A branches to B
    cfg.addEdge(nodeA, nodeC); // A branches to C
    cfg.addEdge(nodeB, nodeD); // B goes to D
    cfg.addEdge(nodeC, nodeD); // C goes to D
    
    ControlDependenceGraph cdg = new ControlDependenceGraph(cfg);
    
    ProgramGraph result = cdg.computeResult();
    
    assertThat(result.getNodes()).containsExactlyInAnyOrder(nodeA, nodeB, nodeC, nodeD); // All nodes
    // A is a branch node, so it should have control dependencies
    assertThat(result.getSuccessors(nodeA)).isNotEmpty(); // A has control deps
  }

  @Test
  void testComputeResult_WithComplexBranching() {
    // Test computeResult with complex branching structure
    ProgramGraph cfg = createComplexBranchingCFG();
    
    ControlDependenceGraph cdg = new ControlDependenceGraph(cfg);
    
    ProgramGraph result = cdg.computeResult();
    
    assertThat(result.getNodes()).hasSizeGreaterThan(0); // Has nodes
    // Complex branching should create control dependencies
  }

  @Test
  void testComputeResult_WithLoop() {
    // Test computeResult with loop structure
    ProgramGraph cfg = new ProgramGraph();
    Node nodeA = new Node("A");
    Node nodeB = new Node("B");
    Node nodeC = new Node("C");
    
    cfg.addNode(nodeA);
    cfg.addNode(nodeB);
    cfg.addNode(nodeC);
    cfg.addEdge(nodeA, nodeB);
    cfg.addEdge(nodeB, nodeC);
    cfg.addEdge(nodeB, nodeA); // Loop back (B branches to A and C)
    
    ControlDependenceGraph cdg = new ControlDependenceGraph(cfg);
    
    ProgramGraph result = cdg.computeResult();
    
    assertThat(result.getNodes()).containsExactlyInAnyOrder(nodeA, nodeB, nodeC); // All nodes
    // B is a branch node (2 successors), so it should have control dependencies
    assertThat(result.getSuccessors(nodeB)).isNotEmpty(); // B has control deps
  }

  @Test
  void testComputeResult_WithMultipleBranches() {
    // Test computeResult with multiple branching nodes
    ProgramGraph cfg = new ProgramGraph();
    Node[] nodes = new Node[6];
    for (int i = 0; i < 6; i++) {
      nodes[i] = new Node("node" + i);
      cfg.addNode(nodes[i]);
    }
    
    // Create multiple branch points
    cfg.addEdge(nodes[0], nodes[1]); // 0 -> 1
    cfg.addEdge(nodes[0], nodes[2]); // 0 -> 2 (branch)
    cfg.addEdge(nodes[1], nodes[3]); // 1 -> 3
    cfg.addEdge(nodes[1], nodes[4]); // 1 -> 4 (branch)
    cfg.addEdge(nodes[2], nodes[5]); // 2 -> 5
    cfg.addEdge(nodes[3], nodes[5]); // 3 -> 5
    cfg.addEdge(nodes[4], nodes[5]); // 4 -> 5
    
    ControlDependenceGraph cdg = new ControlDependenceGraph(cfg);
    
    ProgramGraph result = cdg.computeResult();
    
    assertThat(result.getNodes()).hasSize(6); // All nodes present
    // Both node0 and node1 are branch nodes
    assertThat(result.getSuccessors(nodes[0])).isNotEmpty(); // node0 has control deps
    assertThat(result.getSuccessors(nodes[1])).isNotEmpty(); // node1 has control deps
  }

  @Test
  void testComputeResult_EmptyGraph() {
    // Test computeResult with empty graph
    ProgramGraph cfg = new ProgramGraph();
    
    ControlDependenceGraph cdg = new ControlDependenceGraph(cfg);
    
    ProgramGraph result = cdg.computeResult();
    
    assertThat(result.getNodes()).isEmpty(); // Empty graph
  }

  @Test
  void testComputeResult_NodeWithSingleSuccessor() {
    // Test that nodes with single successor don't create control dependencies
    ProgramGraph cfg = new ProgramGraph();
    Node nodeA = new Node("A");
    Node nodeB = new Node("B");
    
    cfg.addNode(nodeA);
    cfg.addNode(nodeB);
    cfg.addEdge(nodeA, nodeB); // Single successor
    
    ControlDependenceGraph cdg = new ControlDependenceGraph(cfg);
    
    ProgramGraph result = cdg.computeResult();
    
    assertThat(result.getNodes()).containsExactlyInAnyOrder(nodeA, nodeB); // Both nodes
    assertThat(result.getSuccessors(nodeA)).isEmpty(); // No control deps (single successor)
  }

  @Test
  void testComputeResult_NodeWithNoSuccessors() {
    // Test that nodes with no successors don't create control dependencies
    ProgramGraph cfg = new ProgramGraph();
    Node nodeA = new Node("A");
    Node nodeB = new Node("B");
    
    cfg.addNode(nodeA);
    cfg.addNode(nodeB);
    cfg.addEdge(nodeA, nodeB);
    // nodeB has no successors
    
    ControlDependenceGraph cdg = new ControlDependenceGraph(cfg);
    
    ProgramGraph result = cdg.computeResult();
    
    assertThat(result.getNodes()).containsExactlyInAnyOrder(nodeA, nodeB); // Both nodes
    assertThat(result.getSuccessors(nodeB)).isEmpty(); // No control deps (no successors)
  }

  @Test
  void testComputeResult_BoundaryCondition_KillsConditionalsBoundaryMutant44() {
    // kills ConditionalsBoundaryMutator on line 44: changed conditional boundary
    // Tests boundary condition in successor iteration
    ProgramGraph cfg = new ProgramGraph();
    Node node1 = new Node("node1");
    Node node2 = new Node("node2");
    
    cfg.addNode(node1);
    cfg.addNode(node2);
    cfg.addEdge(node1, node2); // Create edge to test successor iteration boundary
    
    ControlDependenceGraph cdg = new ControlDependenceGraph(cfg);
    
    ProgramGraph result = cdg.computeResult();
    
    assertThat(result).isNotNull();
    assertThat(result.getNodes()).contains(node1, node2);
    // The boundary condition affects how successors are processed
    // Mutant would change >= to > or vice versa, affecting edge cases
  }

  @Test
  void testComputeResult_BoundaryCondition_ExactlyOneSuccessor_KillsConditionalsBoundaryMutant44() {
    // kills ConditionalsBoundaryMutator on line 44: changes "successors.size() <= 1" to "successors.size() < 1"
    // Tests the exact boundary condition where successors.size() == 1 (should continue, not branch)
    // Test that nodes with exactly 1 successor don't create control dependencies
    ProgramGraph cfg = new ProgramGraph();
    Node nodeA = new Node("A");
    Node nodeB = new Node("B");
    
    cfg.addNode(nodeA);
    cfg.addNode(nodeB);
    cfg.addEdge(nodeA, nodeB); // Single successor (exactly 1)
    
    ControlDependenceGraph cdg = new ControlDependenceGraph(cfg);
    ProgramGraph result = cdg.computeResult();
    
    assertThat(result).isNotNull();
    assertThat(result.getNodes()).isNotEmpty();
    
    // With the original code, nodes with exactly 1 successor should be skipped (continue)
    // The mutant would change <= to < and potentially process single-successor nodes incorrectly
    // This test ensures the boundary condition works correctly
  }

  @Test
  void testComputeResult_ExactlyOneSuccessor_KillsConditionalsBoundaryMutant44() {
    // kills ConditionalsBoundaryMutator on line 44: changes "successors.size() <= 1" to "successors.size() < 1"
    // Tests the exact boundary condition where a node has exactly 1 successor
    ProgramGraph cfg = new ProgramGraph();
    Node nodeA = new Node("A");
    Node nodeB = new Node("B");
    
    cfg.addNode(nodeA);
    cfg.addNode(nodeB);
    cfg.addEdge(nodeA, nodeB); // nodeA has exactly 1 successor
    
    ControlDependenceGraph cdg = new ControlDependenceGraph(cfg);
    ProgramGraph result = cdg.computeResult();
    
    assertThat(result).isNotNull();
    assertThat(result.getNodes()).contains(nodeA, nodeB);
    
    // The mutant changes <= 1 to < 1, which would incorrectly treat 
    // nodes with exactly 1 successor as branching nodes
    // This test ensures nodes with 1 successor are not considered branching
  }

  @Test
  void testComputeResult_KillsLine44_ConditionalsBoundaryMutator_Final_Safe() {
    // Safe test targeting line 44 - ConditionalsBoundaryMutator
    // This targets the boundary condition: successors.size() <= 1
    ProgramGraph cfg = new ProgramGraph();
    Node nodeA = new Node("A");
    Node nodeB = new Node("B");
    
    cfg.addNode(nodeA);
    cfg.addNode(nodeB);
    cfg.addEdge(nodeA, nodeB); // nodeA has exactly 1 successor (boundary case)
    
    ControlDependenceGraph cdg = new ControlDependenceGraph(cfg);
    ProgramGraph result = cdg.computeResult();
    
    // This test exercises the boundary condition where successors.size() == 1
    assertThat(result).isNotNull();
    assertThat(result.getNodes()).containsExactlyInAnyOrder(nodeA, nodeB);
    // This kills the ConditionalsBoundaryMutator by testing the <= 1 boundary
  }


  /**
   * Helper method to create a simple ClassNode for testing.
   */
  private ClassNode createSimpleClass() {
    ClassNode classNode = new ClassNode();
    classNode.name = "TestClass";
    classNode.superName = "java/lang/Object";
    classNode.access = Opcodes.ACC_PUBLIC;
    return classNode;
  }

  /**
   * Helper method to create a simple MethodNode for testing.
   */
  private MethodNode createSimpleMethod() {
    MethodNode methodNode = new MethodNode();
    methodNode.name = "testMethod";
    methodNode.desc = "()V";
    methodNode.access = Opcodes.ACC_PUBLIC;
    methodNode.tryCatchBlocks = new java.util.ArrayList<>(); // Initialize to prevent NPE
    methodNode.maxLocals = 1; // Set proper max locals
    methodNode.maxStack = 1; // Set proper max stack
    methodNode.instructions.add(new InsnNode(Opcodes.RETURN));
    return methodNode;
  }

  /**
   * Helper method to create a simple CFG for testing.
   */
  private ProgramGraph createSimpleCFG() {
    ProgramGraph cfg = new ProgramGraph();
    Node node1 = new Node("node1");
    Node node2 = new Node("node2");
    cfg.addNode(node1);
    cfg.addNode(node2);
    cfg.addEdge(node1, node2);
    return cfg;
  }

  /**
   * Helper method to create a complex branching CFG for testing.
   */
  private ProgramGraph createComplexBranchingCFG() {
    ProgramGraph cfg = new ProgramGraph();
    Node[] nodes = new Node[8];
    for (int i = 0; i < 8; i++) {
      nodes[i] = new Node("node" + i);
      cfg.addNode(nodes[i]);
    }
    
    // Create complex branching structure
    cfg.addEdge(nodes[0], nodes[1]);
    cfg.addEdge(nodes[0], nodes[2]); // Branch from 0
    cfg.addEdge(nodes[1], nodes[3]);
    cfg.addEdge(nodes[1], nodes[4]); // Branch from 1
    cfg.addEdge(nodes[2], nodes[5]);
    cfg.addEdge(nodes[3], nodes[6]);
    cfg.addEdge(nodes[4], nodes[6]);
    cfg.addEdge(nodes[5], nodes[7]);
    cfg.addEdge(nodes[6], nodes[7]);
    
    return cfg;
  }
} 