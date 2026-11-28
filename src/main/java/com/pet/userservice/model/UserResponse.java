package com.pet.userservice.model;

import java.time.Instant;
import java.time.LocalDate;

// (entity  -> json (mapping)) -> service layer
public record UserResponse(
		Long id,
		String firstName,
		String lastName,
		String email,
		LocalDate birthDate,
		AddressResponse address,
		boolean emailVerified,
		Instant createdAt,
		Instant updatedAt) {
}