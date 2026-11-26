package com.pet.userservice.model;

import java.time.Instant;
import java.time.LocalDate;

public record UserResponse( // (entity  -> json (mapping)) -> service layer
		Long id,
		String firstName,
		String lastName,
		String email,
		LocalDate birthDate,
		int age,
		AddressResponse address,
		Instant createdAt,
		Instant updatedAt) {
}