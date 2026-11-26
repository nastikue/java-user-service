package com.pet.userservice.service;

import com.pet.userservice.model.AddressRequest;
import com.pet.userservice.repository.CountryRepository;
import com.pet.userservice.service.exception.InvalidCountryException;
import org.springframework.stereotype.Service;

@Service
public class CountryValidationService {

	private final CountryRepository countryRepository;

	public CountryValidationService(CountryRepository countryRepository) {
		this.countryRepository = countryRepository;
	}

	public void requireKnownCountry(AddressRequest address) {
		String code = address.country().toUpperCase();
		if (!countryRepository.existsById(code)) {
			throw new InvalidCountryException(code);
		}
	}

}