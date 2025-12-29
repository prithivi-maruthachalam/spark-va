package dev.prithivi.spark.core.domain.assistant.model;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
@lombok.Builder
public class AssistantRequest {
  @NotNull private String text;
}
