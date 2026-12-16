package com.pet.userservice.chat.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.chat")
public class ChatProperties {

	private String websocketPath;

	private int maxHistoryMessages;

	private int maxUserMessageChars;

	private int maxResponseChars;

	private int messagesPerMinute;

	private int maxHistorySyncMessages;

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