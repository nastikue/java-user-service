package com.pet.userservice.service.registration;

import com.pet.userservice.config.RegistrationProperties;
import com.pet.userservice.repository.EmailVerificationToken;
import com.pet.userservice.repository.EmailVerificationTokenRepository;
import com.pet.userservice.repository.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class EmailVerificationWorkflow {

	private final EmailVerificationTokenRepository tokenRepository;
	private final RegistrationEmailService registrationEmailService;
	private final RegistrationProperties registrationProperties;

	public EmailVerificationWorkflow(
			EmailVerificationTokenRepository tokenRepository,
			RegistrationEmailService registrationEmailService,
			RegistrationProperties registrationProperties) {
		this.tokenRepository = tokenRepository;
		this.registrationEmailService = registrationEmailService;
		this.registrationProperties = registrationProperties;
	}

	@Transactional
	public void requestVerification(User user) {
		tokenRepository.consumeActiveTokensForUser(user.getId());
		String tokenValue = UUID.randomUUID().toString();
		Instant expiresAt = Instant.now().plus(registrationProperties.getVerificationTokenTtl());
		tokenRepository.save(new EmailVerificationToken(user, tokenValue, expiresAt));
		registrationEmailService.sendVerificationEmail(user.getEmail(), tokenValue);
	}

}