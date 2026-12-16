package com.pet.userservice.repository;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import com.pet.userservice.model.CountryCodeConstants;
import com.pet.userservice.model.PostalCodeConstants;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// Rows are owned by User (FK address_id). Loaded eagerly only where UserRepository applies @EntityGraph("address").
@Entity
@Table(name = "user_address")
public class Address {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank
	@Size(max = 200)
	@Column(nullable = false, length = 200)
	private String street;

	@NotBlank
	@Size(max = 100)
	@Column(nullable = false, length = 100)
	private String city;

	@Size(max = 100)
	@Column(length = 100)
	private String stateOrRegion;

	@NotBlank
	@Size(min = PostalCodeConstants.MIN_LENGTH, max = PostalCodeConstants.MAX_LENGTH)
	@Pattern(regexp = PostalCodeConstants.REGEXP, message = PostalCodeConstants.MESSAGE)
	@Column(nullable = false, length = PostalCodeConstants.MAX_LENGTH)
	private String postalCode;
	// @added: regexp (5?+-): ^\d{5}(-\d{4})?$ — 5 digits or ZIP+4 (length up to 10)
	/*
	**************************************************************
	Example subset of global postal code regex patterns
	**************************************************************
	POSTAL_CODE_REGEX = {
	"US": r"^\d{5}(-\d{4})?$", # 12345 or 12345-6789
	"CA": r"^[ABCEGHJKLMNPRSTVXY]\d[ABCEGHJ-NPRSTV-Z]\s?\d[ABCEGHJ-NPRSTV-Z]\d$", # A1A 1A1
	"GB": r"^[A-Z]{1,2}\d[A-Z\d]?\s?\d[A-Z]{2}$", # SW1A 1AA
	"DE": r"^\d{5}$", # 12345
	"FR": r"^\d{2}\s?\d{3}$", # 75001 or 75 001
	"IN": r"^[1-9]\d{5}$", # 110001
	"AU": r"^\d{4}$", # 2000
	"NL": r"^\d{4}\s?[A-Z]{2}$" # 1234 AB
	}
	*/

	@NotBlank
	@Size(min = CountryCodeConstants.LENGTH, max = CountryCodeConstants.LENGTH)
	@Column(nullable = false, length = CountryCodeConstants.LENGTH)
	private String country;
	// additional list table with countries
	// schedule job that at 0:0 UTC make sync with external service (test - timer in 3 min); source: REST Countries

	protected Address() {
	}

	public Address(String street, String city, String stateOrRegion, String postalCode, String country) {
		this.street = street;
		this.city = city;
		this.stateOrRegion = stateOrRegion;
		this.postalCode = postalCode;
		this.country = country;
	}

	public Long getId() {
		return id;
	}

	public String getStreet() {
		return street;
	}

	public void setStreet(String street) {
		this.street = street;
	}

	public String getCity() {
		return city;
	}

	public void setCity(String city) {
		this.city = city;
	}

	public String getStateOrRegion() {
		return stateOrRegion;
	}

	public void setStateOrRegion(String stateOrRegion) {
		this.stateOrRegion = stateOrRegion;
	}

	public String getPostalCode() {
		return postalCode;
	}

	public void setPostalCode(String postalCode) {
		this.postalCode = postalCode;
	}

	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

}