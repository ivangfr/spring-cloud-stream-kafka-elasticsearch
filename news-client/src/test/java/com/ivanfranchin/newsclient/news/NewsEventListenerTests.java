package com.ivanfranchin.newsclient.news;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.then;

import com.ivanfranchin.commonsnews.avro.NewsEvent;
import com.ivanfranchin.newsclient.news.dto.News;
import java.time.Instant;
import java.util.Date;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.messaging.Message;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
@Import(NewsEventListener.class)
class NewsEventListenerTests {

  @Autowired private NewsEventListener newsEventListener;

  @MockitoBean private SimpMessagingTemplate simpMessagingTemplate;

  @Test
  void testNewsConsumerShouldSendConvertedNewsToTopic() {
    NewsEvent newsEvent =
        NewsEvent.newBuilder()
            .setId("id-1")
            .setTitle("Brazil")
            .setText("This news is about Brasilia")
            .setDatetime("2026-12-25T10:15:30Z")
            .setCategory("World")
            .build();
    Message<NewsEvent> message = MessageBuilder.withPayload(newsEvent).build();

    newsEventListener.news().accept(message);

    @SuppressWarnings("unchecked")
    ArgumentCaptor<News> newsCaptor = ArgumentCaptor.forClass(News.class);
    then(simpMessagingTemplate).should().convertAndSend(eq("/topic/news"), newsCaptor.capture());

    News news = newsCaptor.getValue();
    assertThat(news.id()).isEqualTo("id-1");
    assertThat(news.title()).isEqualTo("Brazil");
    assertThat(news.text()).isEqualTo("This news is about Brasilia");
    assertThat(news.datetime()).isEqualTo(Date.from(Instant.parse("2026-12-25T10:15:30Z")));
    assertThat(news.category()).isEqualTo("World");
  }
}
