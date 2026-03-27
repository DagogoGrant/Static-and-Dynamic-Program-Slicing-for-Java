package de.uni_passau.fim.se2.sa.slicing.coverage;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Set;

class CoverageTrackerTest {

  @BeforeEach
  void setUp() {
    // Reset coverage before each test to ensure isolation
    CoverageTracker.reset();
  }

  @Test
  void testGetVisitedLines_EmptyInitially() {
    // Initially no lines visited - tests empty collection branch
    Set<Integer> visitedLines = CoverageTracker.getVisitedLines();
    
    assertThat(visitedLines).isEmpty(); // Empty set mutation: != vs ==
  }

  @Test
  void testTrackLineVisit_SingleLine() {
    // Track a single line visit
    CoverageTracker.trackLineVisit(42);
    
    Set<Integer> visitedLines = CoverageTracker.getVisitedLines();
    assertThat(visitedLines).containsExactly(42); // Collection content mutation
  }

  @Test
  void testTrackLineVisit_MultipleLines() {
    // Track multiple different lines
    CoverageTracker.trackLineVisit(10);
    CoverageTracker.trackLineVisit(20);
    CoverageTracker.trackLineVisit(30);
    
    Set<Integer> visitedLines = CoverageTracker.getVisitedLines();
    assertThat(visitedLines).containsExactlyInAnyOrder(10, 20, 30); // Size/content mutations
  }

  @Test
  void testTrackLineVisit_DuplicateLines() {
    // Track same line multiple times - LinkedHashSet should maintain uniqueness
    CoverageTracker.trackLineVisit(15);
    CoverageTracker.trackLineVisit(15);
    CoverageTracker.trackLineVisit(15);
    
    Set<Integer> visitedLines = CoverageTracker.getVisitedLines();
    assertThat(visitedLines).containsExactly(15); // Duplicate handling mutation
  }

  @Test
  void testTrackLineVisit_NegativeLineNumber() {
    // Track negative line number - should still work
    CoverageTracker.trackLineVisit(-1);
    
    Set<Integer> visitedLines = CoverageTracker.getVisitedLines();
    assertThat(visitedLines).containsExactly(-1); // Boundary value mutation
  }

  @Test
  void testTrackLineVisit_ZeroLineNumber() {
    // Track zero line number
    CoverageTracker.trackLineVisit(0);
    
    Set<Integer> visitedLines = CoverageTracker.getVisitedLines();
    assertThat(visitedLines).containsExactly(0); // Zero boundary mutation
  }

  @Test
  void testGetVisitedLines_ReturnsUnmodifiableSet() {
    // Test that returned set is unmodifiable
    CoverageTracker.trackLineVisit(100);
    Set<Integer> visitedLines = CoverageTracker.getVisitedLines();
    
    assertThatThrownBy(() -> visitedLines.add(200))
        .isInstanceOf(UnsupportedOperationException.class); // Immutability mutation
  }

  @Test
  void testReset_ClearsVisitedLines() {
    // Add some lines then reset
    CoverageTracker.trackLineVisit(1);
    CoverageTracker.trackLineVisit(2);
    CoverageTracker.trackLineVisit(3);
    
    CoverageTracker.reset();
    
    Set<Integer> visitedLines = CoverageTracker.getVisitedLines();
    assertThat(visitedLines).isEmpty(); // Clear operation mutation
  }

  @Test
  void testReset_MultipleResets() {
    // Test multiple resets don't break anything
    CoverageTracker.trackLineVisit(50);
    CoverageTracker.reset();
    CoverageTracker.reset(); // Second reset on empty set
    
    Set<Integer> visitedLines = CoverageTracker.getVisitedLines();
    assertThat(visitedLines).isEmpty(); // Idempotent operation mutation
  }

  @Test
  void testLinkedHashSetOrdering() {
    // Test that insertion order is maintained (LinkedHashSet behavior)
    CoverageTracker.trackLineVisit(30);
    CoverageTracker.trackLineVisit(10);
    CoverageTracker.trackLineVisit(20);
    
    Set<Integer> visitedLines = CoverageTracker.getVisitedLines();
    assertThat(visitedLines).containsExactly(30, 10, 20); // Order preservation mutation
  }
} 