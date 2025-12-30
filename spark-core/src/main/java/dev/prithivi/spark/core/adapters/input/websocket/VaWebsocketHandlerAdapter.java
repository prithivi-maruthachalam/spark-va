package dev.prithivi.spark.core.adapters.input.websocket;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.prithivi.spark.core.adapters.input.websocket.dto.VaRequestDto;
import dev.prithivi.spark.core.adapters.input.websocket.dto.VaResponseDto;
import dev.prithivi.spark.core.adapters.input.websocket.exception.InvalidRequestException;
import dev.prithivi.spark.core.adapters.input.websocket.exception.VaWebsocketAdapterExceptionHandler;
import dev.prithivi.spark.core.adapters.input.websocket.transformer.VaWebsocketAdapterTransformer;
import dev.prithivi.spark.core.adapters.output.speechToText.STTAdapter;
import dev.prithivi.spark.core.adapters.output.textToSpeech.TTSAdapter;
import dev.prithivi.spark.core.domain.assistant.model.AssistantRequest;
import dev.prithivi.spark.core.port.input.assistant.AssistantPort;
import dev.prithivi.spark.core.utils.JacksonUtils;
import jakarta.validation.constraints.NotNull;
import java.util.Objects;
import lombok.Builder;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.BinaryMessage;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.AbstractWebSocketHandler;

@Slf4j
@Component
public class VaWebsocketHandlerAdapter extends AbstractWebSocketHandler {
  // Spring managed stuff
  private final ObjectMapper objectMapper;

  private final AssistantPort assistantPort;

  private final VaWebsocketAdapterTransformer transformer;

  private final STTAdapter sttAdapter;

  private final TTSAdapter ttsAdapter;

  private final VaWebsocketAdapterExceptionHandler exceptionHandler;

  // State
  private volatile ActiveSessions activeSessions = ActiveSessions.builder().build();

  public VaWebsocketHandlerAdapter(
      ObjectMapper objectMapper,
      AssistantPort assistantPort,
      VaWebsocketAdapterTransformer transformer,
      STTAdapter sttAdapter,
      TTSAdapter ttsAdapter,
      VaWebsocketAdapterExceptionHandler exceptionHandler) {
    this.objectMapper = objectMapper;
    this.assistantPort = assistantPort;
    this.transformer = transformer;
    this.sttAdapter = sttAdapter;
    this.ttsAdapter = ttsAdapter;
    this.exceptionHandler = exceptionHandler;

    sttAdapter.init(this::handleSttResult);
  }

  @Override
  public void handleTextMessage(@NonNull WebSocketSession session, @NonNull TextMessage message)
      throws Exception {
    exceptionHandler.runSafely(
        () -> {
          VaRequestDto requestDto = parseTextRequest(message);
          log.debug("Received message for session {} :: {}", session.getId(), requestDto);

          AssistantRequest assistantRequest = transformer.transform(requestDto);
          // Stream responses from assistant
          assistantPort.streamResponse(
              assistantRequest,
              (assistantResponse) -> {
                VaResponseDto socketResponseDto = transformer.transform(assistantResponse);
                sendMessage(session, serializeResponse(socketResponseDto));
              });
        },
        (e, response) -> {
          log.error("Error handling text message for session :: {}", session.getId(), e);
          sendMessage(session, serializeResponse(response));
        });
  }

  @Override
  public void handleBinaryMessage(@NonNull WebSocketSession session, @NonNull BinaryMessage message)
      throws Exception {
    activeSessions.setBytesSession(session);
    exceptionHandler.runSafely(
        () -> {
          sttAdapter.pushAudio(message.getPayload().array());
        },
        (e, response) -> {
          log.error("Error sending audio transcription request :: {}", e);
          sendMessage(activeSessions.getBytesSession(), serializeResponse(response));
        });
  }

  public void handleSttResult(String transcription) {
    exceptionHandler.runSafely(
        () -> {
          log.debug("Received STT result :: {}", transcription);
          Objects.requireNonNull(activeSessions.getBytesSession(), "No active session");

          AssistantRequest assistantRequest =
              AssistantRequest.builder().text(transcription).build();

          // Stream responses from assistant
          assistantPort.streamResponse(
              assistantRequest,
              assistantResponse -> {
                byte[] outputAudioStream =
                    ttsAdapter.generateAudioStream(assistantResponse.getText());
                byte[] socketResponseFrame =
                    transformer.transform(assistantResponse, outputAudioStream);
                sendMessage(
                    activeSessions.getBytesSession(), new BinaryMessage(socketResponseFrame));
              });
        },
        (e, response) -> {
          log.error("Error handling STT result :: {}", e);
          // todo: support for byte buffer
          sendMessage(activeSessions.getBytesSession(), serializeResponse(response));
        });
  }

  private VaRequestDto parseTextRequest(@NonNull TextMessage message) {
    try {
      return JacksonUtils.deserialize(message.getPayload(), VaRequestDto.class);
    } catch (Exception e) {
      throw new InvalidRequestException("Failed to parse request payload", e, message.getPayload());
    }
  }

  private TextMessage serializeResponse(@NotNull VaResponseDto response) {
    try {
      return new TextMessage(objectMapper.writeValueAsString(response));
    } catch (JsonProcessingException e) {
      throw new RuntimeException("Failed to serialize response", e);
    }
  }

  private void sendMessage(@NonNull WebSocketSession session, @NonNull TextMessage message) {
    try {
      session.sendMessage(message);
    } catch (Exception e) {
      log.error("Error when sending message for session :: {}", session.getId(), e);
    }
  }

  private void sendMessage(@NonNull WebSocketSession session, @NonNull BinaryMessage message) {
    try {
      session.sendMessage(message);
    } catch (Exception e) {
      log.error("Error when sending message for session :: {}", session.getId(), e);
    }
  }

  @Data
  @Builder
  private static final class ActiveSessions {
    private WebSocketSession textSession;
    private WebSocketSession bytesSession;
  }
}
