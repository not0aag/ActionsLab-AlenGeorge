package com.alengeorge.calculator.session;

import com.alengeorge.calculator.Calculator;
import com.alengeorge.calculator.expr.Evaluator.EvaluationOutcome;
import com.alengeorge.calculator.expr.ExpressionEngine;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Stateful calculator with history, memory registers, variables, and last-answer tracking. */
public final class CalculatorSession {
  private final ExpressionEngine engine;
  private final List<HistoryEntry> history = new ArrayList<>();
  private double memory;

  public CalculatorSession() {
    this(new Calculator());
  }

  public CalculatorSession(Calculator calculator) {
    this.engine = new ExpressionEngine(calculator, new LinkedHashMap<>());
    this.engine.clearVariables();
  }

  public EvaluationOutcome evaluate(String expression) {
    EvaluationOutcome outcome = engine.evaluateStatement(expression);
    history.add(
        new HistoryEntry(
            history.size() + 1, expression.trim(), outcome.value(), outcome.assignedName()));
    return outcome;
  }

  public List<HistoryEntry> history() {
    return Collections.unmodifiableList(history);
  }

  public void clearHistory() {
    history.clear();
  }

  public Map<String, Double> variables() {
    return engine.variables();
  }

  public void clearVariables() {
    engine.clearVariables();
  }

  public double lastAnswer() {
    Double ans = engine.variables().get("ans");
    return ans == null ? 0.0d : ans;
  }

  public double memory() {
    return memory;
  }

  public double memoryAdd(double value) {
    memory += value;
    return memory;
  }

  public double memorySubtract(double value) {
    memory -= value;
    return memory;
  }

  public double memoryRecall() {
    return memory;
  }

  public void memoryClear() {
    memory = 0.0d;
  }

  public double memoryStore(double value) {
    memory = value;
    return memory;
  }
}
