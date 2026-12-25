package com.ivanfranchin.newsclient.news.dto;

import com.ivanfranchin.commonsnews.avro.NewsEvent;
import com.ivanfranchin.newsclient.util.DateTimeUtil;
import java.util.Date;

public record News(String id, String title, String text, Date datetime, String category) {

  public static News from(NewsEvent newsEvent) {
    return new News(
        newsEvent.getId().toString(),
        newsEvent.getTitle().toString(),
        newsEvent.getText().toString(),
        DateTimeUtil.fromStringToDate(newsEvent.getDatetime().toString()),
        newsEvent.getCategory().toString());
  }
}
