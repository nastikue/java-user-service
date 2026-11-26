package com.pet.userservice.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AddressRequest(
		@NotBlank @Size(max = 200) String street,
		@NotBlank @Size(max = 100) String city,
		@Size(max = 100) String stateOrRegion,
		@NotBlank @Size(max = 20) String postalCode,
		@NotBlank @Size(max = 100) String country) {

	public com.pet.userservice.repository.Address toEntity() {
		return new com.pet.userservice.repository.Address(
				street,
				city,
				stateOrRegion,
				postalCode,
				country);
	}

	public void applyTo(com.pet.userservice.repository.Address address) {
		address.setStreet(street);
		address.setCity(city);
		address.setStateOrRegion(stateOrRegion);
		address.setPostalCode(postalCode);
		address.setCountry(country);
	}

}