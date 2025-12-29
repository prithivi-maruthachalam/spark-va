package dev.prithivi.spark.core.adapters.output.gemini.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "gemini")
@Validated
@Data
public class GeminiProperties {
  @NotBlank private String apiKey;

  @NotBlank private String model = "gemini-2.0-flash";

  // Temporarily constant properties
  @NotNull public static final Integer DEFAULT_THINKING_BUDGET = 0;
}
