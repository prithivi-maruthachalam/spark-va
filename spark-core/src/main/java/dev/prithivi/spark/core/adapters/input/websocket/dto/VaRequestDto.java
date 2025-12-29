package dev.prithivi.spark.core.adapters.input.websocket.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class VaRequestDto {
  @NotNull private String text;
}
