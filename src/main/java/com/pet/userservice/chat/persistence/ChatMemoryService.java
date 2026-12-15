package com.pet.userservice.chat.persistence;

import com.pet.userservice.chat.domain.ChatDomain;
import com.pet.userservice.chat.session.ChatSession;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ChatMemoryService {

	private final ChatConversationRepository conversationRepository;

	private final ChatMessageRepository messageRepository;

	public ChatMemoryService(ChatConversationRepository conversationRepository, ChatMessageRepository messageRepository) {
		this.conversationRepository = conversationRepository;
		this.messageRepository = messageRepository;
	}

	@Transactional
	public String createConversation() {
		String id = UUID.randomUUID().toString();
		conversationRepository.save(new ChatConversation(id));
		return id;
	}

	@Transactional(readOnly = true)
	public Optional<LoadedConversation> loadConversation(String conversationId) {
		return conversationRepository.findById(conversationId).map(conversation -> {
			List<ChatMessage> messages = messageRepository.findByConversation_IdOrderBySequenceAsc(conversationId);
			return new LoadedConversation(conversation, messages);
		});
	}

	@Transactional
	public void updateDomain(String conversationId, ChatDomain domain) {
		ChatConversation conversation = requireConversation(conversationId);
		conversation.setDomain(domain);
		conversation.touch();
	}

	@Transactional
	public void appendTurn(String conversationId, String userText, String assistantText) {
		ChatConversation conversation = requireConversation(conversationId);
		int baseSequence = messageRepository.countByConversation_Id(conversationId);
		messageRepository.save(new ChatMessage(conversation, ChatMessageRole.USER, userText, baseSequence));
		messageRepository.save(new ChatMessage(conversation, ChatMessageRole.ASSISTANT, assistantText, baseSequence + 1));
		conversation.touch();
	}

	@Transactional(readOnly = true)
	public int countMessages(String conversationId) {
		return messageRepository.countByConversation_Id(conversationId);
	}

	@Transactional
	public void deleteConversationIfEmpty(String conversationId) {
		if (conversationRepository.findById(conversationId).isEmpty()) {
			return;
		}
		if (messageRepository.countByConversation_Id(conversationId) == 0) {
			conversationRepository.deleteById(conversationId);
		}
	}

	public ChatSession toChatSession(LoadedConversation loaded) {
		List<ChatSession.Turn> turns = new ArrayList<>();
		String pendingUser = null;
		for (ChatMessage message : loaded.messages()) {
			if (message.getRole() == ChatMessageRole.USER) {
				pendingUser = message.getContent();
			}
			else if (message.getRole() == ChatMessageRole.ASSISTANT && pendingUser != null) {
				turns.add(new ChatSession.Turn(pendingUser, message.getContent()));
				pendingUser = null;
			}
		}
		return ChatSession.restored(
				loaded.conversation().getId(),
				loaded.conversation().getCreatedAt(),
				loaded.conversation().getDomain(),
				turns);
	}

	@Transactional(readOnly = true)
	public List<HistoryMessage> historyMessagesForSync(String conversationId, int maxMessages) {
		List<ChatMessage> all = messageRepository.findByConversation_IdOrderBySequenceAsc(conversationId);
		int from = Math.max(0, all.size() - maxMessages);
		return all.subList(from, all.size()).stream()
				.map(message -> new HistoryMessage(
						message.getRole().name(),
						message.getContent(),
						message.getCreatedAt()))
				.toList();
	}

	private ChatConversation requireConversation(String conversationId) {
		return conversationRepository.findById(conversationId)
				.orElseThrow(() -> new ConversationNotFoundException(conversationId));
	}

	public record LoadedConversation(ChatConversation conversation, List<ChatMessage> messages) {
	}

	public record HistoryMessage(String role, String content, java.time.Instant timestamp) {
	}

	public static class ConversationNotFoundException extends RuntimeException {

		public ConversationNotFoundException(String conversationId) {
			super("Chat conversation not found: " + conversationId);
		}

	}

}