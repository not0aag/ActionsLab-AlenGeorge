package com.alengeorge.calculator.cli;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class JsonOutputTest {
  @Test
  void encodesSuccessAndAssignment() {
    String json = JsonOutput.success("2+2", 4.0, "4", null);
    assertThat(json).contains("\"ok\":true").contains("\"formatted\":\"4\"");
    assertThat(JsonOutput.success("x=1", 1.0, "1", "x")).contains("\"assigned\":\"x\"");
  }

  @Test
  void encodesErrorsAndEscapesSpecialCharacters() {
    String json = JsonOutput.error("2+\"x\"", "bad\nvalue", 3);
    assertThat(json)
        .contains("\"ok\":false")
        .contains("\\\"x\\\"")
        .contains("\\n")
        .contains("\"column\":3");
    assertThat(JsonOutput.quote("a\\b\t\r")).contains("\\\\").contains("\\t").contains("\\r");
    assertThat(JsonOutput.quote("\u0001")).contains("\\u0001");
    assertThat(JsonOutput.error(null, null, null)).contains("\"expression\":\"\"");
  }
}
