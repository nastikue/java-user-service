package com.pet.userservice.chat.domain;

import java.util.Arrays;
import java.util.Optional;

public enum ChatDomain {

	ACCOUNT_HELP("ACCOUNT_HELP", "Account & registration"),
	ADDRESSES_COUNTRIES("ADDRESSES_COUNTRIES", "Addresses & countries"),
	PET_CARE("PET_CARE", "Pet care"),
	DRIVING_RULES("DRIVING_RULES", "Driving & traffic rules"),
	GENERAL("GENERAL", "General");

	private final String id;

	private final String label;

	ChatDomain(String id, String label) {
		this.id = id;
		this.label = label;
	}

	public String getId() {
		return id;
	}

	public String getLabel() {
		return label;
	}

	public static Optional<ChatDomain> fromId(String id) {
		if (id == null || id.isBlank()) {
			return Optional.empty();
		}
		String normalized = id.trim();
		return Arrays.stream(values())
				.filter(domain -> domain.id.equalsIgnoreCase(normalized) || domain.name().equalsIgnoreCase(normalized))
				.findFirst();
	}

}