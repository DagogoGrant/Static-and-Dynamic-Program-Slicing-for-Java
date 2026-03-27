package de.uni_passau.fim.se2.sa.slicing.instrumentation;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import java.lang.instrument.ClassFileTransformer;
import java.security.ProtectionDomain;

public class LineCoverageTransformer implements ClassFileTransformer {

  private final String instrumentationTarget;

  public LineCoverageTransformer(String pInstrumentationTarget) {
    instrumentationTarget = pInstrumentationTarget.replace('.', '/');
  }

  @Override
  public byte[] transform(
      ClassLoader pClassLoader,
      String pClassName,
      Class<?> pClassBeingRedefined,
      ProtectionDomain pProtectionDomain,
      byte[] pClassFileBuffer) {
    if (isIgnored(pClassName)) {
      return pClassFileBuffer;
    }

    try {
      ClassReader cr = new ClassReader(pClassFileBuffer);
      ClassWriter cw = new ClassWriter(cr, ClassWriter.COMPUTE_FRAMES);
      InstrumentationAdapter adapter = new InstrumentationAdapter(org.objectweb.asm.Opcodes.ASM9, cw);
      cr.accept(adapter, 0);
      return cw.toByteArray();
    } catch (Exception e) {
      // If instrumentation fails, return the original bytecode
      return pClassFileBuffer;
    }
  }

  private boolean isIgnored(String pClassName) {
    return !pClassName.startsWith(instrumentationTarget);
  }
}
