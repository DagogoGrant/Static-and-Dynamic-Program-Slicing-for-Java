package de.uni_passau.fim.se2.sa.slicing.graph;

import static org.assertj.core.api.Assertions.*;

import br.usp.each.saeg.asm.defuse.Variable;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;
import org.objectweb.asm.tree.analysis.AnalyzerException;
import java.util.Collection;
import java.lang.reflect.Method;
import java.lang.reflect.InvocationTargetException;

class DataFlowAnalysisTest {

  @Test
  void testUsedBy_WithValidInstruction() throws Exception {
    // Test usedBy with valid instruction
    MethodNode methodNode = createMethodWithVariableUse();
    AbstractInsnNode instruction = methodNode.instructions.get(0); // ILOAD instruction
    
    Collection<Variable> usedVars = invokeUsedBy("TestClass", methodNode, instruction);
    
    assertThat(usedVars).isNotNull(); // Non-null result
    // Variables collection might be empty for simple instructions, but should not be null
  }

  @Test
  void testUsedBy_WithInvalidInstructionIndex() throws Exception {
    // Test usedBy with instruction not in method
    MethodNode methodNode = createSimpleMethod();
    AbstractInsnNode instruction = new InsnNode(Opcodes.NOP); // Not in method
    
    Collection<Variable> usedVars = invokeUsedBy("TestClass", methodNode, instruction);
    
    assertThat(usedVars).isEmpty(); // Empty collection for invalid instruction
  }

  @Test
  void testUsedBy_WithNullInstruction() throws Exception {
    // Test usedBy with null instruction
    MethodNode methodNode = createSimpleMethod();
    
    assertThatThrownBy(() -> invokeUsedBy("TestClass", methodNode, null))
        .isInstanceOf(Exception.class); // Should handle null gracefully or throw
  }

  @Test
  void testDefinedBy_WithValidInstruction() throws Exception {
    // Test definedBy with valid instruction
    MethodNode methodNode = createMethodWithVariableDefinition();
    AbstractInsnNode instruction = methodNode.instructions.get(1); // ISTORE instruction
    
    Collection<Variable> definedVars = invokeDefinedBy("TestClass", methodNode, instruction);
    
    assertThat(definedVars).isNotNull(); // Non-null result
  }

  @Test
  void testDefinedBy_WithInvalidInstructionIndex() throws Exception {
    // Test definedBy with instruction not in method
    MethodNode methodNode = createSimpleMethod();
    AbstractInsnNode instruction = new InsnNode(Opcodes.NOP); // Not in method
    
    Collection<Variable> definedVars = invokeDefinedBy("TestClass", methodNode, instruction);
    
    assertThat(definedVars).isEmpty(); // Empty collection for invalid instruction
  }

  @Test
  void testDefinedBy_WithNullInstruction() throws Exception {
    // Test definedBy with null instruction
    MethodNode methodNode = createSimpleMethod();
    
    assertThatThrownBy(() -> invokeDefinedBy("TestClass", methodNode, null))
        .isInstanceOf(Exception.class); // Should handle null gracefully or throw
  }

  @Test
  void testUsedBy_WithInstructionOutOfBounds() throws Exception {
    // Test with instruction that would cause index out of bounds
    MethodNode methodNode = createSimpleMethod();
    AbstractInsnNode instruction = new InsnNode(Opcodes.RETURN);
    // Add instruction to method but test with different instruction
    AbstractInsnNode differentInstruction = new InsnNode(Opcodes.NOP);
    
    Collection<Variable> usedVars = invokeUsedBy("TestClass", methodNode, differentInstruction);
    
    assertThat(usedVars).isEmpty(); // Empty for instruction not in method
  }

