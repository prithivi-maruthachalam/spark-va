package dev.prithivi.spark.core.adapters.input.websocket.dto;

import dev.prithivi.spark.core.adapters.input.websocket.enums.VaErrorResponseCode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class VaErrorResponseDto {
  @NotNull private VaErrorResponseCode errorResponseCode;

  @NotBlank private String errorMessage;
}
