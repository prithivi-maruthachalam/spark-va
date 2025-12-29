package dev.prithivi.spark.core.adapters.input.websocket.exception;

import lombok.Getter;

@Getter
public class InvalidRequestException extends RuntimeException {
  private final String payload;

  public InvalidRequestException(String message, Throwable cause, String payload) {
    super(message, cause);
    this.payload = payload;
  }
}