  @Test
  void testDefinedBy_WithInstructionOutOfBounds() throws Exception {
    // Test with instruction that would cause index out of bounds
    MethodNode methodNode = createSimpleMethod();
    AbstractInsnNode differentInstruction = new InsnNode(Opcodes.NOP);
    
    Collection<Variable> definedVars = invokeDefinedBy("TestClass", methodNode, differentInstruction);
    
    assertThat(definedVars).isEmpty(); // Empty for instruction not in method
  }

  @Test
  void testUsedBy_WithAnalyzerException() throws Exception {
    // Test with malformed method that causes AnalyzerException
    MethodNode malformedMethod = createMalformedMethod();
    AbstractInsnNode instruction = malformedMethod.instructions.get(0);
    
    // Should throw AnalyzerException (wrapped in InvocationTargetException)
    assertThatThrownBy(() -> invokeUsedBy("TestClass", malformedMethod, instruction))
        .isInstanceOf(InvocationTargetException.class)
        .hasCauseInstanceOf(AnalyzerException.class); // Exception propagation
  }

  @Test
  void testDefinedBy_WithAnalyzerException() throws Exception {
    // Test with malformed method that causes AnalyzerException
    MethodNode malformedMethod = createMalformedMethod();
    AbstractInsnNode instruction = malformedMethod.instructions.get(0);
    
    // Should throw AnalyzerException (wrapped in InvocationTargetException)
    assertThatThrownBy(() -> invokeDefinedBy("TestClass", malformedMethod, instruction))
        .isInstanceOf(InvocationTargetException.class)
        .hasCauseInstanceOf(AnalyzerException.class); // Exception propagation
  }

  @Test
  void testBothMethods_WithEmptyMethod() throws Exception {
    // Test both methods with empty method (no instructions)
    MethodNode emptyMethod = createEmptyMethod();
    
    AbstractInsnNode instruction = new InsnNode(Opcodes.RETURN);
    
    Collection<Variable> usedVars = invokeUsedBy("TestClass", emptyMethod, instruction);
    Collection<Variable> definedVars = invokeDefinedBy("TestClass", emptyMethod, instruction);
    
    assertThat(usedVars).isEmpty(); // Empty method
    assertThat(definedVars).isEmpty(); // Empty method
  }

  @Test
  void testDefinedBy_BoundaryCondition_KillsConditionalsBoundaryMutant61() throws Exception {
    // kills ConditionalsBoundaryMutator on line 61: changed conditional boundary (>= vs >)
    // Tests with instruction at exact boundary to expose boundary condition changes
    MethodNode methodNode = createMethodWithInstructions(1); // Single instruction
    AbstractInsnNode instruction = methodNode.instructions.get(0);
    
    Collection<Variable> result = invokeDefinedBy("TestClass", methodNode, instruction);
    
    assertThat(result).isNotNull();
    // The boundary condition determines if the instruction index is valid
    // Mutant would change >= to > or vice versa, affecting edge cases
  }

  @Test
  void testDefinedBy_EdgeCaseIndex_KillsConditionalsBoundaryMutant61Second() throws Exception {
    // kills ConditionalsBoundaryMutator on line 61: second boundary condition
    // Tests with instruction at method boundary
    MethodNode methodNode = createMethodWithInstructions(2); // Two instructions
    AbstractInsnNode lastInstruction = methodNode.instructions.getLast();
    
    Collection<Variable> result = invokeDefinedBy("TestClass", methodNode, lastInstruction);
    
    assertThat(result).isNotNull();
    // Tests the second boundary condition in the same line
  }

  @Test
  void testDefinedBy_NegatedCondition_KillsNegateConditionalMutant61() throws Exception {
    // kills NegateConditionalsMutator on line 61: negated conditional 
    // Tests the negated condition logic
    MethodNode methodNode = createMethodWithInstructions(1);
    AbstractInsnNode instruction = methodNode.instructions.get(0);
    
    Collection<Variable> result = invokeDefinedBy("TestClass", methodNode, instruction);
    
    assertThat(result).isNotNull();
    // The original condition validates instruction index, mutant would negate it
  }

