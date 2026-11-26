package com.pet.userservice.service.exception;

public class InvalidCountryException extends RuntimeException {

	public InvalidCountryException(String countryCode) {
		super("Unknown country code: " + countryCode);
	}

}