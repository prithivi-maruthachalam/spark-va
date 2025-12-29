package dev.prithivi.spark.core.domain.assistant.model;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AssistantResponse {
  @NotNull private String text;

  @NotNull private Boolean isStreaming;

  @NotNull private Boolean isLastChunk;
}
