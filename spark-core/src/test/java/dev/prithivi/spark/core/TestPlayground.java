package dev.prithivi.spark.core;

import dev.prithivi.spark.core.adapters.output.stt.STTAdapter;
import dev.prithivi.spark.core.adapters.output.stt.clients.GoogleSttClient;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("dev")
@Slf4j
public class TestPlayground {

  private final int CHUNK_SIZE = 1000000;

  private final STTAdapter adapter;

  @Autowired
  public TestPlayground(STTAdapter adapter) {
    this.adapter = adapter;
  }

  @Test
  void runManualTest() throws IOException, InterruptedException {
    // Read audio file
    Path path =
        Path.of("/Users/prithivimaruthachalam/Projects/spark-va/spark-core/tell_me_a_joke.wav");
    byte[] audioBytes = Files.readAllBytes(path);

    GoogleSttClient sttAdapter =
        adapter.getClient(
            (transcriptionResult) -> {
              log.info("Transcription: {}", transcriptionResult);
            });

    for (int i = 0; i < audioBytes.length; i += CHUNK_SIZE) {
      int end = Math.min(i + CHUNK_SIZE, audioBytes.length);
      byte[] chunk = Arrays.copyOfRange(audioBytes, i, end);
      sttAdapter.push(chunk);
    }

    log.info("Notifying input end");
    sttAdapter.notifyInputEnd();

    log.info("Waiting for completion");
    sttAdapter.waitForCompletion(); // wait until processing is done

    log.info("Text processing completed");
  }
}
