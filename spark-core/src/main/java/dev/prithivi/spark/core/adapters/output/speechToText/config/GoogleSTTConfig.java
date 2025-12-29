package dev.prithivi.spark.core.adapters.output.speechToText.config;

import com.google.api.gax.core.FixedCredentialsProvider;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.speech.v1.SpeechClient;
import com.google.cloud.speech.v1.SpeechSettings;
import dev.prithivi.spark.core.configuration.GoogleCloudProperties;
import jakarta.annotation.Resource;
import java.io.IOException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ResourceLoader;

@Slf4j
@Configuration
@EnableConfigurationProperties(GoogleCloudProperties.class)
public class GoogleSTTConfig {
  @Resource ResourceLoader resourceLoader;

  @Bean
  SpeechClient speechClient(GoogleCloudProperties googleCloudProperties) {
    try {
      GoogleCredentials credentials =
          GoogleCredentials.fromStream(
              resourceLoader.getResource(googleCloudProperties.getKeyFile()).getInputStream());
      log.info("Creating Google STT SpeechClient");
      return SpeechClient.create(
          SpeechSettings.newBuilder()
              .setCredentialsProvider(FixedCredentialsProvider.create(credentials))
              .build());
    } catch (IOException e) {
      log.error("Unable to create SpeechClient", e);
      throw new RuntimeException("Unable to create SpeechClient", e);
    }
  }
}
