package com.pet.userservice.controller;

import com.pet.userservice.model.RegisterRequest;
import com.pet.userservice.model.RegistrationAcceptedResponse;
import com.pet.userservice.model.UserResponse;
import com.pet.userservice.service.registration.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final RegistrationService registrationService;

	public AuthController(RegistrationService registrationService) {
		this.registrationService = registrationService;
	}

	@PostMapping("/register")
	@ResponseStatus(HttpStatus.ACCEPTED)
	public RegistrationAcceptedResponse register(@Valid @RequestBody RegisterRequest request) {
		return registrationService.register(request);
	}

	@GetMapping("/confirm")
	public UserResponse confirm(@RequestParam String token) {
		return registrationService.confirmEmail(token);
	}

}