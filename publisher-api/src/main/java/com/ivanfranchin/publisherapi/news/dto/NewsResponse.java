package com.ivanfranchin.publisherapi.news.dto;

import com.ivanfranchin.publisherapi.news.model.News;

public record NewsResponse(String id, String title, String text, String category, String datetime) {

  public static NewsResponse from(News news) {
    return new NewsResponse(
        news.getId(), news.getTitle(), news.getText(), news.getCategory(), news.getDatetime());
  }
}
