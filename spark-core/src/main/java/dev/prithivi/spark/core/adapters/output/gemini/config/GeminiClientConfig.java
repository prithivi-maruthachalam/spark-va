package dev.prithivi.spark.core.adapters.output.gemini.config;

import com.google.genai.Client;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
@EnableConfigurationProperties(GeminiProperties.class)
public class GeminiClientConfig {
  @Bean
  Client geminiClient(GeminiProperties geminiProperties) {
    log.info(
        "Initializing gemini client with API KEY of length {}",
        geminiProperties.getApiKey().length());
    return Client.builder().apiKey(geminiProperties.getApiKey()).build();
  }
}
