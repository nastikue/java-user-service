package com.pet.userservice.service.countries;

import com.pet.userservice.config.CountrySyncProperties;
import com.pet.userservice.repository.Country;
import com.pet.userservice.repository.CountryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.List;

@Service
public class CountrySyncService {

	private static final Logger log = LoggerFactory.getLogger(CountrySyncService.class);

	private final CountryRepository countryRepository;
	private final RestClient restClient;
	private final CountrySyncProperties properties;

	public CountrySyncService(
			CountryRepository countryRepository,
			RestClient.Builder restClientBuilder,
			CountrySyncProperties properties) {
		this.countryRepository = countryRepository;
		this.properties = properties;
		this.restClient = restClientBuilder.build();
	}

	@Transactional
	public int syncFromRestCountries() {
		List<RestCountryRecord> payload = restClient.get()
				.uri(properties.getApiUrl())
				.retrieve()
				.body(new ParameterizedTypeReference<>() {
				});
		if (payload == null || payload.isEmpty()) {
			log.warn("REST Countries returned no data");
			return 0;
		}
		Instant syncedAt = Instant.now();
		int count = 0;
		for (RestCountryRecord row : payload) {
			if (row.cca2() == null || row.cca2().isBlank() || row.name() == null || row.name().common() == null) {
				continue;
			}
			String code = row.cca2().toUpperCase();
			Country country = countryRepository.findById(code).orElse(null);
			if (country == null) {
				country = new Country(code, row.name().common(), row.cca3(), syncedAt);
			} else {
				country.setName(row.name().common());
				country.setAlpha3(row.cca3());
				country.setSyncedAt(syncedAt);
			}
			countryRepository.save(country);
			count++;
		}
		log.info("Synced {} countries from REST Countries", count);
		return count;
	}

}