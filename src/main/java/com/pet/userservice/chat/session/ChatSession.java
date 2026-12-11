package com.pet.userservice.chat.session;

import com.pet.userservice.chat.domain.ChatDomain;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.UUID;

public class ChatSession {

	private final String sessionId;

	private final Instant createdAt;

	private ChatDomain domain;

	private final Deque<Turn> history = new ArrayDeque<>();

	public ChatSession() {
		this.sessionId = UUID.randomUUID().toString();
		this.createdAt = Instant.now();
	}

	public String getSessionId() {
		return sessionId;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public ChatDomain getDomain() {
		return domain;
	}

	public void setDomain(ChatDomain domain) {
		this.domain = domain;
	}

	public List<Turn> historySnapshot() {
		return List.copyOf(history);
	}

	public void addTurn(String userText, String assistantText) {
		history.addLast(new Turn(userText, assistantText));
	}

	public void trimHistory(int maxTurns) {
		while (history.size() > maxTurns) {
			history.removeFirst();
		}
	}

	public record Turn(String user, String assistant) {
	}

}