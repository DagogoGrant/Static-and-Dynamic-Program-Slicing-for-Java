#!/bin/bash

# Script to run all functional tests and compare with expected results

echo "Running Functional Tests..."
echo "=========================="

# Test 1: Calculator static slicing
echo "Test 1: Calculator static slicing"
./run.sh -c de.uni_passau.fim.se2.sa.examples.Calculator -m "evaluate:(Ljava/lang/String;)I" -l 8 -v sum -s src/de/uni_passau/fim/se2/sa/examples/Calculator.java > /tmp/calculator_static.txt
echo "Expected:"
grep -A 10 "Result:" expected-results/Calculator.txt | head -11
echo "Actual:"
cat /tmp/calculator_static.txt
echo ""

# Test 2: Calculator dynamic slicing
echo "Test 2: Calculator dynamic slicing"
./run.sh -c de.uni_passau.fim.se2.sa.examples.Calculator -m "evaluate:(Ljava/lang/String;)I" -l 8 -v sum -s src/de/uni_passau/fim/se2/sa/examples/Calculator.java -d testEvaluateMultipleSummands > /tmp/calculator_dynamic.txt
echo "Expected:"
grep -A 5 "testEvaluateMultipleSummands" expected-results/Calculator.txt | tail -5
echo "Actual:"
cat /tmp/calculator_dynamic.txt
echo ""

# Test 3: GCD static slicing
echo "Test 3: GCD static slicing"
./run.sh -c de.uni_passau.fim.se2.sa.examples.GCD -m "gcd:(II)I" -l 9 -v x -s src/de/uni_passau/fim/se2/sa/examples/GCD.java > /tmp/gcd_static.txt
echo "Expected:"
grep -A 10 "Result:" expected-results/GCD.txt | head -11
echo "Actual:"
cat /tmp/gcd_static.txt
echo ""

# Test 4: GCD dynamic slicing
echo "Test 4: GCD dynamic slicing"
./run.sh -c de.uni_passau.fim.se2.sa.examples.GCD -m "gcd:(II)I" -l 9 -v x -s src/de/uni_passau/fim/se2/sa/examples/GCD.java -d testGcd2 > /tmp/gcd_dynamic.txt
echo "Expected:"
grep -A 5 "testGcd2" expected-results/GCD.txt | tail -5
echo "Actual:"
cat /tmp/gcd_dynamic.txt
echo ""

# Test 5: NestedLoop static slicing
echo "Test 5: NestedLoop static slicing"
./run.sh -c de.uni_passau.fim.se2.sa.examples.NestedLoop -m "nestedWhileForLoops:()I" -l 28 -v i -s src/de/uni_passau/fim/se2/sa/examples/NestedLoop.java > /tmp/nestedloop_static.txt
echo "Expected:"
grep -A 10 "Result:" expected-results/NestedLoop.txt | head -11
echo "Actual:"
cat /tmp/nestedloop_static.txt
echo ""

# Test 6: NestedLoop dynamic slicing
echo "Test 6: NestedLoop dynamic slicing"
./run.sh -c de.uni_passau.fim.se2.sa.examples.NestedLoop -m "nestedWhileForLoops:()I" -l 28 -v i -s src/de/uni_passau/fim/se2/sa/examples/NestedLoop.java -d testNestedWhileForLoops > /tmp/nestedloop_dynamic.txt
echo "Expected:"
grep -A 5 "testNestedWhileForLoops" expected-results/NestedLoop.txt | tail -5
echo "Actual:"
cat /tmp/nestedloop_dynamic.txt
echo ""

# Test 7: SimpleInteger static slicing
echo "Test 7: SimpleInteger static slicing"
./run.sh -c de.uni_passau.fim.se2.sa.examples.SimpleInteger -m "foo:()I" -l 10 -v d -s src/de/uni_passau/fim/se2/sa/examples/SimpleInteger.java > /tmp/simpleinteger_static.txt
echo "Expected:"
grep -A 10 "Result:" expected-results/SimpleInteger.txt | head -11
echo "Actual:"
cat /tmp/simpleinteger_static.txt
echo ""

# Test 8: SimpleInteger dynamic slicing
echo "Test 8: SimpleInteger dynamic slicing"
./run.sh -c de.uni_passau.fim.se2.sa.examples.SimpleInteger -m "foo:()I" -l 10 -v d -s src/de/uni_passau/fim/se2/sa/examples/SimpleInteger.java -d testFoo > /tmp/simpleinteger_dynamic.txt
echo "Expected:"
grep -A 5 "testFoo" expected-results/SimpleInteger.txt | tail -5
echo "Actual:"
cat /tmp/simpleinteger_dynamic.txt
echo ""

# Test 9: TestClass static slicing
echo "Test 9: TestClass static slicing"
./run.sh -c de.uni_passau.fim.se2.sa.examples.TestClass -m "countFoos:(I)I" -l 27 -v arbitraryInt -s src/de/uni_passau/fim/se2/sa/examples/TestClass.java > /tmp/testclass_static1.txt
echo "Expected:"
grep -A 10 "Result:" expected-results/TestClass.txt | head -11
echo "Actual:"
cat /tmp/testclass_static1.txt
echo ""

# Test 10: TestClass static slicing (second test)
echo "Test 10: TestClass static slicing (second test)"
./run.sh -c de.uni_passau.fim.se2.sa.examples.TestClass -m "countFoos:(I)I" -l 28 -v numFoos -s src/de/uni_passau/fim/se2/sa/examples/TestClass.java > /tmp/testclass_static2.txt
echo "Expected:"
grep -A 10 "numFoos" expected-results/TestClass.txt | head -11
echo "Actual:"
cat /tmp/testclass_static2.txt
echo ""

# Test 11: TestClass dynamic slicing
echo "Test 11: TestClass dynamic slicing"
./run.sh -c de.uni_passau.fim.se2.sa.examples.TestClass -m "countFoos:(I)I" -l 27 -v arbitraryInt -s src/de/uni_passau/fim/se2/sa/examples/TestClass.java -d testCountFoos0 > /tmp/testclass_dynamic1.txt
echo "Expected:"
grep -A 5 "testCountFoos0" expected-results/TestClass.txt | tail -5
echo "Actual:"
cat /tmp/testclass_dynamic1.txt
echo ""

# Test 12: TestClass dynamic slicing (second test)
echo "Test 12: TestClass dynamic slicing (second test)"
./run.sh -c de.uni_passau.fim.se2.sa.examples.TestClass -m "countFoos:(I)I" -l 28 -v numFoos -s src/de/uni_passau/fim/se2/sa/examples/TestClass.java -d testCountFoos0 > /tmp/testclass_dynamic2.txt
echo "Expected:"
grep -A 5 "numFoos.*testCountFoos0" expected-results/TestClass.txt | tail -5
echo "Actual:"
cat /tmp/testclass_dynamic2.txt
echo ""

echo "Functional tests completed!" 