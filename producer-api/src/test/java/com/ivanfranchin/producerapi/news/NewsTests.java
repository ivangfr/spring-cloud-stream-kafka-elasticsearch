package com.ivanfranchin.producerapi.news;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class NewsTests {

  @Test
  void testToDomainShouldMapFieldsAndGenerateIdAndDatetime() {
    CreateNewsRequest request = new CreateNewsRequest("Brazil", "This news is about Brasilia");

    News news = request.toDomain();

    assertThat(news.id()).isNotBlank();
    assertThat(UUID.fromString(news.id())).isNotNull();
    assertThat(news.title()).isEqualTo("Brazil");
    assertThat(news.text()).isEqualTo("This news is about Brasilia");
    assertThat(Instant.parse(news.datetime()))
        .isCloseTo(Instant.now(), within(Duration.ofSeconds(5)));
  }
}
