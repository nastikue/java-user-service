package com.pet.userservice.model;

import com.pet.userservice.repository.Address;

public record AddressResponse(
		Long id,
		String street,
		String city,
		String stateOrRegion,
		String postalCode,
		String country) {

	public static AddressResponse from(Address address) {
		return new AddressResponse(
				address.getId(),
				address.getStreet(),
				address.getCity(),
				address.getStateOrRegion(),
				address.getPostalCode(),
				address.getCountry());
	}

}