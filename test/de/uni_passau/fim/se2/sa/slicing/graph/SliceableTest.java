package de.uni_passau.fim.se2.sa.slicing.graph;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;
import java.util.Set;
import java.util.HashSet;

class SliceableTest {

  @Test
  void testSliceableInterface_CanBeImplemented() {
    // Test that the interface can be implemented
    TestSliceable<String> sliceable = new TestSliceable<>();
    
    assertThat(sliceable).isNotNull(); // Interface implementation
  }

  @Test
  void testBackwardSlice_WithSimpleImplementation() {
    // Test backward slice with simple implementation
    TestSliceable<String> sliceable = new TestSliceable<>();
    sliceable.addDependency("B", "A"); // B depends on A
    sliceable.addDependency("C", "B"); // C depends on B
    
    Set<String> slice = sliceable.backwardSlice("C");
    
    assertThat(slice).containsExactlyInAnyOrder("A", "B", "C"); // Transitive closure
  }

  @Test
  void testBackwardSlice_SingleNode() {
    // Test backward slice with single node (no dependencies)
    TestSliceable<String> sliceable = new TestSliceable<>();
    
    Set<String> slice = sliceable.backwardSlice("A");
    
    assertThat(slice).containsExactly("A"); // Self-contained slice
  }

  @Test
  void testBackwardSlice_CyclicDependencies() {
    // Test backward slice with cyclic dependencies
    TestSliceable<String> sliceable = new TestSliceable<>();
    sliceable.addDependency("A", "B"); // A depends on B
    sliceable.addDependency("B", "C"); // B depends on C
    sliceable.addDependency("C", "A"); // C depends on A (cycle)
    
    Set<String> slice = sliceable.backwardSlice("A");
    
    assertThat(slice).containsExactlyInAnyOrder("A", "B", "C"); // All nodes in cycle
  }

  @Test
  void testBackwardSlice_DiamondDependencies() {
    // Test backward slice with diamond-shaped dependencies
    TestSliceable<String> sliceable = new TestSliceable<>();
    sliceable.addDependency("D", "B"); // D depends on B
    sliceable.addDependency("D", "C"); // D depends on C
    sliceable.addDependency("B", "A"); // B depends on A
    sliceable.addDependency("C", "A"); // C depends on A
    
    Set<String> slice = sliceable.backwardSlice("D");
    
    assertThat(slice).containsExactlyInAnyOrder("A", "B", "C", "D"); // All nodes
  }

  @Test
  void testBackwardSlice_NoCommonDependencies() {
    // Test backward slice with separate dependency chains
    TestSliceable<String> sliceable = new TestSliceable<>();
    sliceable.addDependency("B", "A"); // B depends on A
    sliceable.addDependency("D", "C"); // D depends on C (separate chain)
    
    Set<String> slice = sliceable.backwardSlice("B");
    
    assertThat(slice).containsExactlyInAnyOrder("A", "B"); // Only relevant chain
    assertThat(slice).doesNotContain("C", "D"); // Unrelated nodes excluded
  }

  /**
   * Simple test implementation of Sliceable for testing the interface.
   */
  private static class TestSliceable<T> implements Sliceable<T> {
    private final Set<Dependency<T>> dependencies = new HashSet<>();
    
    public void addDependency(T dependent, T dependency) {
      dependencies.add(new Dependency<>(dependent, dependency));
    }
    
    @Override
    public Set<T> backwardSlice(T criterion) {
      Set<T> slice = new HashSet<>();
      Set<T> worklist = new HashSet<>();
      
      worklist.add(criterion);
      
      while (!worklist.isEmpty()) {
        T current = worklist.iterator().next();
        worklist.remove(current);
        
        if (slice.add(current)) {
          // Add all dependencies of current to worklist
          for (Dependency<T> dep : dependencies) {
            if (dep.dependent.equals(current)) {
              worklist.add(dep.dependency);
            }
          }
        }
      }
      
      return slice;
    }
    
    private static class Dependency<T> {
      final T dependent;
      final T dependency;
      
      Dependency(T dependent, T dependency) {
        this.dependent = dependent;
        this.dependency = dependency;
      }
      
      @Override
      public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Dependency<?> that = (Dependency<?>) obj;
        return dependent.equals(that.dependent) && dependency.equals(that.dependency);
      }
      
      @Override
      public int hashCode() {
        return dependent.hashCode() * 31 + dependency.hashCode();
      }
    }
  }
} 