package com.ivanfranchin.categorizerservice.news;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import com.ivanfranchin.commonsnews.avro.NewsEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
@Import(NewsEventProcessor.class)
class NewsEventProcessorTests {

  @Autowired private NewsEventProcessor newsEventProcessor;

  @MockitoBean private CategoryService categoryService;

  @Test
  void testNewsFunctionShouldSetCategoryAndPartitionKeyHeader() {
    NewsEvent newsEvent =
        NewsEvent.newBuilder()
            .setId("id-1")
            .setTitle("Brazil")
            .setText("This news is about Brasilia")
            .setDatetime("2026-12-25T10:15:30Z")
            .build();
    Message<NewsEvent> message =
        MessageBuilder.withPayload(newsEvent).setHeader("partitionKey", "id-1").build();
    given(categoryService.categorize("Brazil", "This news is about Brasilia"))
        .willReturn("Science");

    Message<NewsEvent> result = newsEventProcessor.news().apply(message);

    assertThat(result.getPayload().getCategory()).isEqualTo("Science");
    assertThat(result.getHeaders().get("partitionKey")).isEqualTo("id-1");
    then(categoryService).should().categorize("Brazil", "This news is about Brasilia");
  }
}
