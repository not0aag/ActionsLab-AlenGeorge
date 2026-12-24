# Changelog

All notable changes to this project are documented in this file.

## [1.0.0] - 2026-12-24

### Added
- Maven build for Java 17+ with an executable shaded JAR.
- Expression engine with precedence, parentheses, unary minus, factorial, functions, constants, and variables.
- Calculator session with history, memory registers (`M+`, `M-`, `MR`, `MC`, `MS`), and `ans`.
- CLI one-shot mode and interactive REPL, including `--json`, `--precision`, and `--scientific`.
- JUnit 5, AssertJ, jqwik, JaCoCo, Spotless, and SpotBugs quality gates.
- Real GitHub Actions CI/CD: lint, build, multi-OS/multi-JDK tests, coverage, static analysis, package smoke tests, CodeQL, Dependabot, and tagged releases.

### Preserved
- Original integer `add`, `subtract`, and `multiply` behavior from the ActionsLab exercise.
- Original lab workflow and source, archived in `docs/original-lab.md`.
