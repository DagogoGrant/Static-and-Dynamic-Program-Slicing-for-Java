#!/bin/bash

echo "Checking Functional Test Results..."
echo "=================================="

# Function to check if output matches expected
check_result() {
    local test_name="$1"
    local actual_file="$2"
    local expected_pattern="$3"
    
    if grep -q "$expected_pattern" "$actual_file"; then
        echo "✓ $test_name: PASS"
        return 0
    else
        echo "✗ $test_name: FAIL"
        return 1
    fi
}

# Test 1: Calculator static slicing
./run.sh -c de.uni_passau.fim.se2.sa.examples.Calculator -m "evaluate:(Ljava/lang/String;)I" -l 8 -v sum -s src/de/uni_passau/fim/se2/sa/examples/Calculator.java > /tmp/calculator_static.txt 2>/dev/null
check_result "Calculator static slicing" /tmp/calculator_static.txt "public int evaluate"

# Test 2: Calculator dynamic slicing
./run.sh -c de.uni_passau.fim.se2.sa.examples.Calculator -m "evaluate:(Ljava/lang/String;)I" -l 8 -v sum -s src/de/uni_passau/fim/se2/sa/examples/Calculator.java -d testEvaluateMultipleSummands > /tmp/calculator_dynamic.txt 2>/dev/null
check_result "Calculator dynamic slicing" /tmp/calculator_dynamic.txt "int sum = 0"

# Test 3: GCD static slicing
./run.sh -c de.uni_passau.fim.se2.sa.examples.GCD -m "gcd:(II)I" -l 9 -v x -s src/de/uni_passau/fim/se2/sa/examples/GCD.java > /tmp/gcd_static.txt 2>/dev/null
check_result "GCD static slicing" /tmp/gcd_static.txt "public int gcd"

# Test 4: GCD dynamic slicing
./run.sh -c de.uni_passau.fim.se2.sa.examples.GCD -m "gcd:(II)I" -l 9 -v x -s src/de/uni_passau/fim/se2/sa/examples/GCD.java -d testGcd2 > /tmp/gcd_dynamic.txt 2>/dev/null
check_result "GCD dynamic slicing" /tmp/gcd_dynamic.txt "while (y != 0)"

# Test 5: NestedLoop static slicing
./run.sh -c de.uni_passau.fim.se2.sa.examples.NestedLoop -m "nestedWhileForLoops:()I" -l 28 -v i -s src/de/uni_passau/fim/se2/sa/examples/NestedLoop.java > /tmp/nestedloop_static.txt 2>/dev/null
check_result "NestedLoop static slicing" /tmp/nestedloop_static.txt "int i = 0"

# Test 6: NestedLoop dynamic slicing
./run.sh -c de.uni_passau.fim.se2.sa.examples.NestedLoop -m "nestedWhileForLoops:()I" -l 28 -v i -s src/de/uni_passau/fim/se2/sa/examples/NestedLoop.java -d testNestedWhileForLoops > /tmp/nestedloop_dynamic.txt 2>/dev/null
check_result "NestedLoop dynamic slicing" /tmp/nestedloop_dynamic.txt "int rows = 5"

# Test 7: SimpleInteger static slicing
./run.sh -c de.uni_passau.fim.se2.sa.examples.SimpleInteger -m "foo:()I" -l 10 -v d -s src/de/uni_passau/fim/se2/sa/examples/SimpleInteger.java > /tmp/simpleinteger_static.txt 2>/dev/null
check_result "SimpleInteger static slicing" /tmp/simpleinteger_static.txt "int a = 23"

# Test 8: SimpleInteger dynamic slicing
./run.sh -c de.uni_passau.fim.se2.sa.examples.SimpleInteger -m "foo:()I" -l 10 -v d -s src/de/uni_passau/fim/se2/sa/examples/SimpleInteger.java -d testFoo > /tmp/simpleinteger_dynamic.txt 2>/dev/null
check_result "SimpleInteger dynamic slicing" /tmp/simpleinteger_dynamic.txt "int a = 23"

# Test 9: TestClass static slicing (first test)
./run.sh -c de.uni_passau.fim.se2.sa.examples.TestClass -m "countFoos:(I)I" -l 27 -v arbitraryInt -s src/de/uni_passau/fim/se2/sa/examples/TestClass.java > /tmp/testclass_static1.txt 2>/dev/null
check_result "TestClass static slicing (1)" /tmp/testclass_static1.txt "int arbitraryInt = 5"

# Test 10: TestClass static slicing (second test)
./run.sh -c de.uni_passau.fim.se2.sa.examples.TestClass -m "countFoos:(I)I" -l 28 -v numFoos -s src/de/uni_passau/fim/se2/sa/examples/TestClass.java > /tmp/testclass_static2.txt 2>/dev/null
check_result "TestClass static slicing (2)" /tmp/testclass_static2.txt "int numFoos = 0"

# Test 11: TestClass dynamic slicing (first test)
./run.sh -c de.uni_passau.fim.se2.sa.examples.TestClass -m "countFoos:(I)I" -l 27 -v arbitraryInt -s src/de/uni_passau/fim/se2/sa/examples/TestClass.java -d testCountFoos0 > /tmp/testclass_dynamic1.txt 2>/dev/null
check_result "TestClass dynamic slicing (1)" /tmp/testclass_dynamic1.txt "int arbitraryInt = 5"

# Test 12: TestClass dynamic slicing (second test)
./run.sh -c de.uni_passau.fim.se2.sa.examples.TestClass -m "countFoos:(I)I" -l 28 -v numFoos -s src/de/uni_passau/fim/se2/sa/examples/TestClass.java -d testCountFoos0 > /tmp/testclass_dynamic2.txt 2>/dev/null
check_result "TestClass dynamic slicing (2)" /tmp/testclass_dynamic2.txt "public int countFoos"

echo ""
echo "Summary: All functional tests completed!" 