package dev.prithivi.spark.core.adapters.input.websocket.transformer;

import dev.prithivi.spark.core.adapters.input.websocket.dto.VaRequestDto;
import dev.prithivi.spark.core.adapters.input.websocket.dto.VaResponseDto;
import dev.prithivi.spark.core.adapters.input.websocket.enums.VaResponseType;
import dev.prithivi.spark.core.domain.assistant.model.AssistantRequest;
import dev.prithivi.spark.core.domain.assistant.model.AssistantResponse;
import jakarta.validation.constraints.NotNull;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@NoArgsConstructor
public class VaWebsocketAdapterTransformer {
  public AssistantRequest transform(@NotNull VaRequestDto requestDto) {
    return AssistantRequest.builder().text(requestDto.getText()).build();
  }

  public VaResponseDto transform(AssistantResponse coreResponse) {
    return VaResponseDto.builder()
        .responseType(VaResponseType.SUCCESS) // TODO: get from coreResponse
        .message(coreResponse.getText()) // TODO: needs a better name
        .isLastChunk(coreResponse.getIsLastChunk())
        .build();
  }
}
