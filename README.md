# Static and Dynamic Program Slicing for Java

This project implements a program slicer for Java bytecode, supporting both **Static Slicing** and **Dynamic Slicing**. It uses the [ASM](https://asm.ow2.io/) library for bytecode manipulation and [jgrapht](https://jgrapht.org/) for graph-based analysis.

## Features

- **Static Slicing**: Computes a backward slice based on the Program Dependence Graph (PDG), which includes:
    - **Control Dependence Graph (CDG)**: Captures control flow dependencies.
    - **Data Dependence Graph (DDG)**: Captures def-use relationships for local variables and fields.
- **Dynamic Slicing**: Refines the static slice by considering only the instructions executed during a specific test case run. This uses a **Java Agent** to collect coverage data.
- **Flexible Output**:
    - **Bytecode level**: Displays the instructions in the slice.
    - **Source level**: Can map the slice back to original Java source code (if provided).
    - **XML output**: Formatted for automated evaluation.

---

## Installation

### Prerequisites
- **Java 21** or later
- **Maven**

### Build
To build the project and create the executable JAR:
```bash
mvn package
```
The resulting JAR will be located at `target/slicer.jar`.

---

## Usage

You can use the provided `run.sh` script for convenience, or run the JAR directly.

### Parameters
- `-c`, `--class`: The fully qualified name of the class to slice (e.g., `de.uni_passau.fim.se2.sa.examples.Calculator`).
- `-m`, `--method`: The method signature in `<name>:<descriptor>` format (e.g., `"evaluate:(Ljava/lang/String;)I"`). **Note: Quotes are required.**
- `-v`, `--variablename`: The name of the variable to use as the slicing criterion.
- `-l`, `--linenumber`: The line number of the slicing criterion.
- `-s`, `--sourcefile`: (Optional) Path to the `.java` source file for source-level slice extraction.
- `-d`, `--dynamic`: (Optional) Name of a JUnit 5 test method to execute for dynamic slicing.
- `-x`, `--xmlfile`: (Optional) Output the result in XML format.
- `-t`, `--targetfile`: (Optional) Path to save the slice result.

---

## Examples

### 1. Static Slicing (Source Level)
To compute a static slice for the variable `sum` at line 8 in the `Calculator.evaluate` method:
```bash
./run.sh -c de.uni_passau.fim.se2.sa.examples.Calculator \
         -m "evaluate:(Ljava/lang/String;)I" \
         -l 8 -v sum \
         -s src/de/uni_passau/fim/se2/sa/examples/Calculator.java
```

### 2. Dynamic Slicing (Source Level)
To compute a dynamic slice for the same criterion, executing the test `testEvaluateMultipleSummands`:
```bash
./run.sh -c de.uni_passau.fim.se2.sa.examples.Calculator \
         -m "evaluate:(Ljava/lang/String;)I" \
         -l 8 -v sum \
         -d testEvaluateMultipleSummands \
         -s src/de/uni_passau/fim/se2/sa/examples/Calculator.java
```

---

## Project Structure

- `src/`: Core logic for slicing and analysis.
    - `agent/`: Java Agent for instrumentation and coverage tracking.
    - `cfg/`: Control Flow Graph (CFG) construction.
    - `graph/`: Implementation of CDG, DDG, and PDG.
    - `instrumentation/`: Bytecode instrumentation tools.
    - `output/`: Tools for extracting and formatting slices.
- `test/`: Project unit tests and benchmark examples.
- `expected-results/`: Reference slices for functional testing.

## Dependencies

- **ASM**: Bytecode manipulation.
- **JGraphT**: Graph data structures and algorithms.
- **Picocli**: Command-line argument parsing.
- **JUnit 5**: Testing framework.
- **Guava**: Utility library.
