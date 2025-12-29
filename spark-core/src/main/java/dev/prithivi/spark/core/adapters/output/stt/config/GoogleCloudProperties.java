package dev.prithivi.spark.core.adapters.output.stt.config;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties
@Validated
@Data
public class GoogleCloudProperties {
  @Value("${google.cloud.api.key.path}")
  @NotBlank
  private String keyFile;
}
