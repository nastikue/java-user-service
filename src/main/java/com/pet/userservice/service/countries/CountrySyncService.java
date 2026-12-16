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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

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
		Map<String, Country> existingByCode = countryRepository.findAll().stream()
				.collect(Collectors.toMap(Country::getCode, Function.identity()));

		List<Country> toSave = new ArrayList<>(payload.size());
		for (RestCountryRecord row : payload) {
			if (row.cca2() == null || row.cca2().isBlank() || row.name() == null || row.name().common() == null) {
				continue;
			}
			String code = row.cca2().toUpperCase();
			String name = row.name().common();
			String alpha3 = row.cca3();

			Country country = existingByCode.get(code);
			if (country == null) {
				country = new Country(code, name, alpha3, syncedAt);
			} else {
				country.setName(name);
				country.setAlpha3(alpha3);
				country.setSyncedAt(syncedAt);
			}
			toSave.add(country);
		}

		for (int offset = 0; offset < toSave.size(); offset += CountrySyncConstants.SAVE_BATCH_SIZE) {
			int end = Math.min(offset + CountrySyncConstants.SAVE_BATCH_SIZE, toSave.size());
			countryRepository.saveAll(toSave.subList(offset, end));
		}

		int count = toSave.size();
		log.info("Synced {} countries from REST Countries ({} batch(es))", count, batchCount(count));
		return count;
	}

	private static int batchCount(int itemCount) {
		if (itemCount == 0) {
			return 0;
		}
		return (itemCount + CountrySyncConstants.SAVE_BATCH_SIZE - 1) / CountrySyncConstants.SAVE_BATCH_SIZE;
	}

}