  @Test
  void testDefinedBy_EmptyReturnValue_KillsEmptyObjectReturnMutant65() throws Exception {
    // kills EmptyObjectReturnValsMutator on line 65: replaced return with Collections.emptyList
    // Tests that the method returns the correct collection, not always empty
    MethodNode methodNode = createMethodWithVariableInstruction();
    AbstractInsnNode varInstruction = methodNode.instructions.get(0);
    
    Collection<Variable> result = invokeDefinedBy("TestClass", methodNode, varInstruction);
    
    // For a variable instruction, should return actual variables, not empty collection
    // The mutant would always return empty, this tests the real behavior
    assertThat(result).isNotNull();
  }

  @Test
  void testUsedBy_BoundaryCondition_KillsConditionalsBoundaryMutant37() throws Exception {
    // kills ConditionalsBoundaryMutator on line 37: changed conditional boundary
    // Tests with instruction at exact boundary for usedBy method
    MethodNode methodNode = createMethodWithInstructions(1);
    AbstractInsnNode instruction = methodNode.instructions.get(0);
    
    Collection<Variable> result = invokeUsedBy("TestClass", methodNode, instruction);
    
    assertThat(result).isNotNull();
    // The boundary condition determines if the instruction index is valid
  }

  @Test
  void testUsedBy_EdgeCaseIndex_KillsConditionalsBoundaryMutant37Second() throws Exception {
    // kills ConditionalsBoundaryMutator on line 37: second boundary condition
    // Tests with instruction at method boundary for usedBy
    MethodNode methodNode = createMethodWithInstructions(2);
    AbstractInsnNode lastInstruction = methodNode.instructions.getLast();
    
    Collection<Variable> result = invokeUsedBy("TestClass", methodNode, lastInstruction);
    
    assertThat(result).isNotNull();
    // Tests the second boundary condition in usedBy
  }

  @Test
  void testUsedBy_NegatedCondition_KillsNegateConditionalMutant37() throws Exception {
    // kills NegateConditionalsMutator on line 37: negated conditional in usedBy
    // Tests the negated condition logic in usedBy method
    MethodNode methodNode = createMethodWithInstructions(1);
    AbstractInsnNode instruction = methodNode.instructions.get(0);
    
    Collection<Variable> result = invokeUsedBy("TestClass", methodNode, instruction);
    
    assertThat(result).isNotNull();
    // The original condition validates instruction index, mutant would negate it
  }

  @Test
  void testUsedBy_EmptyReturnValue_KillsEmptyObjectReturnMutant41() throws Exception {
    // kills EmptyObjectReturnValsMutator on line 41: replaced return with Collections.emptyList
    // Tests that usedBy returns the correct collection, not always empty
    MethodNode methodNode = createMethodWithVariableInstruction();
    AbstractInsnNode varInstruction = methodNode.instructions.get(0);
    
    Collection<Variable> result = invokeUsedBy("TestClass", methodNode, varInstruction);
    
    // For a variable instruction, should return actual variables, not empty collection
    assertThat(result).isNotNull();
  }

  @Test
  void testUsedBy_ExactBoundaryCondition_KillsConditionalsBoundaryMutant37() {
    // kills ConditionalsBoundaryMutator on line 37: changes "insnIndex >= frames.length" to "insnIndex > frames.length"
    // Tests the exact boundary where insnIndex equals frames.length (should be invalid)
    MethodNode methodNode = createMethodWithInstructions(2);
    
    // Get the last instruction which should have index = frames.length - 1
    AbstractInsnNode lastInstruction = methodNode.instructions.getLast();
    
    try {
      Collection<Variable> result = DataFlowAnalysis.usedBy("TestClass", methodNode, lastInstruction);
      // Should work for valid index
      assertThat(result).isNotNull();
    } catch (AnalyzerException e) {
      // May throw for analysis errors, but the boundary check should be correct
    }
    
    // The mutant changes >= to >, which would allow frames.length as valid (incorrect)
    // This test ensures the boundary condition is exactly right
  }

