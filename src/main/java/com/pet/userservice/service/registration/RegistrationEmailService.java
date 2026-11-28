package com.pet.userservice.service.registration;

import com.pet.userservice.config.RegistrationProperties;
import com.pet.userservice.service.exception.EmailDeliveryException;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class RegistrationEmailService {

	private final JavaMailSender mailSender;
	private final RegistrationProperties registrationProperties;

	public RegistrationEmailService(JavaMailSender mailSender, RegistrationProperties registrationProperties) {
		this.mailSender = mailSender;
		this.registrationProperties = registrationProperties;
	}

	public void sendVerificationEmail(String recipientEmail, String token) {
		String from = registrationProperties.getGmail().getFromAddress();
		if (!StringUtils.hasText(from)) {
			throw new EmailDeliveryException(
					"Gmail sender is not configured. Set GMAIL_USERNAME (spring.mail.username) and app.registration.gmail.from-address.",
					null);
		}

		String confirmUrl = registrationProperties.getPublicBaseUrl()
				+ "/api/auth/confirm?token="
				+ token;

		SimpleMailMessage message = new SimpleMailMessage();
		message.setFrom(from);
		message.setTo(recipientEmail);
		message.setSubject("Confirm your user-service registration");
		message.setText("""
				Hello,

				Thanks for registering. Please confirm your email by opening this link within 24 hours:

				%s

				If you did not register, you can ignore this message.

				— user-service
				""".formatted(confirmUrl));

		try {
			mailSender.send(message);
		} catch (MailException ex) {
			throw new EmailDeliveryException("Failed to send verification email via Gmail", ex);
		}
	}

}