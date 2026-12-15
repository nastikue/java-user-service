package com.pet.userservice.chat.session;

import com.pet.userservice.chat.persistence.ChatMemoryService;
import com.pet.userservice.chat.persistence.ChatMemoryService.LoadedConversation;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ChatSessionStore {

	private final ChatMemoryService chatMemoryService;

	private final Map<String, ChatSession> bySessionId = new ConcurrentHashMap<>();

	private final Map<String, String> socketToSessionId = new ConcurrentHashMap<>();

	public ChatSessionStore(ChatMemoryService chatMemoryService) {
		this.chatMemoryService = chatMemoryService;
	}

	public ChatSession createForSocket(WebSocketSession socketSession) {
		String conversationId = chatMemoryService.createConversation();
		ChatSession chatSession = new ChatSession(conversationId);
		bySessionId.put(chatSession.getSessionId(), chatSession);
		socketToSessionId.put(socketSession.getId(), chatSession.getSessionId());
		return chatSession;
	}

	public Optional<ChatSession> resumeForSocket(WebSocketSession socketSession, LoadedConversation loaded) {
		ChatSession chatSession = chatMemoryService.toChatSession(loaded);
		String previousId = socketToSessionId.put(socketSession.getId(), chatSession.getSessionId());
		if (previousId != null && !previousId.equals(chatSession.getSessionId())) {
			bySessionId.remove(previousId);
		}
		bySessionId.put(chatSession.getSessionId(), chatSession);
		return Optional.of(chatSession);
	}

	public Optional<ChatSession> findBySocket(WebSocketSession socketSession) {
		String sessionId = socketToSessionId.get(socketSession.getId());
		if (sessionId == null) {
			return Optional.empty();
		}
		return Optional.ofNullable(bySessionId.get(sessionId));
	}

	public Optional<ChatSession> findBySessionId(String sessionId) {
		return Optional.ofNullable(bySessionId.get(sessionId));
	}

	public void removeSocket(WebSocketSession socketSession) {
		String sessionId = socketToSessionId.remove(socketSession.getId());
		if (sessionId != null) {
			bySessionId.remove(sessionId);
		}
	}

	public String currentSessionIdForSocket(WebSocketSession socketSession) {
		return socketToSessionId.get(socketSession.getId());
	}

}