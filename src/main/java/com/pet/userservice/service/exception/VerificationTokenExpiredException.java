package com.pet.userservice.service.exception;

public class VerificationTokenExpiredException extends RuntimeException {

	public VerificationTokenExpiredException() {
		super("Verification token has expired");
	}

}