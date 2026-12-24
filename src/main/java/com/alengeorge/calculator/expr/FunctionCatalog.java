package com.alengeorge.calculator.expr;

import com.alengeorge.calculator.Calculator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.ToDoubleFunction;

/** Built-in functions and constants available to the expression engine. */
public final class FunctionCatalog {
  private final Map<String, FunctionSpec> functions = new LinkedHashMap<>();
  private final Map<String, Double> constants = new LinkedHashMap<>();

  public FunctionCatalog(Calculator calculator) {
    registerConstants();
    registerFunctions(calculator);
  }

  public boolean isConstant(String name) {
    return constants.containsKey(normalize(name));
  }

  public boolean isFunction(String name) {
    return functions.containsKey(normalize(name));
  }

  public double constant(String name) {
    Double value = constants.get(normalize(name));
    if (value == null) {
      throw new EvaluationException("Unknown constant '" + name + "'");
    }
    return value;
  }

  public double invoke(String name, List<Double> arguments) {
    FunctionSpec spec = functions.get(normalize(name));
    if (spec == null) {
      throw new EvaluationException("Unknown function '" + name + "'");
    }
    if (arguments.size() != spec.arity()) {
      throw new EvaluationException(
          "Function '"
              + name
              + "' expects "
              + spec.arity()
              + " argument"
              + (spec.arity() == 1 ? "" : "s")
              + " but got "
              + arguments.size());
    }
    return spec.implementation().apply(arguments);
  }

  public Set<String> functionNames() {
    return Set.copyOf(functions.keySet());
  }

  public Set<String> constantNames() {
    return Set.copyOf(constants.keySet());
  }

  public Map<String, Double> constants() {
    return Map.copyOf(constants);
  }

  private void registerConstants() {
    constants.put("pi", Math.PI);
    constants.put("e", Math.E);
    constants.put("tau", Math.PI * 2.0d);
  }

  private void registerFunctions(Calculator calculator) {
    unary("sqrt", calculator::sqrt);
    unary("cbrt", calculator::cbrt);
    unary("abs", calculator::abs);
    unary("sin", calculator::sin);
    unary("cos", calculator::cos);
    unary("tan", calculator::tan);
    unary("asin", calculator::asin);
    unary("acos", calculator::acos);
    unary("atan", calculator::atan);
    unary("sinh", calculator::sinh);
    unary("cosh", calculator::cosh);
    unary("tanh", calculator::tanh);
    unary("log", calculator::log);
    unary("ln", calculator::ln);
    unary("log2", calculator::log2);
    unary("exp", calculator::exp);
    unary("floor", calculator::floor);
    unary("ceil", calculator::ceil);
    unary("round", calculator::round);
    unary("fact", calculator::factorial);
    unary("factorial", calculator::factorial);
    unary("deg", calculator::degrees);
    unary("degrees", calculator::degrees);
    unary("rad", calculator::radians);
    unary("radians", calculator::radians);
    binary("min", calculator::min);
    binary("max", calculator::max);
    binary("pow", calculator::power);
    binary("hypot", calculator::hypot);
    binary("mod", calculator::modulo);
    binary("percent", calculator::percentage);
  }

  private void unary(String name, ToDoubleFunction<Double> fn) {
    functions.put(name, new FunctionSpec(1, args -> fn.applyAsDouble(args.get(0))));
  }

  private void binary(String name, DoubleBinary fn) {
    functions.put(name, new FunctionSpec(2, args -> fn.apply(args.get(0), args.get(1))));
  }

  private static String normalize(String name) {
    return name.toLowerCase(Locale.ROOT);
  }

  @FunctionalInterface
  private interface DoubleBinary {
    double apply(double a, double b);
  }

  @FunctionalInterface
  private interface FunctionImpl {
    double apply(List<Double> arguments);
  }

  private record FunctionSpec(int arity, FunctionImpl implementation) {}
}
