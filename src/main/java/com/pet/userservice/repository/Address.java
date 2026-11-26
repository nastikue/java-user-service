package com.pet.userservice.repository;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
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
	@Size(max = 10)
	@Column(nullable = false, length = 10)
	private String postalCode;
	// add regexp (5?+-)

	@NotBlank
	@Size(max = 100)
	@Column(nullable = false, length = 100)
	private String country;
	// additional list table with countries
	// schedule job that at 0:0 UTC make sync with external service (test - timer in 3 min)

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