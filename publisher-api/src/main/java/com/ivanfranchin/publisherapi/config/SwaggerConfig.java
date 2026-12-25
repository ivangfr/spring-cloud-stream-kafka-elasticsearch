package com.ivanfranchin.publisherapi.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

  @Bean
  OpenAPI customOpenAPI(@Value("${spring.application.name}") String applicationName) {
    return new OpenAPI().info(new Info().title(applicationName));
  }

  @Bean
  GroupedOpenApi customApi() {
    return GroupedOpenApi.builder().group("api").pathsToMatch("/api/**").build();
  }

  @Bean
  GroupedOpenApi actuatorApi() {
    return GroupedOpenApi.builder().group("actuator").pathsToMatch("/actuator/**").build();
  }
}
