package com.pet.userservice.service.registration;

import com.pet.userservice.config.RegistrationProperties;
import com.pet.userservice.service.exception.EmailDeliveryException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class RegistrationEmailService {

	private static final Logger log = LoggerFactory.getLogger(RegistrationEmailService.class);

	private final JavaMailSender mailSender;
	private final RegistrationProperties registrationProperties;
	private final String mailUsername;
	private final String mailPassword;

	public RegistrationEmailService(
			JavaMailSender mailSender,
			RegistrationProperties registrationProperties,
			@Value("${spring.mail.username:}") String mailUsername,
			@Value("${spring.mail.password:}") String mailPassword) {
		this.mailSender = mailSender;
		this.registrationProperties = registrationProperties;
		this.mailUsername = mailUsername;
		this.mailPassword = mailPassword;
	}

	public void sendVerificationEmail(String recipientEmail, String token) {
		String confirmUrl = buildConfirmUrl(token);

		if (!isSmtpConfigured()) {
			log.warn(
					"Gmail SMTP is not configured (set GMAIL_USERNAME and GMAIL_APP_PASSWORD to send mail). "
							+ "Confirmation for {}: {}",
					recipientEmail,
					confirmUrl);
			return;
		}

		String from = registrationProperties.getGmail().getFromAddress();
		if (!StringUtils.hasText(from)) {
			from = mailUsername;
		}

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

	private String buildConfirmUrl(String token) {
		return registrationProperties.getPublicBaseUrl()
				+ "/api/auth/confirm?token="
				+ token;
	}

	private boolean isSmtpConfigured() {
		return StringUtils.hasText(mailUsername) && StringUtils.hasText(mailPassword);
	}

}