package com.ivanfranchin.collectorservice.news;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.mock;

import com.ivanfranchin.commonsnews.avro.NewsEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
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

  @MockitoBean private NewsRepository newsRepository;

  @Test
  void testNewsFunctionShouldSaveNewsAndReturnMessage() {
    NewsEvent newsEvent =
        NewsEvent.newBuilder()
            .setId("id-1")
            .setTitle("Brazil")
            .setText("This news is about Brasilia")
            .setDatetime("2026-12-25T10:15:30Z")
            .setCategory("World")
            .build();
    Message<NewsEvent> message =
        MessageBuilder.withPayload(newsEvent).setHeader("partitionKey", "id-1").build();
    given(newsRepository.save(any(News.class))).willReturn(mock(News.class));

    Message<NewsEvent> result = newsEventProcessor.news().apply(message);

    assertThat(result.getPayload()).isSameAs(newsEvent);
    assertThat(result.getHeaders().get("partitionKey")).isEqualTo("id-1");
    ArgumentCaptor<News> newsCaptor = ArgumentCaptor.forClass(News.class);
    then(newsRepository).should().save(newsCaptor.capture());
    News saved = newsCaptor.getValue();
    assertThat(saved.getId()).isEqualTo("id-1");
    assertThat(saved.getTitle()).isEqualTo("Brazil");
    assertThat(saved.getText()).isEqualTo("This news is about Brasilia");
    assertThat(saved.getCategory()).isEqualTo("World");
    assertThat(saved.getDatetime()).isEqualTo("2026-12-25T10:15:30Z");
  }
}
