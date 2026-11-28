package com.pet.userservice.service.registration;

import com.pet.userservice.config.RegistrationProperties;
import com.pet.userservice.model.RegisterRequest;
import com.pet.userservice.model.RegistrationAcceptedResponse;
import com.pet.userservice.model.UserResponse;
import com.pet.userservice.repository.EmailVerificationToken;
import com.pet.userservice.repository.EmailVerificationTokenRepository;
import com.pet.userservice.repository.User;
import com.pet.userservice.repository.UserRepository;
import com.pet.userservice.service.CountryValidationService;
import com.pet.userservice.service.UserMapper;
import com.pet.userservice.service.exception.DuplicateEmailException;
import com.pet.userservice.service.exception.InvalidVerificationTokenException;
import com.pet.userservice.service.exception.VerificationTokenExpiredException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class RegistrationService {

	private final UserRepository userRepository;
	private final EmailVerificationTokenRepository tokenRepository;
	private final UserMapper userMapper;
	private final CountryValidationService countryValidationService;
	private final PasswordEncoder passwordEncoder;
	private final RegistrationEmailService registrationEmailService;
	private final RegistrationProperties registrationProperties;

	public RegistrationService(
			UserRepository userRepository,
			EmailVerificationTokenRepository tokenRepository,
			UserMapper userMapper,
			CountryValidationService countryValidationService,
			PasswordEncoder passwordEncoder,
			RegistrationEmailService registrationEmailService,
			RegistrationProperties registrationProperties) {
		this.userRepository = userRepository;
		this.tokenRepository = tokenRepository;
		this.userMapper = userMapper;
		this.countryValidationService = countryValidationService;
		this.passwordEncoder = passwordEncoder;
		this.registrationEmailService = registrationEmailService;
		this.registrationProperties = registrationProperties;
	}

	@Transactional
	public RegistrationAcceptedResponse register(RegisterRequest request) {
		countryValidationService.requireKnownCountry(request.address());

		User user = userRepository.findByEmailIgnoreCase(request.email()).orElse(null);
		if (user != null && user.isEmailVerified()) {
			throw new DuplicateEmailException(request.email());
		}

		if (user == null) {
			user = userMapper.toNewRegisteredUser(request, passwordEncoder.encode(request.password()));
			user = userRepository.save(user);
		} else {
			userMapper.applyRegistrationUpdate(user, request, passwordEncoder.encode(request.password()));
		}

		tokenRepository.consumeActiveTokensForUser(user.getId());
		String tokenValue = UUID.randomUUID().toString();
		Instant expiresAt = Instant.now().plus(registrationProperties.getVerificationTokenTtl());
		tokenRepository.save(new EmailVerificationToken(user, tokenValue, expiresAt));

		registrationEmailService.sendVerificationEmail(user.getEmail(), tokenValue);

		return new RegistrationAcceptedResponse(
				user.getEmail(),
				"Registration started. Check your email for a confirmation link.");
	}

	@Transactional
	public UserResponse confirmEmail(String tokenValue) {
		EmailVerificationToken token = tokenRepository.findByTokenAndConsumedFalse(tokenValue)
				.orElseThrow(InvalidVerificationTokenException::new);

		if (token.getExpiresAt().isBefore(Instant.now())) {
			throw new VerificationTokenExpiredException();
		}

		User user = token.getUser();
		user.setEmailVerified(true);
		token.setConsumed(true);

		return userMapper.toResponse(user);
	}

}