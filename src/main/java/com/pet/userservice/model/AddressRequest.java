package com.pet.userservice.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AddressRequest(
		@NotBlank @Size(max = 200) String street,
		@NotBlank @Size(max = 100) String city,
		@Size(max = 100) String stateOrRegion,
		@NotBlank @Size(max = 20) String postalCode,
		@NotBlank @Size(max = 100) String country) {
}