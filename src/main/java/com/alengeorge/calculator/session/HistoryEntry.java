package com.alengeorge.calculator.session;

/** One successful calculation stored in history. */
public record HistoryEntry(int index, String expression, double result, String assignedName) {
  public HistoryEntry {
    if (index < 1) {
      throw new IllegalArgumentException("index must be 1-based");
    }
    if (expression == null || expression.isBlank()) {
      throw new IllegalArgumentException("expression is required");
    }
  }
}