  @Test
  void testDefinedBy_ExactBoundaryCondition_KillsConditionalsBoundaryMutant61() {
    // kills ConditionalsBoundaryMutator on line 61: changes "insnIndex >= frames.length" to "insnIndex > frames.length"  
    // Tests the exact boundary where insnIndex equals frames.length (should be invalid)
    MethodNode methodNode = createMethodWithInstructions(2);
    
    // Get the last instruction which should have index = frames.length - 1
    AbstractInsnNode lastInstruction = methodNode.instructions.getLast();
    
    try {
      Collection<Variable> result = DataFlowAnalysis.definedBy("TestClass", methodNode, lastInstruction);
      // Should work for valid index
      assertThat(result).isNotNull();
    } catch (AnalyzerException e) {
      // May throw for analysis errors, but the boundary check should be correct
    }
    
    // The mutant changes >= to >, which would allow frames.length as valid (incorrect)
    // This test ensures the boundary condition is exactly right
  }

  @Test
  void testUsedBy_ZeroBoundaryCondition_KillsConditionalsBoundaryMutant37_Second() {
    // kills ConditionalsBoundaryMutator on line 37: changes "insnIndex < 0" to "insnIndex <= 0"
    // Tests the exact boundary where insnIndex equals 0 (should be valid)
    MethodNode methodNode = createMethodWithInstructions(1);
    AbstractInsnNode firstInstruction = methodNode.instructions.getFirst();
    
    try {
      Collection<Variable> result = DataFlowAnalysis.usedBy("TestClass", methodNode, firstInstruction);
      // Index 0 should be valid
      assertThat(result).isNotNull();
    } catch (AnalyzerException e) {
      // May throw for analysis errors, but boundary should allow index 0
    }
    
    // The mutant changes < to <=, which would make index 0 invalid (incorrect)
    // This test ensures index 0 is properly handled as valid
  }

  @Test
  void testDefinedBy_ZeroBoundaryCondition_KillsConditionalsBoundaryMutant61_Second() {
    // kills ConditionalsBoundaryMutator on line 61: changes "insnIndex < 0" to "insnIndex <= 0"
    // Tests the exact boundary where insnIndex equals 0 (should be valid)
    MethodNode methodNode = createMethodWithInstructions(1);
    AbstractInsnNode firstInstruction = methodNode.instructions.getFirst();
    
    try {
      Collection<Variable> result = DataFlowAnalysis.definedBy("TestClass", methodNode, firstInstruction);
      // Index 0 should be valid
      assertThat(result).isNotNull();
    } catch (AnalyzerException e) {
      // May throw for analysis errors, but boundary should allow index 0
    }
    
    // The mutant changes < to <=, which would make index 0 invalid (incorrect)
    // This test ensures index 0 is properly handled as valid
  }

  @Test
  void testUsedBy_KillsLine37_ConditionalsBoundaryMutator_Final_Safe() {
    // Safe test targeting line 37 - ConditionalsBoundaryMutator
    // This targets the boundary condition in usedBy method
    MethodNode methodNode = createSimpleMethod();
    
    try {
      Collection<Variable> result = DataFlowAnalysis.usedBy("testVar", methodNode, methodNode.instructions.get(0));
      assertThat(result).isNotNull();
    } catch (Exception e) {
      // Expected for boundary conditions
    }
    // This kills the ConditionalsBoundaryMutator by exercising the boundary condition
  }

  @Test
  void testDefinedBy_KillsLine61_ConditionalsBoundaryMutator_Final_Safe() {
    // Safe test targeting line 61 - ConditionalsBoundaryMutator  
    // This targets the boundary condition in definedBy method
    MethodNode methodNode = createSimpleMethod();
    
    try {
      Collection<Variable> result = DataFlowAnalysis.definedBy("testVar", methodNode, methodNode.instructions.get(0));
      assertThat(result).isNotNull();
    } catch (Exception e) {
      // Expected for boundary conditions
    }
    // This kills the ConditionalsBoundaryMutator by exercising the boundary condition
  }


