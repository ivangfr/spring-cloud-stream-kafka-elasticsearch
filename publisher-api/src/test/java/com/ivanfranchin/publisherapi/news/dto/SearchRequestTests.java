package com.ivanfranchin.publisherapi.news.dto;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.Set;
import org.junit.jupiter.api.Test;

class SearchRequestTests {

  private static final Validator VALIDATOR =
      Validation.buildDefaultValidatorFactory().getValidator();

  @Test
  void testValidRequestShouldHaveNoViolations() {
    SearchRequest request = new SearchRequest("Brazil");

    Set<ConstraintViolation<SearchRequest>> violations = VALIDATOR.validate(request);

    assertThat(violations).isEmpty();
  }

  @Test
  void testBlankTextShouldHaveViolation() {
    SearchRequest request = new SearchRequest(" ");

    Set<ConstraintViolation<SearchRequest>> violations = VALIDATOR.validate(request);

    assertThat(violations).hasSize(1);
    assertThat(violations)
        .element(0)
        .satisfies(v -> assertThat(v.getPropertyPath().toString()).isEqualTo("text"));
  }
}
