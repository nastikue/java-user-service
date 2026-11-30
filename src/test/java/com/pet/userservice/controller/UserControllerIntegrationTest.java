package com.pet.userservice.controller;

import com.pet.userservice.repository.EmailVerificationTokenRepository;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class UserControllerIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private EmailVerificationTokenRepository tokenRepository;

	@MockitoBean
	private JavaMailSender javaMailSender;

	@Test
	void createsAndListsUsersAfterEmailConfirmation() throws Exception {
		doAnswer(invocation -> null).when(javaMailSender).send(any(MimeMessage.class));
		doAnswer(invocation -> null).when(javaMailSender).send(any(org.springframework.mail.SimpleMailMessage.class));

		mockMvc.perform(post("/api/users")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "firstName": "Jane",
								  "lastName": "Doe",
								  "email": "jane@example.com",
								  "birthDate": "1994-11-24",
								  "address": {
								    "street": "123 Main St",
								    "city": "Kyiv",
								    "stateOrRegion": "Kyiv Oblast",
								    "postalCode": "01001",
								    "country": "UA"
								  }
								}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.emailVerified", is(false)));

		String token = tokenRepository.findByConsumedFalseAndUser_EmailIgnoreCase("jane@example.com")
				.getFirst()
				.getToken();

		mockMvc.perform(get("/api/auth/confirm").param("token", token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.firstName", is("Jane")))
				.andExpect(jsonPath("$.lastName", is("Doe")))
				.andExpect(jsonPath("$.email", is("jane@example.com")))
				.andExpect(jsonPath("$.emailVerified", is(true)))
				.andExpect(jsonPath("$.birthDate", is("1994-11-24")))
				.andExpect(jsonPath("$.address.city", is("Kyiv")));

		mockMvc.perform(get("/api/users"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].email", hasItem("jane@example.com")));
	}

}