package dev.prithivi.spark.core.adapters.output.speechToText;

import com.google.cloud.speech.v1.SpeechClient;
import dev.prithivi.spark.core.adapters.output.speechToText.helpers.GoogleSttStreamingHelper;
import java.util.Objects;
import java.util.function.Consumer;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class STTAdapter {
  private final SpeechClient googleSpeechGRPCClient;

  private GoogleSttStreamingHelper sttHelper;

  @Setter private Consumer<String> transcriptionConsumer = null;

  public void init(Consumer<String> transcriptionConsumer) {
    this.transcriptionConsumer = transcriptionConsumer;
    sttHelper = new GoogleSttStreamingHelper(googleSpeechGRPCClient, transcriptionConsumer);
  }

  public void pushAudio(byte[] audioBytes) {
    Objects.requireNonNull(transcriptionConsumer, "STTAdapter not initialized");

    if (sttHelper.isStreamActive()) {
      sttHelper.pushAudio(audioBytes);
    } else {
      sttHelper.close();
      sttHelper = new GoogleSttStreamingHelper(googleSpeechGRPCClient, transcriptionConsumer);
      sttHelper.pushAudio(audioBytes);
    }
  }
}
