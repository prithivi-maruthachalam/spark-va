package dev.prithivi.spark.core.port.input.assistant;

import dev.prithivi.spark.core.domain.assistant.model.AssistantRequest;
import dev.prithivi.spark.core.domain.assistant.model.AssistantResponse;
import java.util.function.Consumer;

public interface AssistantPort {
  public void streamResponse(
      AssistantRequest coreRequestDto, Consumer<AssistantResponse> responseConsumer);
}
