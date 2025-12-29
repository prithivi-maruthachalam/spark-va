package dev.prithivi.spark.core.adapters.input.websocket.config;

import dev.prithivi.spark.core.adapters.input.websocket.VaWebsocketHandlerAdapter;
import lombok.AllArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
@AllArgsConstructor
public class WebSocketConfig implements WebSocketConfigurer {
  @NonNull private final VaWebsocketHandlerAdapter vaWebsocketHandlerAdapter;

  @Override
  public void registerWebSocketHandlers(@NonNull WebSocketHandlerRegistry registry) {
    registry
        .addHandler(vaWebsocketHandlerAdapter, "/va/ws/text")
        .addHandler(vaWebsocketHandlerAdapter, "/va/ws/audio")
        .setAllowedOrigins("*"); // Allow all origins
  }
}
