package com.ivanfranchin.newsclient.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.Date;
import org.junit.jupiter.api.Test;

class DateTimeUtilTests {

  @Test
  void testFromStringToDateShouldParseUtcDateTime() {
    Date date = DateTimeUtil.fromStringToDate("2026-12-25T10:15:30Z");

    assertThat(date).isEqualTo(Date.from(Instant.parse("2026-12-25T10:15:30Z")));
  }

  @Test
  void testFromStringToDateShouldThrowWhenNull() {
    assertThatThrownBy(() -> DateTimeUtil.fromStringToDate(null))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Input string cannot be null or empty");
  }

  @Test
  void testFromStringToDateShouldThrowWhenEmpty() {
    assertThatThrownBy(() -> DateTimeUtil.fromStringToDate(""))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Input string cannot be null or empty");
  }

  @Test
  void testFromStringToDateShouldThrowWhenInvalidFormat() {
    assertThatThrownBy(() -> DateTimeUtil.fromStringToDate("2026/12/25 10:15:30"))
        .isInstanceOf(java.time.format.DateTimeParseException.class);
  }
}
