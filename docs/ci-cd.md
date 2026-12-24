# CI/CD reference

This repository is a worked example of turning a simulated GitHub Actions lab into a real Java pipeline. No repository secrets are required beyond the default `GITHUB_TOKEN`.

## Workflows

| Workflow | Trigger | Purpose |
|---|---|---|
| [`ci.yml`](../.github/workflows/ci.yml) | push/PR to `main`, `workflow_dispatch` | Lint, build, test, coverage, SpotBugs, JAR smoke test |
| [`codeql.yml`](../.github/workflows/codeql.yml) | push/PR to `main`, weekly schedule | CodeQL analysis for Java |
| [`dependency-review.yml`](../.github/workflows/dependency-review.yml) | pull requests | Fail on newly introduced vulnerable dependencies when Dependency Graph is enabled |
| [`release.yml`](../.github/workflows/release.yml) | tags matching `v*.*.*` | Verify, package, and publish a GitHub Release |
| [`nightly.yml`](../.github/workflows/nightly.yml) | daily schedule, `workflow_dispatch` | Full matrix plus PIT mutation testing |

The original sleep-only workflow is archived in [original-lab.md](original-lab.md) and is no longer active.

## CI job graph

The original lab used `build` → `test` with `needs`. The upgraded pipeline keeps that ordering and adds quality gates around it:

```mermaid
flowchart LR
  lint[lint: Spotless] --> build[build: package JAR]
  build --> test[test: OS x JDK matrix]
  test --> coverage[coverage: JaCoCo]
  coverage --> analysis[static-analysis: SpotBugs]
  analysis --> smoke[package-smoke: java -jar]
```

1. **lint** runs `mvn -B spotless:check` on Ubuntu with Temurin 21.
2. **build** checks out the repo, sets up Java, restores the Maven cache, runs `mvn -B -DskipTests package`, and uploads `calculator.jar`.
3. **test** fans out across Ubuntu, Windows, and macOS with Java 17 and 21. Each cell runs `mvn -B verify` and uploads Surefire reports.
4. **coverage** regenerates the JaCoCo report, enforces the 90% line threshold already checked during `verify`, uploads the HTML report, and writes a job summary.
5. **static-analysis** runs SpotBugs and uploads the XML report.
6. **package-smoke** downloads the JAR on each OS and asserts that `java -jar calculator.jar "2+2"` prints `4`.

## Caching, artifacts, and concurrency

- `actions/setup-java` is configured with `cache: maven`, keyed by `pom.xml`.
- Build, coverage, Surefire, and SpotBugs outputs are uploaded as workflow artifacts.
- A `concurrency` group cancels superseded runs on the same ref so pull requests stay responsive.

## Permissions

Workflows start from least privilege:

```yaml
permissions:
  contents: read
```

Jobs that publish CodeQL results add `security-events: write`. The release workflow adds `contents: write` so it can create a GitHub Release. Dependency review needs `contents: read` only.

Dependency review uses GitHub Dependency Graph. If that repository setting is off, the workflow records a warning and the Maven dependency tree instead of failing the pull request. Enable **Settings → Advanced Security → Dependency Graph** to restore the official review gate.

## Matrix strategy

The test matrix is:

- OS: `ubuntu-latest`, `windows-latest`, `macos-latest`
- Java: `17`, `21` (Eclipse Temurin)

`fail-fast` is disabled so a failure on one cell still reports the others.

## Releases

Push a tag such as `v1.0.0`:

```bash
git tag v1.0.0
git push origin v1.0.0
```

`release.yml` runs `mvn -B verify`, then attaches:

- `calculator.jar` (runnable)
- `calculator-sources.jar`
- `calculator-javadoc.jar`

## Local equivalents

```bash
mvn -B spotless:check
mvn -B -DskipTests package
mvn -B verify
mvn -B spotbugs:check
java -jar target/calculator.jar "2+2"
```
