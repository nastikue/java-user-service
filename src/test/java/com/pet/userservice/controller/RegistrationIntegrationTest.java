package com.pet.userservice.controller;

import com.pet.userservice.repository.EmailVerificationTokenRepository;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RegistrationIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private EmailVerificationTokenRepository tokenRepository;

	@MockitoBean
	private JavaMailSender javaMailSender;

	@Test
	void registerSendsEmailAndConfirmActivatesUser() throws Exception {
		doAnswer(invocation -> null).when(javaMailSender).send(any(MimeMessage.class));
		doAnswer(invocation -> null).when(javaMailSender).send(any(org.springframework.mail.SimpleMailMessage.class));

		mockMvc.perform(post("/api/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "firstName": "Reg",
								  "lastName": "User",
								  "email": "reg@example.com",
								  "password": "Secret123",
								  "birthDate": "1990-05-15",
								  "address": {
								    "street": "1 Test St",
								    "city": "Kyiv",
								    "stateOrRegion": "Kyiv Oblast",
								    "postalCode": "01001",
								    "country": "UA"
								  }
								}
								"""))
				.andExpect(status().isAccepted())
				.andExpect(jsonPath("$.email", is("reg@example.com")));

		verify(javaMailSender).send(any(org.springframework.mail.SimpleMailMessage.class));

		String token = tokenRepository.findByConsumedFalseAndUser_EmailIgnoreCase("reg@example.com").getFirst().getToken();

		mockMvc.perform(get("/api/auth/confirm").param("token", token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.emailVerified", is(true)))
				.andExpect(jsonPath("$.email", is("reg@example.com")));

		mockMvc.perform(get("/api/users"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].email", is("reg@example.com")))
				.andExpect(jsonPath("$[0].emailVerified", is(true)));
	}

	@Test
	void unconfirmedUserNotListed() throws Exception {
		doAnswer(invocation -> null).when(javaMailSender).send(any(org.springframework.mail.SimpleMailMessage.class));

		mockMvc.perform(post("/api/auth/register")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "firstName": "Pending",
								  "lastName": "User",
								  "email": "pending@example.com",
								  "password": "Secret123",
								  "birthDate": "1990-05-15",
								  "address": {
								    "street": "2 Test St",
								    "city": "Kyiv",
								    "stateOrRegion": "Kyiv Oblast",
								    "postalCode": "01001",
								    "country": "UA"
								  }
								}
								"""))
				.andExpect(status().isAccepted());

		mockMvc.perform(get("/api/users"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(0)));
	}

}