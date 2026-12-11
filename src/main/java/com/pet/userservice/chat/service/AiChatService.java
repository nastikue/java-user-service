package com.pet.userservice.chat.service;

import com.pet.userservice.chat.config.ChatProperties;
import com.pet.userservice.chat.domain.DomainPromptProvider;
import com.pet.userservice.chat.session.ChatSession;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AiChatService {

	private final ChatClient chatClient;

	private final DomainPromptProvider domainPromptProvider;

	private final ChatProperties chatProperties;

	public AiChatService(ChatClient chatClient, DomainPromptProvider domainPromptProvider, ChatProperties chatProperties) {
		this.chatClient = chatClient;
		this.domainPromptProvider = domainPromptProvider;
		this.chatProperties = chatProperties;
	}

	public String generateReply(ChatSession session, String userText) {
		if (session.getDomain() == null) {
			throw new IllegalStateException("Chat domain is not selected");
		}

		List<Message> messages = new ArrayList<>();
		messages.add(new SystemMessage(domainPromptProvider.systemPrompt(session.getDomain())));
		for (ChatSession.Turn turn : session.historySnapshot()) {
			messages.add(new UserMessage(turn.user()));
			if (turn.assistant() != null && !turn.assistant().isBlank()) {
				messages.add(new AssistantMessage(turn.assistant()));
			}
		}
		messages.add(new UserMessage(userText));

		String content = chatClient.prompt().messages(messages).call().content();
		if (content == null) {
			content = "";
		}
		return truncate(content.trim(), chatProperties.getMaxResponseChars());
	}

	private static String truncate(String value, int maxChars) {
		if (value.length() <= maxChars) {
			return value;
		}
		return value.substring(0, maxChars);
	}

}