package com.ivanfranchin.producerapi.news;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.Set;
import org.junit.jupiter.api.Test;

class CreateNewsRequestTests {

  private static final Validator VALIDATOR =
      Validation.buildDefaultValidatorFactory().getValidator();

  @Test
  void testValidRequestShouldHaveNoViolations() {
    CreateNewsRequest request = new CreateNewsRequest("Brazil", "This news is about Brasilia");

    Set<ConstraintViolation<CreateNewsRequest>> violations = VALIDATOR.validate(request);

    assertThat(violations).isEmpty();
  }

  @Test
  void testBlankTitleShouldHaveViolation() {
    CreateNewsRequest request = new CreateNewsRequest(" ", "This news is about Brasilia");

    Set<ConstraintViolation<CreateNewsRequest>> violations = VALIDATOR.validate(request);

    assertThat(violations).hasSize(1);
    assertThat(violations)
        .element(0)
        .satisfies(v -> assertThat(v.getPropertyPath().toString()).isEqualTo("title"));
  }

  @Test
  void testNullTextShouldHaveViolation() {
    CreateNewsRequest request = new CreateNewsRequest("Brazil", null);

    Set<ConstraintViolation<CreateNewsRequest>> violations = VALIDATOR.validate(request);

    assertThat(violations).hasSize(1);
    assertThat(violations)
        .element(0)
        .satisfies(v -> assertThat(v.getPropertyPath().toString()).isEqualTo("text"));
  }
}
