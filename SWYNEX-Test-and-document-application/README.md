# SWYNEX - Test and document application

## Overview
A Java 17 test project for a simulated warehouse inventory service. It tests normal movements, invalid requests, and concurrent outbound movements.

## Project files
- `src/InventoryService.java` - synchronized inventory service.
- `src/InventoryServiceTest.java` - executable test harness.
- `data/` - supplied practice data, dictionary, mock input, and original validation template.
- `validation-results.csv` - expected and observed validation results.
- `evidence/test-run.txt` - captured test output.
- `ASSUMPTIONS.md` and `WORKFLOW.md` - design decisions and reproducible workflow.

## Setup and run
Requirements: Java 17+ (JDK).

From the project root:
```bash
mkdir -p build
javac -d build src/InventoryService.java src/InventoryServiceTest.java
java -cp build InventoryServiceTest
```
On Windows Command Prompt, use `mkdir build` and the same `javac` / `java` commands.

## Results
The included run completed 4/4 tests successfully. See `validation-results.csv` and `evidence/test-run.txt`.

## Limitations
This is an in-memory, single-process demonstration. Synchronization protects concurrent calls within one service instance; it does not provide cross-process locking, durable persistence, authentication, or production deployment.
