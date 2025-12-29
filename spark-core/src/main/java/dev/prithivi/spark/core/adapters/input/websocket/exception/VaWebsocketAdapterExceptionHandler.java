package dev.prithivi.spark.core.adapters.input.websocket.exception;

import dev.prithivi.spark.core.adapters.input.websocket.dto.VaErrorResponseDto;
import dev.prithivi.spark.core.adapters.input.websocket.dto.VaResponseDto;
import dev.prithivi.spark.core.adapters.input.websocket.dto.VaResponseDto.VaResponseDtoBuilder;
import dev.prithivi.spark.core.adapters.input.websocket.enums.VaErrorResponseCode;
import dev.prithivi.spark.core.adapters.input.websocket.enums.VaResponseType;
import java.util.function.BiConsumer;
import org.springframework.stereotype.Component;

@Component
public class VaWebsocketAdapterExceptionHandler {
  public void runSafely(Runnable action, BiConsumer<Exception, VaResponseDto> exceptionHandler) {
    try {
      action.run();
    } catch (Exception e) {
      exceptionHandler.accept(e, transformException(e));
    }
  }

  private VaResponseDto transformException(Exception exception) {
    VaResponseDtoBuilder errorResponseBuilder =
        VaResponseDto.builder().responseType(VaResponseType.ERROR);

    // Builds error response
    VaErrorResponseDto errorResponseDto =
        switch (exception) {
          case InvalidRequestException e ->
              VaErrorResponseDto.builder()
                  .errorResponseCode(VaErrorResponseCode.INVALID_REQUEST)
                  .errorMessage(e.getMessage())
                  .build();
          default ->
              VaErrorResponseDto.builder()
                  .errorResponseCode(VaErrorResponseCode.UNKNOWN_ERROR)
                  .errorMessage(String.format("Unknown Error :: %s", exception.getMessage()))
                  .build();
        };

    return errorResponseBuilder.errorResponseDto(errorResponseDto).build();
  }
}
