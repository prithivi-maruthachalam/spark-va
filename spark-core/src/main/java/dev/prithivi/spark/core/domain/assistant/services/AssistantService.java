package dev.prithivi.spark.core.domain.assistant.services;

import dev.prithivi.spark.core.domain.assistant.model.AssistantRequest;
import dev.prithivi.spark.core.domain.assistant.model.AssistantResponse;
import dev.prithivi.spark.core.port.input.assistant.AssistantPort;
import dev.prithivi.spark.core.port.output.llm.LLMPort;
import java.util.function.Consumer;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class AssistantService implements AssistantPort {
  private final LLMPort llmPort;

  public AssistantResponse generateResponse(AssistantRequest coreRequestDto) {
    return AssistantResponse.builder()
        .text(llmPort.generate(coreRequestDto.getText()))
        .isStreaming(false)
        .isLastChunk(true)
        .build();
  }

  @Override
  public void streamResponse(
      AssistantRequest coreRequestDto, Consumer<AssistantResponse> responseConsumer) {
    llmPort.generateStream(
        coreRequestDto.getText(),
        (responseText, isLastChunk) -> {
          responseConsumer.accept(
              AssistantResponse.builder()
                  .text(responseText)
                  .isStreaming(true)
                  .isLastChunk(isLastChunk)
                  .build());
        });
  }
}
