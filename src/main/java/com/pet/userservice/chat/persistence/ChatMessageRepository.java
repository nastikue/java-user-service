package com.pet.userservice.chat.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

	List<ChatMessage> findByConversation_IdOrderBySequenceAsc(String conversationId);

	int countByConversation_Id(String conversationId);

}