package de.uni_passau.fim.se2.sa.slicing.instrumentation;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import java.security.ProtectionDomain;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Label;

class LineCoverageTransformerTest {

  @Test
  void testConstructor_WithDottedClassName() {
    // Test constructor converts dots to slashes
    LineCoverageTransformer transformer = new LineCoverageTransformer("com.example.Test");
    
    // Test that ignored classes work correctly with converted target
    byte[] original = createSimpleClassBytes();
    byte[] result = transformer.transform(null, "com/other/Class", null, null, original);
    
    assertThat(result).isSameAs(original); // Reference equality - no transformation
  }

  @Test
  void testTransform_IgnoredClass_DifferentPackage() {
    // Test class outside target package is ignored
    LineCoverageTransformer transformer = new LineCoverageTransformer("com.target");
    byte[] original = createSimpleClassBytes();
    
    byte[] result = transformer.transform(
        null, "com/other/SomeClass", null, null, original);
    
    assertThat(result).isSameAs(original); // No transformation - same reference
  }

  @Test
  void testTransform_IgnoredClass_EmptyTarget() {
    // Test with empty target string
    LineCoverageTransformer transformer = new LineCoverageTransformer("");
    byte[] original = createSimpleClassBytes();
    
    byte[] result = transformer.transform(
        null, "com/example/Test", null, null, original);
    
    assertThat(result).isNotSameAs(original); // Should transform (empty prefix matches all)
  }

  @Test
  void testTransform_TargetClass_SamePackage() {
    // Test class in target package gets transformed
    LineCoverageTransformer transformer = new LineCoverageTransformer("com.example");
    byte[] original = createSimpleClassBytes();
    
    byte[] result = transformer.transform(
        null, "com/example/TestClass", null, null, original);
    
    assertThat(result).isNotSameAs(original); // Should be transformed - different reference
    assertThat(result.length).isGreaterThan(0); // Valid bytecode length
  }

  @Test
  void testTransform_TargetClass_SubPackage() {
    // Test class in sub-package of target gets transformed
    LineCoverageTransformer transformer = new LineCoverageTransformer("com.example");
    byte[] original = createSimpleClassBytes();
    
    byte[] result = transformer.transform(
        null, "com/example/sub/TestClass", null, null, original);
    
    assertThat(result).isNotSameAs(original); // Should be transformed
  }

  @Test
  void testTransform_ExactMatch() {
    // Test exact class name match
    LineCoverageTransformer transformer = new LineCoverageTransformer("com.example.TestClass");
    byte[] original = createSimpleClassBytes();
    
    byte[] result = transformer.transform(
        null, "com/example/TestClass", null, null, original);
    
    assertThat(result).isNotSameAs(original); // Should be transformed
  }

  @Test
  void testTransform_PartialMatch_ShouldIgnore() {
    // Test partial match that should be ignored
    LineCoverageTransformer transformer = new LineCoverageTransformer("com.example.test");
    byte[] original = createSimpleClassBytes();
    
    byte[] result = transformer.transform(
        null, "com/example/tes", null, null, original); // Shorter than target
    
    assertThat(result).isSameAs(original); // Should not transform
  }

  @Test
  void testTransform_InvalidBytecode_ReturnsOriginal() {
    // Test with invalid bytecode - should return original on exception
    LineCoverageTransformer transformer = new LineCoverageTransformer("com.example");
    byte[] invalidBytecode = {0x01, 0x02, 0x03}; // Invalid class file
    
    byte[] result = transformer.transform(
        null, "com/example/TestClass", null, null, invalidBytecode);
    
    assertThat(result).isSameAs(invalidBytecode); // Exception handling - returns original
  }

  @Test
  void testTransform_NullBytecode_ReturnsNull() {
    // Test with null bytecode
    LineCoverageTransformer transformer = new LineCoverageTransformer("com.example");
    
    byte[] result = transformer.transform(
        null, "com/example/TestClass", null, null, null);
    
    assertThat(result).isNull(); // Null input handling
  }

