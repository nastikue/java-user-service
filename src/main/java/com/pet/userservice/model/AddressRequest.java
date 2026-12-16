package com.pet.userservice.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AddressRequest(
		@NotBlank @Size(max = 200) String street,
		@NotBlank @Size(max = 100) String city,
		@Size(max = 100) String stateOrRegion,
		@NotBlank
		@Size(min = PostalCodeConstants.MIN_LENGTH, max = PostalCodeConstants.MAX_LENGTH)
		@Pattern(regexp = PostalCodeConstants.REGEXP, message = PostalCodeConstants.MESSAGE)
		String postalCode,
		@NotBlank
		@Size(min = CountryCodeConstants.LENGTH, max = CountryCodeConstants.LENGTH)
		@Pattern(regexp = CountryCodeConstants.REGEXP, message = CountryCodeConstants.MESSAGE)
		String country) {
}