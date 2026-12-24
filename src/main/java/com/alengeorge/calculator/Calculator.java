package com.alengeorge.calculator;

/**
 * Core arithmetic operations.
 *
 * <p>The original integer {@code add}, {@code subtract}, and {@code multiply} methods keep Java's
 * wrapping overflow behavior. Exact integer variants and floating-point operations report failures
 * with dedicated exception types.
 */
public final class Calculator {

  public int add(int a, int b) {
    return a + b;
  }

  public int subtract(int a, int b) {
    return a - b;
  }

  public int multiply(int a, int b) {
    return a * b;
  }

  public int addExact(int a, int b) {
    try {
      return Math.addExact(a, b);
    } catch (ArithmeticException ex) {
      throw new OverflowException("Integer overflow in addition: " + a + " + " + b, ex);
    }
  }

  public int subtractExact(int a, int b) {
    try {
      return Math.subtractExact(a, b);
    } catch (ArithmeticException ex) {
      throw new OverflowException("Integer overflow in subtraction: " + a + " - " + b, ex);
    }
  }

  public int multiplyExact(int a, int b) {
    try {
      return Math.multiplyExact(a, b);
    } catch (ArithmeticException ex) {
      throw new OverflowException("Integer overflow in multiplication: " + a + " * " + b, ex);
    }
  }

  public double add(double a, double b) {
    return finite(a + b, "addition");
  }

  public double subtract(double a, double b) {
    return finite(a - b, "subtraction");
  }

  public double multiply(double a, double b) {
    return finite(a * b, "multiplication");
  }

  public double divide(double a, double b) {
    requireFinite(a, "dividend");
    requireFinite(b, "divisor");
    if (b == 0.0d) {
      throw new DivisionByZeroException();
    }
    return finite(a / b, "division");
  }

  public double modulo(double a, double b) {
    requireFinite(a, "dividend");
    requireFinite(b, "divisor");
    if (b == 0.0d) {
      throw new DivisionByZeroException("Modulo by zero");
    }
    return finite(a % b, "modulo");
  }

  public double power(double base, double exponent) {
    requireFinite(base, "base");
    requireFinite(exponent, "exponent");
    if (base == 0.0d && exponent < 0.0d) {
      throw new DivisionByZeroException("Zero cannot be raised to a negative power");
    }
    if (base < 0.0d && exponent != Math.rint(exponent)) {
      throw new DomainException("Negative base with a non-integer exponent is undefined in reals");
    }
    return finite(Math.pow(base, exponent), "power");
  }

  public double sqrt(double value) {
    requireFinite(value, "sqrt argument");
    if (value < 0.0d) {
      throw new DomainException("Square root of a negative number is undefined in reals");
    }
    return Math.sqrt(value);
  }

  public double cbrt(double value) {
    requireFinite(value, "cbrt argument");
    return Math.cbrt(value);
  }

  public double factorial(double value) {
    requireFinite(value, "factorial argument");
    if (value < 0.0d || value != Math.rint(value)) {
      throw new DomainException("Factorial is defined for non-negative integers only");
    }
    if (value > 170.0d) {
      throw new OverflowException("Factorial overflows a double above 170");
    }
    int n = (int) value;
    double result = 1.0d;
    for (int i = 2; i <= n; i++) {
      result *= i;
    }
    return result;
  }

  public double abs(double value) {
    requireFinite(value, "abs argument");
    return Math.abs(value);
  }

  public double min(double a, double b) {
    requireFinite(a, "min argument");
    requireFinite(b, "min argument");
    return Math.min(a, b);
  }

  public double max(double a, double b) {
    requireFinite(a, "max argument");
    requireFinite(b, "max argument");
    return Math.max(a, b);
  }

  public double percentage(double value, double percent) {
    requireFinite(value, "percentage value");
    requireFinite(percent, "percentage rate");
    return finite(value * percent / 100.0d, "percentage");
  }

  public double sin(double radians) {
    requireFinite(radians, "sin argument");
    return finite(Math.sin(radians), "sin");
  }

  public double cos(double radians) {
    requireFinite(radians, "cos argument");
    return finite(Math.cos(radians), "cos");
  }

  public double tan(double radians) {
    requireFinite(radians, "tan argument");
    double cosine = Math.cos(radians);
    if (Math.abs(cosine) < 1.0e-15d) {
      throw new DomainException("Tangent is undefined at odd multiples of pi/2");
    }
    return finite(Math.tan(radians), "tan");
  }

  public double asin(double value) {
    requireUnitInterval(value, "asin");
    return Math.asin(value);
  }

  public double acos(double value) {
    requireUnitInterval(value, "acos");
    return Math.acos(value);
  }

  public double atan(double value) {
    requireFinite(value, "atan argument");
    return Math.atan(value);
  }

  public double sinh(double value) {
    requireFinite(value, "sinh argument");
    return finite(Math.sinh(value), "sinh");
  }

  public double cosh(double value) {
    requireFinite(value, "cosh argument");
    return finite(Math.cosh(value), "cosh");
  }

  public double tanh(double value) {
    requireFinite(value, "tanh argument");
    return Math.tanh(value);
  }

  public double log(double value) {
    return logarithm(value, 10.0d, "log");
  }

  public double ln(double value) {
    requirePositive(value, "ln");
    return Math.log(value);
  }

  public double log2(double value) {
    return logarithm(value, 2.0d, "log2");
  }

  public double exp(double value) {
    requireFinite(value, "exp argument");
    return finite(Math.exp(value), "exp");
  }

  public double floor(double value) {
    requireFinite(value, "floor argument");
    return Math.floor(value);
  }

  public double ceil(double value) {
    requireFinite(value, "ceil argument");
    return Math.ceil(value);
  }

  public double round(double value) {
    requireFinite(value, "round argument");
    return Math.rint(value);
  }

  public double hypot(double a, double b) {
    requireFinite(a, "hypot argument");
    requireFinite(b, "hypot argument");
    return finite(Math.hypot(a, b), "hypot");
  }

  public double degrees(double radians) {
    requireFinite(radians, "degrees argument");
    return Math.toDegrees(radians);
  }

  public double radians(double degrees) {
    requireFinite(degrees, "radians argument");
    return Math.toRadians(degrees);
  }

  private static double logarithm(double value, double base, String name) {
    requirePositive(value, name);
    return Math.log(value) / Math.log(base);
  }

  private static void requirePositive(double value, String name) {
    requireFinite(value, name + " argument");
    if (value <= 0.0d) {
      throw new DomainException(name + " is defined for positive numbers only");
    }
  }

  private static void requireUnitInterval(double value, String name) {
    requireFinite(value, name + " argument");
    if (value < -1.0d || value > 1.0d) {
      throw new DomainException(name + " is defined on the interval [-1, 1]");
    }
  }

  private static void requireFinite(double value, String label) {
    if (!Double.isFinite(value)) {
      throw new DomainException(label + " must be a finite number");
    }
  }

  private static double finite(double value, String operation) {
    if (!Double.isFinite(value)) {
      throw new OverflowException("Non-finite result from " + operation);
    }
    return value;
  }
}
