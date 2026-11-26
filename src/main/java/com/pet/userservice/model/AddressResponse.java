package com.pet.userservice.model;

public record AddressResponse(
		Long id,
		String street,
		String city,
		String stateOrRegion,
		String postalCode,
		String countryCode,
		String countryName) {
}