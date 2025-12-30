package dev.prithivi.spark.core.domain.assistant.services;

import dev.prithivi.spark.core.domain.assistant.model.AssistantRequest;
import dev.prithivi.spark.core.domain.assistant.model.AssistantResponse;
import dev.prithivi.spark.core.port.input.assistant.AssistantPort;
import dev.prithivi.spark.core.port.output.llm.LLMPort;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import org.springframework.stereotype.Service;

@Service
public class AssistantService implements AssistantPort {
  private final LLMPort llmPort;

  private String currentResponseBuffer = "";

  public AssistantService(LLMPort llmPort) {
    this.llmPort = llmPort;
  }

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
                  .text(getLargestSemanticallyValidChunk(responseText, isLastChunk))
                  .isStreaming(true)
                  .isLastChunk(isLastChunk)
                  .build());
        });
  }

  private String getLargestSemanticallyValidChunk(String text, boolean isLastChunk) {
    List<String> validChunks = new ArrayList<>();
    currentResponseBuffer += text;

    if (isLastChunk) {
      String chunk = new String(currentResponseBuffer);
      currentResponseBuffer = "";
      return chunk;
    }

    String[] sentences = currentResponseBuffer.split("(?<=[.!?])\\s+");
    for (int i = 0; i < sentences.length - 1; i++) {
      validChunks.add(sentences[i]);
    }

    currentResponseBuffer = sentences[sentences.length - 1];

    return String.join("", validChunks);
  }
}
