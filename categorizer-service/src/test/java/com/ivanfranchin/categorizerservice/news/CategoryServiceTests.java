package com.ivanfranchin.categorizerservice.news;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import org.junit.jupiter.api.Test;

class CategoryServiceTests {

  private static final Set<String> CATEGORIES =
      Set.of("Sport", "World", "Science", "Entertainment", "Health");

  private final CategoryService categoryService = new CategoryService();

  @Test
  void testCategorizeShouldReturnOneOfTheAllowedCategories() {
    for (int i = 0; i < 100; i++) {
      assertThat(categoryService.categorize("title", "text")).isIn(CATEGORIES);
    }
  }
}
