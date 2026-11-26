package com.pet.userservice.model;

import com.pet.userservice.repository.User;

import java.time.Instant;
import java.time.LocalDate;

public record UserResponse(
		Long id,
		String firstName,
		String lastName,
		String email,
		LocalDate birthDate,
		int age,
		AddressResponse address,
		Instant createdAt,
		Instant updatedAt) {

	public static UserResponse from(User user) {
		return new UserResponse(
				user.getId(),
				user.getFirstName(),
				user.getLastName(),
				user.getEmail(),
				user.getBirthDate(),
				UserAge.fromBirthDate(user.getBirthDate()),
				AddressResponse.from(user.getAddress()),
				user.getCreatedAt(),
				user.getUpdatedAt());
	}

}