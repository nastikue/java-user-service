package com.pet.userservice.config;

import jakarta.persistence.EntityManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Order(1)
public class UserSchemaBackfillRunner implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(UserSchemaBackfillRunner.class);

	private final EntityManager entityManager;

	public UserSchemaBackfillRunner(EntityManager entityManager) {
		this.entityManager = entityManager;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		try {
			int updated = entityManager.createNativeQuery(
					"UPDATE app_users SET email_verified = FALSE WHERE email_verified IS NULL")
					.executeUpdate();
			if (updated > 0) {
				log.info("Backfilled email_verified=false for {} existing user row(s)", updated);
			}
		} catch (RuntimeException ex) {
			log.debug("Skipping email_verified backfill: {}", ex.getMessage());
		}
	}

}