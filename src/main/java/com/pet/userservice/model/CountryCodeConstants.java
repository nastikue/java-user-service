package com.pet.userservice.model;

/**
 * ISO 3166-1 alpha-2 country code rules. Used by API and persistence validation.
 */
public final class CountryCodeConstants {

	public static final String REGEXP = "^[A-Z]{2}$";

	public static final String MESSAGE = "country must be ISO 3166-1 alpha-2 (two uppercase letters, e.g. UA)";

	public static final int LENGTH = 2;

	private CountryCodeConstants() {
	}

}