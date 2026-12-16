package com.pet.userservice.chat.domain;

import org.springframework.stereotype.Component;

@Component
public class DomainPromptProvider {

	public String systemPrompt(ChatDomain domain) {
		String domainPrompt = switch (domain) {
			case ACCOUNT_HELP -> DomainPromptConstants.ACCOUNT_HELP;
			case ADDRESSES_COUNTRIES -> DomainPromptConstants.ADDRESSES_COUNTRIES;
			case PET_CARE -> DomainPromptConstants.PET_CARE;
			case DRIVING_RULES -> DomainPromptConstants.DRIVING_RULES;
			case GENERAL -> DomainPromptConstants.GENERAL;
		};
		return domainPrompt.strip() + "\n\n" + DomainPromptConstants.BREVITY + "\n\n" + DomainPromptConstants.SAFETY_LINE.strip();
	}

}