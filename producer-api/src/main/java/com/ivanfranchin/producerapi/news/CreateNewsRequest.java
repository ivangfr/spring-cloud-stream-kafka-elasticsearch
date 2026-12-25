package com.ivanfranchin.producerapi.news;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import java.util.UUID;

public record CreateNewsRequest(
    @Schema(title = "the title of the news", example = "Brazil") @NotBlank String title,
    @Schema(title = "the text of the news", example = "This news is about Brasilia") @NotBlank String text) {

  public News toDomain() {
    return new News(
        UUID.randomUUID().toString(),
        title,
        text,
        Instant.ofEpochSecond(Instant.now().getEpochSecond()).toString());
  }
}
