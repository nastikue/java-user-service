package com.pet.userservice.service.countries;

import com.pet.userservice.config.CountrySyncProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class CountrySyncStartupRunner implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(CountrySyncStartupRunner.class);

	private final CountrySyncService countrySyncService;
	private final CountrySyncProperties properties;

	public CountrySyncStartupRunner(CountrySyncService countrySyncService, CountrySyncProperties properties) {
		this.countrySyncService = countrySyncService;
		this.properties = properties;
	}

	@Override
	public void run(ApplicationArguments args) {
		if (!properties.getSync().isOnStartup()) {
			return;
		}
		try {
			countrySyncService.syncFromRestCountries();
		} catch (Exception ex) {
			log.error("Country sync on startup failed; fix network/API or seed country table manually", ex);
		}
	}

}