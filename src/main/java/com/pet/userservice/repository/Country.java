package com.pet.userservice.repository;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "country")
public class Country {

	@Id
	@Column(length = 2, nullable = false)
	private String code;

	@Column(nullable = false, length = 100)
	private String name;

	@Column(length = 3)
	private String alpha3;

	@Column(nullable = false)
	private Instant syncedAt;

	protected Country() {
	}

	public Country(String code, String name, String alpha3, Instant syncedAt) {
		this.code = code;
		this.name = name;
		this.alpha3 = alpha3;
		this.syncedAt = syncedAt;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getAlpha3() {
		return alpha3;
	}

	public void setAlpha3(String alpha3) {
		this.alpha3 = alpha3;
	}

	public Instant getSyncedAt() {
		return syncedAt;
	}

	public void setSyncedAt(Instant syncedAt) {
		this.syncedAt = syncedAt;
	}

}