package dev.prithivi.spark.core.adapters.input.websocket.dto;

import dev.prithivi.spark.core.adapters.input.websocket.enums.VaResponseType;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class VaResponseDto {
  @NotNull private VaResponseType responseType;

  private String message;

  private Boolean isLastChunk;

  @Builder.Default @NotNull private Instant timestamp = Instant.now();

  private VaErrorResponseDto errorResponseDto;
}
