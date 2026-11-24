package com.pet.userservice.dto;

import com.pet.userservice.repository.User;

import java.time.Instant;

public record UserResponse(
		Long id,
		String firstName,
		String lastName,
		String email,
		Integer age,
		AddressResponse address,
		Instant createdAt,
		Instant updatedAt) {

	public static UserResponse from(User user) {
		return new UserResponse(
				user.getId(),
				user.getFirstName(),
				user.getLastName(),
				user.getEmail(),
				user.getAge(),
				AddressResponse.from(user.getAddress()),
				user.getCreatedAt(),
				user.getUpdatedAt());
	}

}