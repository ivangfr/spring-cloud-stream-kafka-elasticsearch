package com.ivanfranchin.producerapi.news;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import com.ivanfranchin.commonsnews.avro.NewsEvent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.stream.function.StreamBridge;
import org.springframework.context.annotation.Import;
import org.springframework.messaging.Message;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.util.MimeType;

@ExtendWith(SpringExtension.class)
@Import(NewsEventEmitter.class)
@TestPropertySource(
    properties = "spring.cloud.stream.bindings.news-out-0.content-type=application/avro")
class NewsEventEmitterTests {

  private static final String DESTINATION = "news-out-0";
  private static final MimeType CONTENT_TYPE = MimeType.valueOf("application/avro");

  @Autowired private NewsEventEmitter newsEventEmitter;

  @MockitoBean private StreamBridge streamBridge;

  @Test
  void testNewsCreatedShouldSendNewsEventWithPartitionKeyHeader() {
    News news = new News("id-1", "Brazil", "This news is about Brasilia", "2026-12-25T10:15:30Z");
    given(streamBridge.send(eq(DESTINATION), any(Message.class), eq(CONTENT_TYPE)))
        .willReturn(true);

    newsEventEmitter.newsCreated(news);

    @SuppressWarnings("unchecked")
    ArgumentCaptor<Message<NewsEvent>> messageCaptor = ArgumentCaptor.forClass(Message.class);
    then(streamBridge).should().send(eq(DESTINATION), messageCaptor.capture(), eq(CONTENT_TYPE));

    Message<NewsEvent> message = messageCaptor.getValue();
    NewsEvent newsEvent = message.getPayload();
    assertThat(newsEvent.getId().toString()).isEqualTo("id-1");
    assertThat(newsEvent.getTitle().toString()).isEqualTo("Brazil");
    assertThat(newsEvent.getText().toString()).isEqualTo("This news is about Brasilia");
    assertThat(newsEvent.getDatetime().toString()).isEqualTo("2026-12-25T10:15:30Z");
    assertThat(message.getHeaders().get("partitionKey")).isEqualTo("id-1");
  }
}