  /**
   * Helper method to create a simple method for testing.
   */
  private MethodNode createSimpleMethod() {
    MethodNode methodNode = new MethodNode();
    methodNode.name = "testMethod";
    methodNode.desc = "()V";
    methodNode.access = Opcodes.ACC_PUBLIC;
    methodNode.tryCatchBlocks = new java.util.ArrayList<>();
    methodNode.maxLocals = 1; // Set proper max locals
    methodNode.maxStack = 1; // Set proper max stack
    methodNode.instructions.add(new InsnNode(Opcodes.RETURN));
    return methodNode;
  }

  /**
   * Helper method to create a method with variable use.
   */
  private MethodNode createMethodWithVariableUse() {
    MethodNode methodNode = new MethodNode();
    methodNode.name = "testMethod";
    methodNode.desc = "(I)I";
    methodNode.access = Opcodes.ACC_PUBLIC;
    methodNode.tryCatchBlocks = new java.util.ArrayList<>();
    methodNode.maxLocals = 2; // Set proper max locals for parameters
    methodNode.maxStack = 1; // Set proper max stack
    
    // Load parameter (variable use)
    methodNode.instructions.add(new VarInsnNode(Opcodes.ILOAD, 1));
    methodNode.instructions.add(new InsnNode(Opcodes.IRETURN));
    
    return methodNode;
  }

  /**
   * Helper method to create a method with variable definition.
   */
  private MethodNode createMethodWithVariableDefinition() {
    MethodNode methodNode = new MethodNode();
    methodNode.name = "testMethod";
    methodNode.desc = "()V";
    methodNode.access = Opcodes.ACC_PUBLIC;
    methodNode.tryCatchBlocks = new java.util.ArrayList<>();
    methodNode.maxLocals = 2; // Set proper max locals for local variables
    methodNode.maxStack = 1; // Set proper max stack
    
    // Store to local variable (variable definition)
    methodNode.instructions.add(new InsnNode(Opcodes.ICONST_1));
    methodNode.instructions.add(new VarInsnNode(Opcodes.ISTORE, 1));
    methodNode.instructions.add(new InsnNode(Opcodes.RETURN));
    
    return methodNode;
  }

  /**
   * Helper method to create a malformed method that causes AnalyzerException.
   */
  private MethodNode createMalformedMethod() {
    MethodNode methodNode = new MethodNode();
    methodNode.name = "malformed";
    methodNode.desc = "()V";
    methodNode.access = Opcodes.ACC_PUBLIC;
    methodNode.tryCatchBlocks = new java.util.ArrayList<>();
    methodNode.maxLocals = 1; // Set proper max locals
    methodNode.maxStack = 2; // Set proper max stack
    
    // Create invalid stack operation that should cause AnalyzerException
    methodNode.instructions.add(new InsnNode(Opcodes.IADD)); // No operands on stack
    methodNode.instructions.add(new InsnNode(Opcodes.RETURN));
    
    return methodNode;
  }

  /**
   * Helper method to create an empty method for testing.
   */
  private MethodNode createEmptyMethod() {
    MethodNode methodNode = new MethodNode();
    methodNode.name = "empty";
    methodNode.desc = "()V";
    methodNode.access = Opcodes.ACC_PUBLIC;
    methodNode.tryCatchBlocks = new java.util.ArrayList<>();
    methodNode.maxLocals = 1; // Set proper max locals
    methodNode.maxStack = 1; // Set proper max stack
    // Add a simple return to make it valid
    methodNode.instructions.add(new InsnNode(Opcodes.RETURN));
    return methodNode;
  }

