package com.alengeorge.calculator.session;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CalculatorSessionTest {
  private CalculatorSession session;

  @BeforeEach
  void setUp() {
    session = new CalculatorSession();
  }

  @Test
  void recordsHistoryAndLastAnswer() {
    session.evaluate("2 + 2");
    session.evaluate("let x = ans * 3");
    assertThat(session.lastAnswer()).isEqualTo(12.0);
    assertThat(session.history()).hasSize(2);
    assertThat(session.history().get(0).expression()).isEqualTo("2 + 2");
    assertThat(session.history().get(1).assignedName()).isEqualTo("x");
    assertThat(session.variables()).containsEntry("x", 12.0);
  }

  @Test
  void clearsHistoryAndVariablesIndependently() {
    session.evaluate("let x = 4");
    session.clearHistory();
    assertThat(session.history()).isEmpty();
    assertThat(session.variables()).containsEntry("x", 4.0);
    session.clearVariables();
    assertThat(session.variables()).containsOnlyKeys("ans");
    assertThat(session.lastAnswer()).isEqualTo(0.0);
  }

  @Test
  void memoryRegisterSupportsStandardOperations() {
    session.evaluate("10");
    assertThat(session.memoryAdd(session.lastAnswer())).isEqualTo(10.0);
    session.evaluate("3");
    assertThat(session.memorySubtract(session.lastAnswer())).isEqualTo(7.0);
    assertThat(session.memoryRecall()).isEqualTo(7.0);
    assertThat(session.memoryStore(42.0)).isEqualTo(42.0);
    session.memoryClear();
    assertThat(session.memory()).isEqualTo(0.0);
  }

  @Test
  void historyEntryValidatesInputs() {
    assertThatThrownBy(() -> new HistoryEntry(0, "1+1", 2.0, null))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> new HistoryEntry(1, " ", 2.0, null))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
