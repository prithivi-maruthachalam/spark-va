package dev.prithivi.spark.core.adapters.input.websocket.transformer;

import dev.prithivi.spark.core.adapters.input.websocket.constants.ProtocolConstant;
import dev.prithivi.spark.core.adapters.input.websocket.dto.VaRequestDto;
import dev.prithivi.spark.core.adapters.input.websocket.dto.VaResponseDto;
import dev.prithivi.spark.core.adapters.input.websocket.enums.VaResponseType;
import dev.prithivi.spark.core.domain.assistant.model.AssistantRequest;
import dev.prithivi.spark.core.domain.assistant.model.AssistantResponse;
import jakarta.validation.constraints.NotNull;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.time.Instant;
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

  public byte[] transform(AssistantResponse coreResponse, byte[] audioByteStream) {
    ByteBuffer byteBuffer =
        ByteBuffer.allocate(
                4 // for magic number
                    + 1 // for version
                    + 1 // for response type and is last chunk
                    + 8 // for timestamp in milliseconds
                    + 4 // for length of remaining audio buffer
                    + audioByteStream.length)
            .order(ByteOrder.BIG_ENDIAN);

    byteBuffer.putInt(ProtocolConstant.MAGIC_NUMBER);
    byteBuffer.put((byte) ProtocolConstant.PROTOCOL_VERSION);
    byteBuffer.put(getFlags(VaResponseType.SUCCESS, coreResponse.getIsLastChunk()));
    byteBuffer.putLong(Instant.now().toEpochMilli());
    byteBuffer.putInt(audioByteStream.length);
    byteBuffer.put(audioByteStream);
    byteBuffer.flip();

    return byteBuffer.array();
  }

  private byte getFlags(VaResponseType responseType, boolean isLastChunk) {
    return (byte) ((responseType.ordinal() << 1) | (isLastChunk ? 1 : 0));
  }
}
