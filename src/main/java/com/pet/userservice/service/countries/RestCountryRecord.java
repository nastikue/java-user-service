package com.pet.userservice.service.countries;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RestCountryRecord(
		Name name,
		String cca2,
		String cca3) {

	@JsonIgnoreProperties(ignoreUnknown = true)
	public record Name(String common) {
	}

}