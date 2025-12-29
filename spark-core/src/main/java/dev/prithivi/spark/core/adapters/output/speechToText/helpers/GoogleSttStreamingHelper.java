package dev.prithivi.spark.core.adapters.output.speechToText.helpers;

import com.google.api.gax.rpc.ClientStream;
import com.google.api.gax.rpc.ResponseObserver;
import com.google.api.gax.rpc.StreamController;
import com.google.cloud.speech.v1.SpeechClient;
import com.google.cloud.speech.v1.StreamingRecognizeRequest;
import com.google.cloud.speech.v1.StreamingRecognizeResponse;
import com.google.common.base.Strings;
import com.google.protobuf.ByteString;
import dev.prithivi.spark.core.adapters.output.speechToText.constants.GoogleSttConstant;
import dev.prithivi.spark.core.adapters.output.speechToText.exceptions.GoogleSttAdapterException;
import jakarta.annotation.PreDestroy;
import java.util.Optional;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class GoogleSttStreamingHelper {
  private final SpeechClient gSTTClient;

  private final Consumer<String> outputConsumer;

  private final BlockingQueue<byte[]> inputAudioBuffer = new LinkedBlockingDeque<>();

  private Future<?> sttTaskFuture = null;

  private final ExecutorService executor = Executors.newSingleThreadExecutor();

  private RuntimeException requestStreamException = null;

  public GoogleSttStreamingHelper(
      SpeechClient gSTTClient, Consumer<String> outputTranscriptBuffer) {
    this.gSTTClient = gSTTClient;
    this.outputConsumer = outputTranscriptBuffer;

    start();
  }

  public void pushAudio(byte[] audioBytes) {
    this.inputAudioBuffer.offer(audioBytes);
  }

  public boolean isStreamActive() {
    return Optional.ofNullable(sttTaskFuture).filter(f -> !f.isDone()).isPresent();
  }

  @PreDestroy
  public void close() {
    try {
      sttTaskFuture.cancel(true);
      executor.shutdown();
      sttTaskFuture.get();
    } catch (Exception e) {
      log.warn("Closing STT task failed. Ignored");
    }
  }

  private void start() {
    if (Optional.ofNullable(sttTaskFuture).filter(f -> !f.isDone()).isPresent()) {
      log.warn("STT task is already running");
      return;
    }

    sttTaskFuture =
        executor.submit(
            () -> {
              try {
                STTTask();
              } catch (InterruptedException e) {
                log.error("STT task interrupted", e);
              }
            });
  }

  private void STTTask() throws InterruptedException {
    log.info("Starting STT task");

    CountDownLatch requestStreamCompletionLatch = new CountDownLatch(1);
    ClientStream<StreamingRecognizeRequest> requestStream =
        createRequestStream(requestStreamCompletionLatch);
    try {
      while (requestStreamCompletionLatch.getCount() > 0) {
        byte[] audioBytes = inputAudioBuffer.poll(10, TimeUnit.MILLISECONDS);
        Optional.ofNullable(audioBytes)
            .map(ByteString::copyFrom)
            .ifPresent(
                audioContent ->
                    // stream request to gSTT
                    requestStream.send(
                        StreamingRecognizeRequest.newBuilder()
                            .setAudioContent(audioContent)
                            .build()));
      }
    } finally {
      requestStream.closeSend();

      log.debug("Waiting for request stream to complete");
      requestStreamCompletionLatch.await();

      // log according to status
      if (Optional.ofNullable(requestStreamException).isPresent()) {
        log.warn("Request stream ended with exception", requestStreamException);
      } else {
        log.debug("Request stream ended successfully");
      }
    }
  }

  private ClientStream<StreamingRecognizeRequest> createRequestStream(
      CountDownLatch requestStreamCompletionLatch) {
    ResponseObserver<StreamingRecognizeResponse> responseObserver =
        new ResponseObserver<StreamingRecognizeResponse>() {
          @Override
          public void onStart(StreamController controller) {
            log.debug("Started gSTT response observer");
          }

          @Override
          public void onResponse(StreamingRecognizeResponse response) {
            response
                .getResultsList()
                .forEach(
                    result -> {
                      if (result.getIsFinal() && result.getAlternativesCount() > 0) {
                        String transcript = result.getAlternatives(0).getTranscript();
                        Optional.ofNullable(transcript)
                            .filter(t -> !Strings.isNullOrEmpty(t))
                            .ifPresent(outputConsumer::accept);
                      }
                    });
          }

          @Override
          public void onError(Throwable t) {
            if (t.getMessage().contains(GoogleSttConstant.AUDIO_TIMEOUT_ERROR)) {
              log.warn("No audio detected for the stream. Closing stream");
              requestStreamCompletionLatch.countDown();
            } else {
              log.error("Error in gSTT response observer", t);
              requestStreamException =
                  new GoogleSttAdapterException("Error in gSTT response observer", t);
              requestStreamCompletionLatch.countDown();
            }
          }

          @Override
          public void onComplete() {
            log.debug("gSTT response observer completed");
            requestStreamCompletionLatch.countDown();
          }
        };

    ClientStream<StreamingRecognizeRequest> requestStream =
        gSTTClient.streamingRecognizeCallable().splitCall(responseObserver);

    // Initialize request stream with config
    requestStream.send(
        StreamingRecognizeRequest.newBuilder()
            .setStreamingConfig(GoogleSttConstant.recognitionConfig)
            .build());

    return requestStream;
  }
}
