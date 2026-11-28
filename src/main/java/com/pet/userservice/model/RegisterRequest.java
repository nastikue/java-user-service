package com.pet.userservice.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record RegisterRequest(
		@NotBlank @Size(max = 50) String firstName,
		@NotBlank @Size(max = 50) String lastName,
		@NotBlank @Email String email,
		@NotBlank @Size(min = 8, max = 100) String password,
		@NotNull @PastOrPresent LocalDate birthDate,
		@Valid @NotNull AddressRequest address) {
}