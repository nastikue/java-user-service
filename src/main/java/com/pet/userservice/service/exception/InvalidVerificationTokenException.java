package com.pet.userservice.service.exception;

public class InvalidVerificationTokenException extends RuntimeException {

	public InvalidVerificationTokenException() {
		super("Invalid or already used verification token");
	}

}