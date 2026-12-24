# Alen George Calculator

[![CI](https://github.com/not0aag/ActionsLab-AlenGeorge/actions/workflows/ci.yml/badge.svg)](https://github.com/not0aag/ActionsLab-AlenGeorge/actions/workflows/ci.yml)
[![CodeQL](https://github.com/not0aag/ActionsLab-AlenGeorge/actions/workflows/codeql.yml/badge.svg)](https://github.com/not0aag/ActionsLab-AlenGeorge/actions/workflows/codeql.yml)
[![Release](https://img.shields.io/github/v/release/not0aag/ActionsLab-AlenGeorge?display_name=tag)](https://github.com/not0aag/ActionsLab-AlenGeorge/releases)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Java 17+](https://img.shields.io/badge/Java-17%2B-blue.svg)](https://adoptium.net/)

A Java 17+ expression calculator library, command-line interface, and real CI/CD reference. The project began as the ActionsLab exercise in [`docs/original-lab.md`](docs/original-lab.md): a tiny `Calculator` plus a GitHub Actions workflow that only printed messages and slept. This repository keeps that history and replaces the simulation with a tested library and a pipeline that actually builds, tests, and packages the code.

## Features

- Integer `add`, `subtract`, and `multiply` from the original lab, plus `divide`, `modulo`, `power`, `sqrt`, `factorial`, `abs`, `min`/`max`, and percentage
- Overflow-safe integer variants (`addExact`, `subtractExact`, `multiplyExact`) with dedicated error types
- Expression engine: precedence, parentheses, unary minus, right-associative `^`, postfix factorial, decimals, and scientific notation
- Functions (`sqrt`, `sin`, `cos`, `log`, `abs`, `min`, `max`, …) and constants (`pi`, `e`, `tau`)
- Variables, `let x = …` assignments, and `ans` for the last result
- History and memory registers (`M+`, `M-`, `MR`, `MC`, `MS`)
- One-shot CLI and interactive REPL, with `--json`, `--precision`, and `--scientific`
- Syntax errors that report 1-based column positions

## Quick start

Requirements: JDK 17+ and Maven 3.8+.

```bash
mvn -B verify
java -jar target/calculator.jar "2 + 3 * (4 - 1)"
```

Expected output:

```text
11
```

Start the REPL with no expression:

```bash
java -jar target/calculator.jar
```

## CLI usage

```bash
# One-shot evaluation
java -jar target/calculator.jar "sqrt(2) * 2"

# Machine-readable output
java -jar target/calculator.jar --json "2+2"

# Formatting
java -jar target/calculator.jar --precision 4 "1/3"
java -jar target/calculator.jar --scientific "1000"

# Interactive session
java -jar target/calculator.jar --repl
```

One-shot mode exits `0` on success, `1` on evaluation or syntax errors, and `2` on usage errors.

### REPL commands

| Command | Meaning |
|---|---|
| `help` | Show commands and expression syntax |
| `history` | List successful calculations |
| `clear` | Clear history |
| `vars` | Show variables, `ans`, and constants |
| `clear vars` | Reset user variables |
| `M+` `M-` `MR` `MC` `MS` | Memory add, subtract, recall, clear, store |
| `memory` | Show the memory register |
| `quit` | Exit |

Example session:

```text
calc> 2 + 3
5
calc> let x = ans * 4
x = 20
calc> sqrt(x) + pi
8.60506507549
calc> M+
memory = 8.60506507549
calc> history
```

## Expression grammar

```text
statement   := assignment | expression
assignment  := ["let"] identifier "=" expression
expression  := term { ("+" | "-") term }
term        := unary { ("*" | "/" | "%") unary }
unary       := ("+" | "-") unary | power
power       := postfix [ "^" unary ]          // right-associative
postfix     := primary { "!" }
primary     := number | identifier | identifier "(" [arguments] ")" | "(" expression ")"
```

Operator precedence, lowest to highest: `+ -`, `* / %`, unary `+ -`, `^`, postfix `!`.

`%` is the modulo operator. Use `percent(value, rate)` for percentages.

## Architecture

```mermaid
flowchart LR
  input[Expression string] --> tokenizer[Tokenizer]
  tokenizer --> parser[Recursive-descent parser]
  parser --> ast[AST]
  ast --> evaluator[Evaluator]
  evaluator --> session[CalculatorSession]
  session --> cli[CLI / REPL]
  session --> history[History and memory]
```

| Package | Role |
|---|---|
| `com.alengeorge.calculator` | Core arithmetic and error types |
| `com.alengeorge.calculator.expr` | Tokenizer, parser, evaluator |
| `com.alengeorge.calculator.session` | History, memory, variables |
| `com.alengeorge.calculator.cli` | One-shot CLI and REPL |
| `com.alengeorge.calculator.format` | Numeric formatting |

## CI/CD pipeline

Every push and pull request to `main` runs a real pipeline. Jobs check out the repository, install Temurin, and invoke Maven. The original lab's build → test dependency is preserved and extended:

```mermaid
flowchart LR
  lint[lint] --> build[build]
  build --> test[test matrix]
  test --> coverage[coverage]
  coverage --> analysis[static analysis]
  analysis --> smoke[package smoke]
```

| Job | What it does |
|---|---|
| `lint` | Spotless / google-java-format |
| `build` | `mvn -DskipTests package` and upload `calculator.jar` |
| `test` | `mvn verify` on Ubuntu, Windows, and macOS with Java 17 and 21 |
| `coverage` | JaCoCo report and 90% line-coverage gate |
| `static-analysis` | SpotBugs |
| `package-smoke` | Download the JAR and assert `java -jar calculator.jar "2+2"` prints `4` |

Additional workflows:

- **CodeQL** on pushes, pull requests, and a weekly schedule
- **Dependency review** on pull requests
- **Dependabot** for Maven and GitHub Actions updates
- **Release** on `v*.*.*` tags, attaching the runnable JAR plus sources and Javadoc
- **Nightly** full matrix and PIT mutation testing

Details: [`docs/ci-cd.md`](docs/ci-cd.md).

## Development commands

```bash
mvn -B spotless:apply     # format sources
mvn -B spotless:check     # lint
mvn -B test               # unit tests
mvn -B verify             # tests, JaCoCo report, 90% coverage gate
mvn -B spotbugs:check     # static analysis
mvn -B -Pnightly pitest:mutationCoverage   # optional, also run by nightly.yml
```

Coverage reports are written to `target/site/jacoco/index.html`.

## Release process

1. Update `CHANGELOG.md` and the version in `pom.xml` if needed.
2. Merge to `main` with CI green.
3. Tag and push: `git tag v1.0.0 && git push origin v1.0.0`.
4. GitHub Actions publishes a Release with `calculator.jar`, sources, and Javadoc.

A multi-stage [`Dockerfile`](Dockerfile) is included for local images:

```bash
docker build -t alengeorge-calculator .
docker run --rm alengeorge-calculator "2+2"
```

## License

MIT. See [`LICENSE`](LICENSE).

## Original lab

The first classroom version of this repository is preserved in [`docs/original-lab.md`](docs/original-lab.md).
