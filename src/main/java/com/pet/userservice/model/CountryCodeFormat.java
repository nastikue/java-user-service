package com.pet.userservice.model;

public final class CountryCodeFormat {

	public static final String REGEXP = "^[A-Z]{2}$";

	public static final String MESSAGE = "country must be ISO 3166-1 alpha-2 (two uppercase letters, e.g. UA)";

	public static final int LENGTH = 2;

	private CountryCodeFormat() {
	}

}