package de.uni_passau.fim.se2.sa.slicing.graph;

import br.usp.each.saeg.asm.defuse.DefUseAnalyzer;
import br.usp.each.saeg.asm.defuse.DefUseInterpreter;
import br.usp.each.saeg.asm.defuse.DefUseFrame;
import br.usp.each.saeg.asm.defuse.Value;
import br.usp.each.saeg.asm.defuse.Variable;
import java.util.Collection;
import java.util.Collections;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.analysis.Analyzer;
import org.objectweb.asm.tree.analysis.AnalyzerException;

/** Provides a simple data-flow analysis. */
class DataFlowAnalysis {

  private DataFlowAnalysis() {}

  /**
   * Provides the collection of {@link Variable}s that are used by the given instruction.
   *
   * @param pOwningClass The class that owns the method
   * @param pMethodNode The method that contains the instruction
   * @param pInstruction The instruction
   * @return The collection of {@link Variable}s that are used by the given instruction
   * @throws AnalyzerException In case an error occurs during the analysis
   */
  static Collection<Variable> usedBy(
      String pOwningClass, MethodNode pMethodNode, AbstractInsnNode pInstruction)
      throws AnalyzerException {
    DefUseInterpreter interpreter = new DefUseInterpreter();
    Analyzer<Value> analyzer = new Analyzer<>(interpreter);
    DefUseAnalyzer defUseAnalyzer = new DefUseAnalyzer(analyzer, interpreter);
    DefUseFrame[] frames = defUseAnalyzer.analyze(pOwningClass, pMethodNode);
    int insnIndex = pMethodNode.instructions.indexOf(pInstruction);
    if (insnIndex < 0 || insnIndex >= frames.length) {
      return Collections.emptyList();
    }
    DefUseFrame frame = frames[insnIndex];
    return frame.getUses();
  }

  /**
   * Provides the collection of {@link Variable}s that are defined by the given instruction.
   *
   * @param pOwningClass The class that owns the method
   * @param pMethodNode The method that contains the instruction
   * @param pInstruction The instruction
   * @return The collection of {@link Variable}s that are defined by the given instruction
   * @throws AnalyzerException In case an error occurs during the analysis
   */
  static Collection<Variable> definedBy(
      String pOwningClass, MethodNode pMethodNode, AbstractInsnNode pInstruction)
      throws AnalyzerException {
    DefUseInterpreter interpreter = new DefUseInterpreter();
    Analyzer<Value> analyzer = new Analyzer<>(interpreter);
    DefUseAnalyzer defUseAnalyzer = new DefUseAnalyzer(analyzer, interpreter);
    DefUseFrame[] frames = defUseAnalyzer.analyze(pOwningClass, pMethodNode);
    int insnIndex = pMethodNode.instructions.indexOf(pInstruction);
    if (insnIndex < 0 || insnIndex >= frames.length) {
      return Collections.emptyList();
    }
    DefUseFrame frame = frames[insnIndex];
    return frame.getDefinitions();
  }
}
