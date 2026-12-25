package com.ivanfranchin.newsclient.news.dto;

import java.util.List;
import lombok.Data;

@Data
public class MyPage<T> {

  private List<T> content;
  private Integer totalElements;
  private Integer totalPages;
  private Integer size;
  private Integer numberOfElements;
  private Boolean first;
  private Boolean last;
}
