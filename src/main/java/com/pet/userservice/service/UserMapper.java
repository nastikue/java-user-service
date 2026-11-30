package com.pet.userservice.service;

import com.pet.userservice.model.AddressRequest;
import com.pet.userservice.model.AddressResponse;
import com.pet.userservice.model.CreateUserRequest;
import com.pet.userservice.model.RegisterRequest;
import com.pet.userservice.model.UpdateUserRequest;
import com.pet.userservice.model.UserResponse;
import com.pet.userservice.repository.Address;
import com.pet.userservice.repository.CountryRepository;
import com.pet.userservice.repository.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

	private final CountryRepository countryRepository;

	public UserMapper(CountryRepository countryRepository) {
		this.countryRepository = countryRepository;
	}

	public User toNewUser(CreateUserRequest request) {
		return new User(
				request.firstName(),
				request.lastName(),
				request.email(),
				request.birthDate(),
				toNewAddress(request.address()));
	}

	public void applyCreateOverwrite(User user, CreateUserRequest request) {
		user.setFirstName(request.firstName());
		user.setLastName(request.lastName());
		user.setEmail(request.email());
		user.setBirthDate(request.birthDate());
		user.setEmailVerified(false);
		applyAddress(request.address(), user.getAddress());
	}

	public User toNewRegisteredUser(RegisterRequest request, String passwordHash) {
		User user = new User(
				request.firstName(),
				request.lastName(),
				request.email(),
				request.birthDate(),
				toNewAddress(request.address()));
		user.setPasswordHash(passwordHash);
		user.setEmailVerified(false);
		return user;
	}

	public void applyRegistrationUpdate(User user, RegisterRequest request, String passwordHash) {
		user.setFirstName(request.firstName());
		user.setLastName(request.lastName());
		user.setEmail(request.email());
		user.setBirthDate(request.birthDate());
		user.setPasswordHash(passwordHash);
		user.setEmailVerified(false);
		applyAddress(request.address(), user.getAddress());
	}

	public void applyUpdate(User user, UpdateUserRequest request) {
		user.setFirstName(request.firstName());
		user.setLastName(request.lastName());
		user.setEmail(request.email());
		user.setBirthDate(request.birthDate());
		applyAddress(request.address(), user.getAddress());
	}

	public UserResponse toResponse(User user) {
		return new UserResponse(
				user.getId(),
				user.getFirstName(),
				user.getLastName(),
				user.getEmail(),
				user.getBirthDate(),
				toAddressResponse(user.getAddress()),
				user.isEmailVerified(),
				user.getCreatedAt(),
				user.getUpdatedAt());
	}

	private Address toNewAddress(AddressRequest request) {
		return new Address(
				request.street(),
				request.city(),
				request.stateOrRegion(),
				request.postalCode(),
				request.country().toUpperCase());
	}

	private void applyAddress(AddressRequest request, Address address) {
		address.setStreet(request.street());
		address.setCity(request.city());
		address.setStateOrRegion(request.stateOrRegion());
		address.setPostalCode(request.postalCode());
		address.setCountry(request.country().toUpperCase());
	}

	private AddressResponse toAddressResponse(Address address) {
		String code = address.getCountry();
		String name = countryRepository.findById(code)
				.map(c -> c.getName())
				.orElse(code);
		return new AddressResponse(
				address.getId(),
				address.getStreet(),
				address.getCity(),
				address.getStateOrRegion(),
				address.getPostalCode(),
				code,
				name);
	}

}