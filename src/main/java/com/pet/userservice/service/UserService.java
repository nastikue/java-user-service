package com.pet.userservice.service;

import com.pet.userservice.model.CreateUserRequest;
import com.pet.userservice.model.UpdateUserRequest;
import com.pet.userservice.model.UserResponse;
import com.pet.userservice.repository.User;
import com.pet.userservice.repository.UserRepository;
import com.pet.userservice.service.exception.DuplicateEmailException;
import com.pet.userservice.service.exception.UserNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class UserService {

	private final UserRepository userRepository;

	public UserService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	public List<UserResponse> findAll() {
		return userRepository.findAll().stream()
				.map(UserResponse::from) //  user -> UserResponse.from(user)
				.toList();
	}

	public UserResponse findById(Long id) {
		return userRepository.findById(id)
				.map(UserResponse::from)
				.orElseThrow(() -> new UserNotFoundException(id));
	}

	@Transactional
	public UserResponse create(CreateUserRequest request) { // renaming (not a simple request)
		if (userRepository.existsByEmailIgnoreCase(request.email())) {
			throw new DuplicateEmailException(request.email());
		}
		User user = new User(
				request.firstName(),
				request.lastName(),
				request.email(),
				request.birthDate(),
				request.address().toEntity());
		return UserResponse.from(userRepository.save(user)); // wrong approach; service level mediator (not ok that controller knows about repository and vice versa)
	}

	// optimistic / pessimistic locking - read
	@Transactional
	public UserResponse update(Long id, UpdateUserRequest request) {
		User user = userRepository.findById(id)
				.orElseThrow(() -> new UserNotFoundException(id));
		if (!user.getEmail().equalsIgnoreCase(request.email())
				&& userRepository.existsByEmailIgnoreCase(request.email())) {
			throw new DuplicateEmailException(request.email());
		}
		user.setFirstName(request.firstName());
		user.setLastName(request.lastName());
		user.setEmail(request.email());
		user.setBirthDate(request.birthDate());
		request.address().applyTo(user.getAddress());
		return UserResponse.from(user);
	}

	@Transactional
	public void delete(Long id) {
		if (!userRepository.existsById(id)) {
			throw new UserNotFoundException(id);
		}
		userRepository.deleteById(id);
	}

}