# CS2001 Term Project #34: Sokoban

Desktop puzzle game in Java (JDK 25 Temurin) with a Swing GUI, modular architecture (`model`, `logic`, `io`, `gui`), Command-based undo, and pluggable deadlock detection.

## Team
- Student 1: SHUGYLA SULEIMEN (`240201323`) — Core Model & Logic, Command execution, deadlock detectors, automated tests
- Student 2: AMIN KOSIMOV (`240201321`) — Level I/O & validation, levels 1–6, Makefile build setup, Swing GUI

## Requirements & Build
- JDK: Temurin JDK 25 (`javac`, `java`)
- Dependencies: Java standard library only (no external JARs, database, or web service)

Clean build and automated test suites:
```bash
make clean && make all && make test