package com.pet.userservice.service;

import com.pet.userservice.model.AddressRequest;
import com.pet.userservice.model.AddressResponse;
import com.pet.userservice.model.CreateUserRequest;
import com.pet.userservice.model.UpdateUserRequest;
import com.pet.userservice.model.UserAge;
import com.pet.userservice.model.UserResponse;
import com.pet.userservice.repository.Address;
import com.pet.userservice.repository.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

	public User toNewUser(CreateUserRequest request) {
		return new User(
				request.firstName(),
				request.lastName(),
				request.email(),
				request.birthDate(),
				toNewAddress(request.address()));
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
				UserAge.fromBirthDate(user.getBirthDate()),
				toAddressResponse(user.getAddress()),
				user.getCreatedAt(),
				user.getUpdatedAt());
	}

	private Address toNewAddress(AddressRequest request) {
		return new Address(
				request.street(),
				request.city(),
				request.stateOrRegion(),
				request.postalCode(),
				request.country());
	}

	private void applyAddress(AddressRequest request, Address address) {
		address.setStreet(request.street());
		address.setCity(request.city());
		address.setStateOrRegion(request.stateOrRegion());
		address.setPostalCode(request.postalCode());
		address.setCountry(request.country());
	}

	private AddressResponse toAddressResponse(Address address) {
		return new AddressResponse(
				address.getId(),
				address.getStreet(),
				address.getCity(),
				address.getStateOrRegion(),
				address.getPostalCode(),
				address.getCountry());
	}

}