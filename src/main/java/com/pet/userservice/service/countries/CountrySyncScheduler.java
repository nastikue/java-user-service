package com.pet.userservice.service.countries;

import com.pet.userservice.config.CountrySyncProperties;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class CountrySyncScheduler {

	private final CountrySyncService countrySyncService;
	private final CountrySyncProperties properties;

	public CountrySyncScheduler(CountrySyncService countrySyncService, CountrySyncProperties properties) {
		this.countrySyncService = countrySyncService;
		this.properties = properties;
	}

	@Scheduled(cron = "${app.countries.sync.schedule-cron:0 0 0 * * *}", zone = "UTC")
	public void syncDaily() {
		if (!properties.getSync().isScheduleEnabled()) {
			return;
		}
		countrySyncService.syncFromRestCountries();
	}

}