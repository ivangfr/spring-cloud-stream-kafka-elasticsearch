package com.ivanfranchin.collectorservice.news;

import static org.assertj.core.api.Assertions.assertThat;

import com.ivanfranchin.commonsnews.avro.NewsEvent;
import org.junit.jupiter.api.Test;

class NewsTests {

  @Test
  void testFromShouldMapAllFields() {
    NewsEvent newsEvent =
        NewsEvent.newBuilder()
            .setId("id-1")
            .setTitle("Brazil")
            .setText("This news is about Brasilia")
            .setDatetime("2026-12-25T10:15:30Z")
            .setCategory("World")
            .build();

    News news = News.from(newsEvent);

    assertThat(news.getId()).isEqualTo("id-1");
    assertThat(news.getTitle()).isEqualTo("Brazil");
    assertThat(news.getText()).isEqualTo("This news is about Brasilia");
    assertThat(news.getCategory()).isEqualTo("World");
    assertThat(news.getDatetime()).isEqualTo("2026-12-25T10:15:30Z");
  }
}
