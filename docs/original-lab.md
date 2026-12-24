# Original ActionsLab exercise

This document preserves the first version of `not0aag/ActionsLab-AlenGeorge` so the original GitHub Actions lab remains visible after the repository was upgraded into a real calculator and CI/CD reference.

The original project was a two-commit teaching exercise by Alen George:

1. `b152cb9` — Initial setup with Calculator and workflow
2. `72f7089` — Added multiply method

There was no build tool, no tests, no README, and no JDK setup. The workflow printed messages and slept to *simulate* compilation and testing.

## Original `src/Calculator.java`

```java
public class Calculator {
    
    public int add(int a, int b) {
        return a + b;
    }
    
    public int subtract(int a, int b) {
        return a - b;
    }
    
    public int multiply(int a, int b) {
        return a * b;
    }
    
    public static void main(String[] args) {
        Calculator calc = new Calculator();
        System.out.println("5 + 3 = " + calc.add(5, 3));
        System.out.println("5 - 3 = " + calc.subtract(5, 3));
        System.out.println("5 * 3 = " + calc.multiply(5, 3));
    }
}
```

The upgraded library keeps those three integer methods, including their wrapping overflow behavior, on `com.alengeorge.calculator.Calculator`.

## Original `.github/workflows/build-pipeline.yml`

```yaml
name: Build and Test Pipeline - Alen George
on:
  push:
    branches:
      - main
jobs:
  build:
    name: Build Job
    runs-on: ubuntu-latest
    steps:
      - name: Print build start
        run: echo "Starting build process..."
      - name: Simulate compilation
        run: sleep 3
      - name: Print build success
        run: echo "Build completed successfully"
      - name: Print builder name
        run: echo "Built by Alen George"
  test:
    needs: build
    name: Test Job
    runs-on: ubuntu-latest
    steps:
      - name: Print test start
        run: echo "Running automated tests..."
      - name: Simulate tests
        run: sleep 2
      - name: Show date and time
        run: date
      - name: Print test success
        run: echo "All tests passed for Alen George"
```

The original lab idea — a **build** job followed by a **test** job that declares `needs: build` — is still visible in [`.github/workflows/ci.yml`](../.github/workflows/ci.yml). The sleep steps are gone: every job now checks out the repository, sets up Java, and runs Maven for real.

See [ci-cd.md](ci-cd.md) for the modern pipeline.
