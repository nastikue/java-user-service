package com.example.userservice.user.dto;

import com.example.userservice.user.User;

import java.time.Instant;

public record UserResponse( // (entity  -> json (mapping)) -> service layer
		Long id,
		String name,
		String email,
		Instant createdAt,
		Instant updatedAt) {

	public static UserResponse from(User user) {
		return new UserResponse(
				user.getId(),
				user.getName(),
				user.getEmail(),
				user.getCreatedAt(),
				user.getUpdatedAt());
	}

}