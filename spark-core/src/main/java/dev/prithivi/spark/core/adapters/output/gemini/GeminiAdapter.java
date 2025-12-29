package dev.prithivi.spark.core.adapters.output.gemini;

import com.google.genai.Client;
import com.google.genai.ResponseStream;
import com.google.genai.types.FinishReason;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.ThinkingConfig;
import dev.prithivi.spark.core.adapters.output.gemini.config.GeminiProperties;
import dev.prithivi.spark.core.port.output.llm.LLMPort;
import java.util.function.BiConsumer;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@AllArgsConstructor
public class GeminiAdapter implements LLMPort {
  private final Client geminiClient;

  private final GeminiProperties geminiProperties;

  private final GenerateContentConfig generateContentConfig =
      GenerateContentConfig.builder()
          .thinkingConfig(
              ThinkingConfig.builder()
                  .thinkingBudget(GeminiProperties.DEFAULT_THINKING_BUDGET)
                  .build())
          .build();

  @Override
  public String generate(String prompt) {
    // TODO: Error handling
    return geminiClient
        .models
        .generateContent(geminiProperties.getModel(), prompt, generateContentConfig)
        .text();
  }

  @Override
  public void generateStream(String prompt, BiConsumer<String, Boolean> responseConsumer) {
    // TODO: Better error handling
    try (ResponseStream<GenerateContentResponse> contentStream =
        geminiClient.models.generateContentStream(
            geminiProperties.getModel(), prompt, generateContentConfig)) {
      contentStream.forEach(
          response -> {
            responseConsumer.accept(response.text(), hasStreamEnded(response.finishReason()));
          });
    } catch (Exception e) {
      throw e;
    }
  }

  private boolean hasStreamEnded(FinishReason finishReason) {
    return !finishReason.knownEnum().equals(FinishReason.Known.FINISH_REASON_UNSPECIFIED);
  }
}
