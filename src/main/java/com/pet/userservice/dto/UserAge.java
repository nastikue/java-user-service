package com.pet.userservice.dto;

import java.time.LocalDate;
import java.time.Period;

public final class UserAge {

	private UserAge() {
	}

	public static int fromBirthDate(LocalDate birthDate) {
		return Period.between(birthDate, LocalDate.now()).getYears();
	}

}