  @Test
  void testTransform_EmptyBytecode() {
    // Test with empty bytecode array
    LineCoverageTransformer transformer = new LineCoverageTransformer("com.example");
    byte[] empty = new byte[0];
    
    byte[] result = transformer.transform(
        null, "com/example/TestClass", null, null, empty);
    
    assertThat(result).isSameAs(empty); // Exception handling for empty array
  }

  @Test
  void testIsIgnored_CaseSensitive() {
    // Test case sensitivity of package matching
    LineCoverageTransformer transformer = new LineCoverageTransformer("Com.Example");
    byte[] original = createSimpleClassBytes();
    
    byte[] result = transformer.transform(
        null, "com/example/TestClass", null, null, original);
    
    assertThat(result).isSameAs(original); // Case mismatch - should ignore
  }

  @Test
  void testTransform_WithAllParameters() {
    // Test with all parameters provided (for coverage)
    LineCoverageTransformer transformer = new LineCoverageTransformer("com.example");
    byte[] original = createSimpleClassBytes();
    ClassLoader loader = this.getClass().getClassLoader();
    ProtectionDomain domain = this.getClass().getProtectionDomain();
    
    byte[] result = transformer.transform(
        loader, "com/example/TestClass", String.class, domain, original);
    
    assertThat(result).isNotSameAs(original); // Should transform regardless of extra params
  }

  @Test
  void testTransform_ClassReaderAcceptCall_KillsVoidMethodCallMutant31() {
    // kills VoidMethodCallMutator on line 31: removed call to ClassReader::accept
    // Tests that transformation actually processes the bytecode
    LineCoverageTransformer transformer = new LineCoverageTransformer("de.uni_passau.fim.se2.sa.slicing");
    
    // Create simple valid bytecode with line numbers
    ClassWriter cw = new ClassWriter(0);
    cw.visit(Opcodes.V11, Opcodes.ACC_PUBLIC, "de/uni_passau/fim/se2/sa/slicing/TestClass", null, "java/lang/Object", null);
    
    // Add a method with line numbers
    MethodVisitor mv = cw.visitMethod(Opcodes.ACC_PUBLIC, "testMethod", "()V", null, null);
    mv.visitCode();
    Label l0 = new Label();
    mv.visitLabel(l0);
    mv.visitLineNumber(10, l0);  // Add line number
    mv.visitInsn(Opcodes.NOP);
    mv.visitInsn(Opcodes.RETURN);
    mv.visitMaxs(1, 1);
    mv.visitEnd();
    
    cw.visitEnd();
    byte[] originalBytecode = cw.toByteArray();
    
    // Transform the bytecode
    byte[] transformedBytecode = transformer.transform(
        null, "de/uni_passau/fim/se2/sa/slicing/TestClass", null, null, originalBytecode);
    
    // The transformation should modify the bytecode (add instrumentation)
    assertThat(transformedBytecode).isNotNull();
    assertThat(transformedBytecode.length).isGreaterThan(originalBytecode.length);
    // The mutant would return original bytecode without processing, 
    // so it would be same length or null
  }

  /**
   * Creates a minimal valid class file for testing.
   * This ensures we have valid bytecode that can be processed by ASM.
   */
  private byte[] createSimpleClassBytes() {
    ClassWriter cw = new ClassWriter(0);
    cw.visit(Opcodes.V11, Opcodes.ACC_PUBLIC, "TestClass", null, "java/lang/Object", null);
    
    // Add a simple constructor
    var mv = cw.visitMethod(Opcodes.ACC_PUBLIC, "<init>", "()V", null, null);
    mv.visitCode();
    mv.visitVarInsn(Opcodes.ALOAD, 0);
    mv.visitMethodInsn(Opcodes.INVOKESPECIAL, "java/lang/Object", "<init>", "()V", false);
    mv.visitInsn(Opcodes.RETURN);
    mv.visitMaxs(1, 1);
    mv.visitEnd();
    
    cw.visitEnd();
    return cw.toByteArray();
  }
}
