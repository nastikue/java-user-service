package com.pet.userservice.support;

import com.pet.userservice.repository.Country;
import com.pet.userservice.repository.CountryRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@Profile("test")
@Order(0)
public class CountryTestSeed implements ApplicationRunner {

	private final CountryRepository countryRepository;

	public CountryTestSeed(CountryRepository countryRepository) {
		this.countryRepository = countryRepository;
	}

	@Override
	public void run(ApplicationArguments args) {
		Instant now = Instant.now();
		seed("UA", "Ukraine", "UKR", now);
		seed("US", "United States", "USA", now);
	}

	private void seed(String code, String name, String alpha3, Instant syncedAt) {
		if (countryRepository.existsById(code)) {
			return;
		}
		countryRepository.save(new Country(code, name, alpha3, syncedAt));
	}

}