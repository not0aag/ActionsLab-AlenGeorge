package com.alengeorge.calculator;

import com.alengeorge.calculator.cli.CalculatorCli;

/** Process entry point for the packaged calculator JAR. */
public final class Main {
  private Main() {}

  public static void main(String[] args) {
    int code = new CalculatorCli().run(args, System.in, System.out, System.err);
    if (code != 0) {
      System.exit(code);
    }
  }
}
