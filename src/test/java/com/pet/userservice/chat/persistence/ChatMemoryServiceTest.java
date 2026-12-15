package com.pet.userservice.chat.persistence;

import com.pet.userservice.chat.domain.ChatDomain;
import com.pet.userservice.chat.session.ChatSession;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(ChatMemoryService.class)
class ChatMemoryServiceTest {

	@Autowired
	private ChatMemoryService chatMemoryService;

	@Test
	void createsAppendsAndLoadsConversation() {
		String id = chatMemoryService.createConversation();
		chatMemoryService.updateDomain(id, ChatDomain.GENERAL);
		chatMemoryService.appendTurn(id, "Hello", "Hi there");

		var loaded = chatMemoryService.loadConversation(id).orElseThrow();
		assertThat(loaded.conversation().getDomain()).isEqualTo(ChatDomain.GENERAL);
		assertThat(loaded.messages()).hasSize(2);
		assertThat(loaded.messages().get(0).getRole()).isEqualTo(ChatMessageRole.USER);
		assertThat(loaded.messages().get(1).getContent()).isEqualTo("Hi there");

		ChatSession session = chatMemoryService.toChatSession(loaded);
		assertThat(session.getSessionId()).isEqualTo(id);
		assertThat(session.getDomain()).isEqualTo(ChatDomain.GENERAL);
		assertThat(session.historySnapshot()).hasSize(1);
		assertThat(session.historySnapshot().get(0).user()).isEqualTo("Hello");
	}

	@Test
	void deletesEmptyConversationOnly() {
		String id = chatMemoryService.createConversation();
		chatMemoryService.deleteConversationIfEmpty(id);
		assertThat(chatMemoryService.loadConversation(id)).isEmpty();

		String withMessages = chatMemoryService.createConversation();
		chatMemoryService.appendTurn(withMessages, "a", "b");
		chatMemoryService.deleteConversationIfEmpty(withMessages);
		assertThat(chatMemoryService.loadConversation(withMessages)).isPresent();
	}

}