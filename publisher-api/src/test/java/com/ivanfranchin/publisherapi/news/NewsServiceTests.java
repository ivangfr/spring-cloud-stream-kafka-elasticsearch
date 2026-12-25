package com.ivanfranchin.publisherapi.news;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

import com.ivanfranchin.publisherapi.news.exception.NewsNotFoundException;
import com.ivanfranchin.publisherapi.news.model.News;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
@Import(NewsService.class)
class NewsServiceTests {

  private final Pageable pageable = PageRequest.of(0, 10);

  @Autowired private NewsService newsService;

  @MockitoBean private NewsRepository newsRepository;

  @Test
  void testValidateAndGetNewsByIdShouldReturnNews() {
    News news = createNews();
    given(newsRepository.findById("id-1")).willReturn(Optional.of(news));

    assertThat(newsService.validateAndGetNewsById("id-1")).isSameAs(news);
  }

  @Test
  void testValidateAndGetNewsByIdShouldThrowWhenNewsDoesNotExist() {
    given(newsRepository.findById("id-1")).willReturn(Optional.empty());

    assertThatThrownBy(() -> newsService.validateAndGetNewsById("id-1"))
        .isInstanceOf(NewsNotFoundException.class)
        .hasMessage("News with id 'id-1' doesn't exist");
  }

  @Test
  void testListAllNewsByPageShouldDelegateToRepository() {
    Page<News> page = new PageImpl<>(List.of(createNews()), pageable, 1);
    given(newsRepository.findAll(pageable)).willReturn(page);

    assertThat(newsService.listAllNewsByPage(pageable)).isSameAs(page);
  }

  @Test
  void testSearchShouldDelegateToRepository() {
    Page<News> page = new PageImpl<>(List.of(createNews()), pageable, 1);
    given(
            newsRepository.findByTitleOrTextOrCategoryAllIgnoreCase(
                "Brazil", "Brazil", "Brazil", pageable))
        .willReturn(page);

    assertThat(newsService.search("Brazil", pageable)).isSameAs(page);
  }

  private static News createNews() {
    News news = new News();
    news.setId("id-1");
    news.setTitle("Brazil");
    news.setText("This news is about Brasilia");
    news.setCategory("World");
    news.setDatetime("2026-12-25T10:15:30Z");
    return news;
  }
}
