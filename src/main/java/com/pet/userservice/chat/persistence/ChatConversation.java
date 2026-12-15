package com.pet.userservice.chat.persistence;

import com.pet.userservice.chat.domain.ChatDomain;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "chat_conversation")
public class ChatConversation {

	@Id
	@Column(length = 36, nullable = false)
	private String id;

	@Enumerated(EnumType.STRING)
	@Column(length = 40)
	private ChatDomain domain;

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	@Column(nullable = false)
	private Instant updatedAt;

	protected ChatConversation() {
	}

	public ChatConversation(String id) {
		this.id = id;
	}

	@PrePersist
	void onCreate() {
		Instant now = Instant.now();
		if (createdAt == null) {
			createdAt = now;
		}
		updatedAt = now;
	}

	@PreUpdate
	void onUpdate() {
		updatedAt = Instant.now();
	}

	public String getId() {
		return id;
	}

	public ChatDomain getDomain() {
		return domain;
	}

	public void setDomain(ChatDomain domain) {
		this.domain = domain;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}

	public void touch() {
		updatedAt = Instant.now();
	}

}