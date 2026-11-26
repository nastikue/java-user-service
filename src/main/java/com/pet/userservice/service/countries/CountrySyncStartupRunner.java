package com.pet.userservice.service.countries;

import com.pet.userservice.config.CountrySyncProperties;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class CountrySyncStartupRunner implements ApplicationRunner {

	private final CountrySyncService countrySyncService;
	private final CountrySyncProperties properties;

	public CountrySyncStartupRunner(CountrySyncService countrySyncService, CountrySyncProperties properties) {
		this.countrySyncService = countrySyncService;
		this.properties = properties;
	}

	@Override
	public void run(ApplicationArguments args) {
		if (properties.getSync().isOnStartup()) {
			countrySyncService.syncFromRestCountries();
		}
	}

}