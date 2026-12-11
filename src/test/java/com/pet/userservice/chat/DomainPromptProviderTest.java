package com.pet.userservice.chat;

import com.pet.userservice.chat.domain.ChatDomain;
import com.pet.userservice.chat.domain.DomainPromptProvider;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DomainPromptProviderTest {

	private final DomainPromptProvider provider = new DomainPromptProvider();

	@Test
	void providesDistinctPromptsPerDomainWithDisclaimers() {
		String account = provider.systemPrompt(ChatDomain.ACCOUNT_HELP);
		String addresses = provider.systemPrompt(ChatDomain.ADDRESSES_COUNTRIES);
		String pet = provider.systemPrompt(ChatDomain.PET_CARE);
		String driving = provider.systemPrompt(ChatDomain.DRIVING_RULES);
		String general = provider.systemPrompt(ChatDomain.GENERAL);

		assertThat(account).contains("registration").contains("email");
		assertThat(addresses).contains("ISO 3166-1 alpha-2");
		assertThat(pet).contains("not a veterinarian");
		assertThat(driving).contains("not legal advice");
		assertThat(general).contains("user-service");

		assertThat(account).contains("3 short sentences");
		assertThat(pet).contains("veterinary diagnoses");

		assertThat(account).isNotEqualTo(addresses);
		assertThat(pet).isNotEqualTo(driving);
	}

}