package dev.prithivi.spark.core.port.output.llm;

import java.util.function.BiConsumer;

public interface LLMPort {
  public String generate(String prompt);

  public void generateStream(String prompt, BiConsumer<String, Boolean> responseConsumer);
}
