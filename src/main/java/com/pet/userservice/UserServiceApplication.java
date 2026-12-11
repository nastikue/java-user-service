package com.pet.userservice;

import com.pet.userservice.chat.config.ChatProperties;
import com.pet.userservice.config.CountrySyncProperties;
import com.pet.userservice.config.RegistrationProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties({ ChatProperties.class, CountrySyncProperties.class, RegistrationProperties.class })
public class UserServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(UserServiceApplication.class, args);
	}

}