package com.pet.userservice.model;

/**
 * Shared postal code rules (e.g. US ZIP: 5 digits or ZIP+4). Used by API and persistence validation.
 */
// RENAMED to constants
public final class PostalCodeConstants {

	public static final String REGEXP = "^\\d{5}(-\\d{4})?$";

	public static final String MESSAGE = "postalCode must be 5 digits or 5 digits, hyphen, 4 digits";

	public static final int MIN_LENGTH = 5;

	public static final int MAX_LENGTH = 10;

	// private constructor to prevent instantiation
	private PostalCodeConstants() {
	}

}