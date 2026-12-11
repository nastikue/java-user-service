package com.pet.userservice.chat.config;

import com.pet.userservice.chat.websocket.ChatWebSocketHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

	private final ChatProperties chatProperties;

	private final ChatWebSocketHandler chatWebSocketHandler;

	public WebSocketConfig(ChatProperties chatProperties, ChatWebSocketHandler chatWebSocketHandler) {
		this.chatProperties = chatProperties;
		this.chatWebSocketHandler = chatWebSocketHandler;
	}

	@Override
	public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
		registry.addHandler(chatWebSocketHandler, chatProperties.getWebsocketPath()).setAllowedOriginPatterns("*");
	}

}