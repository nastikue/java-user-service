package com.pet.userservice.chat.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.chat")
public class ChatProperties {

	private String websocketPath = "/ws/chat";

	private int maxHistoryMessages = 50;

	private int maxUserMessageChars = 2000;

	private int maxResponseChars = 600;

	private int messagesPerMinute = 20;

	private int maxHistorySyncMessages = 20;

	public String getWebsocketPath() {
		return websocketPath;
	}

	public void setWebsocketPath(String websocketPath) {
		this.websocketPath = websocketPath;
	}

	public int getMaxHistoryMessages() {
		return maxHistoryMessages;
	}

	public void setMaxHistoryMessages(int maxHistoryMessages) {
		this.maxHistoryMessages = maxHistoryMessages;
	}

	public int getMaxUserMessageChars() {
		return maxUserMessageChars;
	}

	public void setMaxUserMessageChars(int maxUserMessageChars) {
		this.maxUserMessageChars = maxUserMessageChars;
	}

	public int getMaxResponseChars() {
		return maxResponseChars;
	}

	public void setMaxResponseChars(int maxResponseChars) {
		this.maxResponseChars = maxResponseChars;
	}

	public int getMessagesPerMinute() {
		return messagesPerMinute;
	}

	public void setMessagesPerMinute(int messagesPerMinute) {
		this.messagesPerMinute = messagesPerMinute;
	}

	public int getMaxHistorySyncMessages() {
		return maxHistorySyncMessages;
	}

	public void setMaxHistorySyncMessages(int maxHistorySyncMessages) {
		this.maxHistorySyncMessages = maxHistorySyncMessages;
	}

}