package com.pet.userservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "app.registration")
public class RegistrationProperties {

	private String publicBaseUrl = "http://localhost:8080";

	private Duration verificationTokenTtl = Duration.ofHours(24);

	private Gmail gmail = new Gmail();

	public String getPublicBaseUrl() {
		return publicBaseUrl;
	}

	public void setPublicBaseUrl(String publicBaseUrl) {
		this.publicBaseUrl = publicBaseUrl;
	}

	public Duration getVerificationTokenTtl() {
		return verificationTokenTtl;
	}

	public void setVerificationTokenTtl(Duration verificationTokenTtl) {
		this.verificationTokenTtl = verificationTokenTtl;
	}

	public Gmail getGmail() {
		return gmail;
	}

	public void setGmail(Gmail gmail) {
		this.gmail = gmail;
	}

	public static class Gmail {

		/**
		 * Display name and reply-to label; must match spring.mail.username for Gmail SMTP.
		 */
		private String fromAddress = "";

		public String getFromAddress() {
			return fromAddress;
		}

		public void setFromAddress(String fromAddress) {
			this.fromAddress = fromAddress;
		}

	}

}