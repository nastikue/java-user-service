package com.pet.userservice.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.countries")
public class CountrySyncProperties {

	private String apiUrl;

	private final Sync sync = new Sync();

	public String getApiUrl() {
		return apiUrl;
	}

	public void setApiUrl(String apiUrl) {
		this.apiUrl = apiUrl;
	}

	public Sync getSync() {
		return sync;
	}

	public static class Sync {

		private boolean onStartup = true;

		private boolean scheduleEnabled = true;

		private String scheduleCron;

		public boolean isOnStartup() {
			return onStartup;
		}

		public void setOnStartup(boolean onStartup) {
			this.onStartup = onStartup;
		}

		public boolean isScheduleEnabled() {
			return scheduleEnabled;
		}

		public void setScheduleEnabled(boolean scheduleEnabled) {
			this.scheduleEnabled = scheduleEnabled;
		}

		public String getScheduleCron() {
			return scheduleCron;
		}

		public void setScheduleCron(String scheduleCron) {
			this.scheduleCron = scheduleCron;
		}

	}

}