package com.pet.userservice.chat.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pet.userservice.chat.config.ChatProperties;
import com.pet.userservice.chat.domain.ChatDomain;
import com.pet.userservice.chat.model.ChatFrames;
import com.pet.userservice.chat.model.ChatFrames.InboundFrame;
import com.pet.userservice.chat.model.ChatFrames.OutboundFrame;
import com.pet.userservice.chat.service.AiChatService;
import com.pet.userservice.chat.session.ChatMessageRateLimiter;
import com.pet.userservice.chat.session.ChatSession;
import com.pet.userservice.chat.session.ChatSessionStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;

@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {

	private static final Logger log = LoggerFactory.getLogger(ChatWebSocketHandler.class);

	private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

	private final ChatProperties chatProperties;

	private final ChatSessionStore sessionStore;

	private final ChatMessageRateLimiter rateLimiter;

	private final AiChatService aiChatService;

	public ChatWebSocketHandler(
			ChatProperties chatProperties,
			ChatSessionStore sessionStore,
			ChatMessageRateLimiter rateLimiter,
			AiChatService aiChatService) {
		this.chatProperties = chatProperties;
		this.sessionStore = sessionStore;
		this.rateLimiter = rateLimiter;
		this.aiChatService = aiChatService;
	}

	@Override
	public void afterConnectionEstablished(WebSocketSession session) {
		sessionStore.createForSocket(session);
		try {
			sendHello(session);
		}
		catch (IOException ex) {
			log.warn("Failed to send initial HELLO for session {}", session.getId(), ex);
		}
	}

	@Override
	protected void handleTextMessage(WebSocketSession session, TextMessage message) throws IOException {
		InboundFrame inbound;
		try {
			inbound = objectMapper.readValue(message.getPayload(), InboundFrame.class);
		}
		catch (Exception ex) {
			sendError(session, null, "INVALID_JSON", "Could not parse chat frame");
			return;
		}

		if (inbound.type() == null) {
			sendError(session, currentSessionId(session), "MISSING_TYPE", "Frame type is required");
			return;
		}

		switch (inbound.type()) {
			case HELLO -> handleHello(session);
			case SELECT_DOMAIN -> handleSelectDomain(session, inbound.domain());
			case USER_MESSAGE -> handleUserMessage(session, inbound.content());
			default -> sendError(session, currentSessionId(session), "UNSUPPORTED_TYPE", "Unsupported frame type");
		}
	}

	@Override
	public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
		sessionStore.findBySocket(session).ifPresent(chat -> rateLimiter.clear(chat.getSessionId()));
		sessionStore.removeSocket(session);
	}

	private void handleHello(WebSocketSession socketSession) throws IOException {
		sendHello(socketSession);
	}

	private void sendHello(WebSocketSession socketSession) throws IOException {
		ChatSession chatSession = sessionStore.findBySocket(socketSession).orElseGet(() -> sessionStore.createForSocket(socketSession));
		List<ChatFrames.DomainInfo> domains = Arrays.stream(ChatDomain.values())
				.map(domain -> new ChatFrames.DomainInfo(domain.getId(), domain.getLabel()))
				.toList();
		send(socketSession, OutboundFrame.hello(chatSession.getSessionId(), domains));
	}

	private void handleSelectDomain(WebSocketSession socketSession, String domainId) throws IOException {
		ChatSession chatSession = requireChatSession(socketSession);
		if (chatSession == null) {
			return;
		}

		var domain = ChatDomain.fromId(domainId);
		if (domain.isEmpty()) {
			sendError(socketSession, chatSession.getSessionId(), "UNKNOWN_DOMAIN", "Unknown chat domain");
			return;
		}

		chatSession.setDomain(domain.get());
		send(socketSession, OutboundFrame.domainAck(chatSession.getSessionId(), domain.get().getId()));
	}

	private void handleUserMessage(WebSocketSession socketSession, String text) throws IOException {
		ChatSession chatSession = requireChatSession(socketSession);
		if (chatSession == null) {
			return;
		}

		if (chatSession.getDomain() == null) {
			sendError(socketSession, chatSession.getSessionId(), "DOMAIN_REQUIRED", "Send SELECT_DOMAIN before USER_MESSAGE");
			return;
		}

		if (text == null || text.isBlank()) {
			sendError(socketSession, chatSession.getSessionId(), "EMPTY_MESSAGE", "Message text is required");
			return;
		}

		String trimmed = text.trim();
		if (trimmed.length() > chatProperties.getMaxUserMessageChars()) {
			sendError(
					socketSession,
					chatSession.getSessionId(),
					"MESSAGE_TOO_LONG",
					"Message exceeds max length of " + chatProperties.getMaxUserMessageChars());
			return;
		}

		if (!rateLimiter.tryAcquire(chatSession.getSessionId())) {
			sendError(socketSession, chatSession.getSessionId(), "RATE_LIMIT", "Too many messages; try again later");
			return;
		}

		try {
			String reply = aiChatService.generateReply(chatSession, trimmed);
			chatSession.addTurn(trimmed, reply);
			chatSession.trimHistory(chatProperties.getMaxHistoryMessages());
			send(socketSession, OutboundFrame.botMessage(chatSession.getSessionId(), reply, Instant.now()));
		}
		catch (Exception ex) {
			log.warn("Chat generation failed for session {}", chatSession.getSessionId(), ex);
			sendError(socketSession, chatSession.getSessionId(), "AI_ERROR", "Failed to generate a reply");
		}
	}

	private ChatSession requireChatSession(WebSocketSession socketSession) throws IOException {
		return sessionStore.findBySocket(socketSession).orElseGet(() -> {
			try {
				sendError(socketSession, null, "NO_SESSION", "Send HELLO first");
			}
			catch (IOException ex) {
				log.debug("Failed to send missing-session error", ex);
			}
			return null;
		});
	}

	private String currentSessionId(WebSocketSession socketSession) {
		return sessionStore.findBySocket(socketSession).map(ChatSession::getSessionId).orElse(null);
	}

	private void sendError(WebSocketSession socketSession, String sessionId, String code, String text) throws IOException {
		send(socketSession, OutboundFrame.error(sessionId, code, text));
	}

	private void send(WebSocketSession socketSession, OutboundFrame frame) throws IOException {
		socketSession.sendMessage(new TextMessage(objectMapper.writeValueAsString(frame)));
	}

}