package com.ivanfranchin.newsclient.news;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.BDDMockito.willReturn;

import com.ivanfranchin.newsclient.news.client.PublisherApiClient;
import com.ivanfranchin.newsclient.news.dto.MyPage;
import com.ivanfranchin.newsclient.news.dto.News;
import com.ivanfranchin.newsclient.news.dto.SearchRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;

@ExtendWith(SpringExtension.class)
@Import(NewsController.class)
class NewsControllerTests {

  @Autowired private NewsController newsController;

  @MockitoBean private PublisherApiClient publisherApiClient;

  @Test
  void testGetNewsShouldListNewsAndAddSearchRequestToModel() {
    Model model = new ConcurrentModel();
    MyPage<News> page = new MyPage<>();
    given(publisherApiClient.listNewsByPage(null, null, "datetime,desc")).willReturn(page);

    String view = newsController.getNews(null, null, "datetime,desc", model);

    assertThat(view).isEqualTo("news");
    assertThat(model.getAttribute("searchRequest")).isEqualTo(new SearchRequest());
    assertThat(model.getAttribute("newsList")).isSameAs(page);
  }

  @Test
  void testSearchNewsWithBlankTextShouldListNews() {
    Model model = new ConcurrentModel();
    SearchRequest searchRequest = new SearchRequest();
    searchRequest.setText(" ");
    MyPage<News> page = new MyPage<>();
    willReturn(page).given(publisherApiClient).listNewsByPage(null, null, "datetime,desc");

    String view = newsController.searchNews(null, null, "datetime,desc", searchRequest, model);

    assertThat(view).isEqualTo("news");
    assertThat(model.getAttribute("newsList")).isSameAs(page);
    then(publisherApiClient).should().listNewsByPage(null, null, "datetime,desc");
    then(publisherApiClient).shouldHaveNoMoreInteractions();
  }

  @Test
  void testSearchNewsWithTextShouldSearchNews() {
    Model model = new ConcurrentModel();
    SearchRequest searchRequest = new SearchRequest();
    searchRequest.setText("Brazil");
    MyPage<News> page = new MyPage<>();
    willReturn(page)
        .given(publisherApiClient)
        .searchNewsByPage(searchRequest, null, null, "datetime,desc");

    String view = newsController.searchNews(null, null, "datetime,desc", searchRequest, model);

    assertThat(view).isEqualTo("news");
    assertThat(model.getAttribute("newsList")).isSameAs(page);
    then(publisherApiClient)
        .should()
        .searchNewsByPage(eq(searchRequest), eq(null), eq(null), eq("datetime,desc"));
    then(publisherApiClient).shouldHaveNoMoreInteractions();
  }
}
