package com.pet.userservice.chat.session;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ChatSessionStore {

	private final Map<String, ChatSession> bySessionId = new ConcurrentHashMap<>();

	private final Map<String, String> socketToSessionId = new ConcurrentHashMap<>();

	public ChatSession createForSocket(WebSocketSession socketSession) {
		ChatSession chatSession = new ChatSession();
		bySessionId.put(chatSession.getSessionId(), chatSession);
		socketToSessionId.put(socketSession.getId(), chatSession.getSessionId());
		return chatSession;
	}

	public Optional<ChatSession> findBySocket(WebSocketSession socketSession) {
		String sessionId = socketToSessionId.get(socketSession.getId());
		if (sessionId == null) {
			return Optional.empty();
		}
		return Optional.ofNullable(bySessionId.get(sessionId));
	}

	public void removeSocket(WebSocketSession socketSession) {
		String sessionId = socketToSessionId.remove(socketSession.getId());
		if (sessionId != null) {
			bySessionId.remove(sessionId);
		}
	}

}