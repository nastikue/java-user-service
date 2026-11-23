package com.example.userservice.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateUserRequest( // extend: firstName,lastName, email, age, address (separate class - entity)
// when getting list uf users from DB need to understand how many sql queries are needed to get all the data (n+1 problem)
		@NotBlank @Size(max = 100) String name,
		@NotBlank @Email String email) {
}