package de.uni_passau.fim.se2.sa.slicing.instrumentation;

import de.uni_passau.fim.se2.sa.slicing.coverage.CoverageTracker;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

public class InstrumentationAdapter extends ClassVisitor {

  public InstrumentationAdapter(int pAPI, ClassWriter pClassWriter) {
    super(pAPI, pClassWriter);
  }

  @Override
  public MethodVisitor visitMethod(
      int pAccess, String pName, String pDescriptor, String pSignature, String[] pExceptions) {
    MethodVisitor mv = super.visitMethod(pAccess, pName, pDescriptor, pSignature, pExceptions);
    return new MethodVisitor(api, mv) {
      @Override
      public void visitLineNumber(int pLine, Label pStart) {
        super.visitLineNumber(pLine, pStart);
        
        // Push the line number onto the stack
        super.visitLdcInsn(pLine);
        
        // Call CoverageTracker.trackLineVisit(int)
        super.visitMethodInsn(
            Opcodes.INVOKESTATIC,
            "de/uni_passau/fim/se2/sa/slicing/coverage/CoverageTracker",
            "trackLineVisit",
            "(I)V",
            false);
      }
    };
  }
}
