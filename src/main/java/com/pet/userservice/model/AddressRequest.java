package com.pet.userservice.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AddressRequest(
		@NotBlank @Size(max = 200) String street,
		@NotBlank @Size(max = 100) String city,
		@Size(max = 100) String stateOrRegion,
		@NotBlank
		@Size(min = PostalCodeFormat.MIN_LENGTH, max = PostalCodeFormat.MAX_LENGTH)
		@Pattern(regexp = PostalCodeFormat.REGEXP, message = PostalCodeFormat.MESSAGE)
		String postalCode,
		@NotBlank
		@Size(min = CountryCodeFormat.LENGTH, max = CountryCodeFormat.LENGTH)
		@Pattern(regexp = CountryCodeFormat.REGEXP, message = CountryCodeFormat.MESSAGE)
		String country) {
}