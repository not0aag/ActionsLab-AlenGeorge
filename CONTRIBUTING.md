# Contributing

Thanks for helping improve the calculator.

## Development setup

1. Install JDK 17 or newer and Maven 3.8+.
2. Clone the repository.
3. Run `mvn -B verify`.

## Branch and pull request conventions

- Create a topic branch from `main`.
- Keep commits focused and write messages in the imperative mood.
- Open a pull request against `main`.
- Make sure CI is green: formatting, tests, coverage, SpotBugs, and the packaged JAR smoke test.

## Code style

- Java sources are formatted with Spotless (`google-java-format`).
- Run `mvn -B spotless:apply` before committing if the lint job fails.
- Public behavior changes need tests. Line coverage must stay at or above 90%.

## Reporting issues

Include the expression or command you ran, the expected result, and the actual output or stack trace.