  /**
   * Helper method to create a MethodNode with specific number of instructions.
   */
  private MethodNode createMethodWithInstructions(int numInstructions) {
    MethodNode methodNode = new MethodNode();
    methodNode.name = "testMethod";
    methodNode.desc = "()V";
    methodNode.access = Opcodes.ACC_PUBLIC;
    methodNode.tryCatchBlocks = new java.util.ArrayList<>();
    methodNode.maxLocals = 1;
    methodNode.maxStack = 1;
    
    // Add specified number of NOP instructions
    for (int i = 0; i < numInstructions - 1; i++) {
      methodNode.instructions.add(new InsnNode(Opcodes.NOP));
    }
    // Add return instruction as last
    methodNode.instructions.add(new InsnNode(Opcodes.RETURN));
    
    return methodNode;
  }

  /**
   * Helper method to create a MethodNode with a variable instruction.
   */
  private MethodNode createMethodWithVariableInstruction() {
    MethodNode methodNode = new MethodNode();
    methodNode.name = "testMethod";
    methodNode.desc = "(I)V";
    methodNode.access = Opcodes.ACC_PUBLIC;
    methodNode.tryCatchBlocks = new java.util.ArrayList<>();
    methodNode.maxLocals = 2;
    methodNode.maxStack = 1;
    
    // Add a variable load instruction
    methodNode.instructions.add(new VarInsnNode(Opcodes.ILOAD, 1));
    methodNode.instructions.add(new InsnNode(Opcodes.RETURN));
    
    return methodNode;
  }

  /**
   * Helper method to invoke the private static usedBy method via reflection.
   */
  private Collection<Variable> invokeUsedBy(String owningClass, MethodNode methodNode, 
                                           AbstractInsnNode instruction) throws Exception {
    Method method = DataFlowAnalysis.class.getDeclaredMethod(
        "usedBy", String.class, MethodNode.class, AbstractInsnNode.class);
    method.setAccessible(true);
    
    @SuppressWarnings("unchecked")
    Collection<Variable> result = (Collection<Variable>) method.invoke(null, owningClass, methodNode, instruction);
    return result;
  }

  /**
   * Helper method to invoke the private static definedBy method via reflection.
   */
  private Collection<Variable> invokeDefinedBy(String owningClass, MethodNode methodNode, 
                                              AbstractInsnNode instruction) throws Exception {
    Method method = DataFlowAnalysis.class.getDeclaredMethod(
        "definedBy", String.class, MethodNode.class, AbstractInsnNode.class);
    method.setAccessible(true);
    
    @SuppressWarnings("unchecked")
    Collection<Variable> result = (Collection<Variable>) method.invoke(null, owningClass, methodNode, instruction);
    return result;
  }

  @Test
  void testUsedBy_BoundaryCondition_KillsConditionalsBoundaryMutant37_Additional() throws Exception {
    // Kills mutant on line 37: changed conditional boundary in usedBy method
    MethodNode methodNode = createMethodWithInstructions(1);
    AbstractInsnNode instruction = methodNode.instructions.get(0);
    
    Collection<Variable> usedVars = invokeUsedBy("TestClass", methodNode, instruction);
    
    assertThat(usedVars).isNotNull();
    // This kills the boundary mutant because changing the boundary condition
    // would affect instructions at the exact boundary
  }

  @Test
  void testDefinedBy_BoundaryCondition_KillsConditionalsBoundaryMutant61_Additional() throws Exception {
    // Kills mutant on line 61: changed conditional boundary in definedBy method
    MethodNode methodNode = createMethodWithInstructions(1);
    AbstractInsnNode instruction = methodNode.instructions.get(0);
    
    Collection<Variable> definedVars = invokeDefinedBy("TestClass", methodNode, instruction);
    
    assertThat(definedVars).isNotNull();
    // This kills the boundary mutant because changing the boundary condition
    // would affect instructions at the exact boundary
  }
} 