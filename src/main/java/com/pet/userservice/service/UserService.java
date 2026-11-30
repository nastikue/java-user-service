package com.pet.userservice.service;

import com.pet.userservice.model.CreateUserRequest;
import com.pet.userservice.model.UpdateUserRequest;
import com.pet.userservice.model.UserResponse;
import com.pet.userservice.repository.User;
import com.pet.userservice.repository.UserRepository;
import com.pet.userservice.service.exception.DuplicateEmailException;
import com.pet.userservice.service.exception.UserNotFoundException;
import com.pet.userservice.service.registration.EmailVerificationWorkflow;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class UserService {

	private final UserRepository userRepository;
	private final UserMapper userMapper;
	private final CountryValidationService countryValidationService;
	private final EmailVerificationWorkflow emailVerificationWorkflow;

	public UserService(
			UserRepository userRepository,
			UserMapper userMapper,
			CountryValidationService countryValidationService,
			EmailVerificationWorkflow emailVerificationWorkflow) {
		this.userRepository = userRepository;
		this.userMapper = userMapper;
		this.countryValidationService = countryValidationService;
		this.emailVerificationWorkflow = emailVerificationWorkflow;
	}

	public List<UserResponse> findAll() {
		return userRepository.findAllByEmailVerifiedTrue().stream()
				.map(userMapper::toResponse)
				.toList();
	}

	public UserResponse findById(Long id) {
		return userRepository.findByIdAndEmailVerifiedTrue(id)
				.map(userMapper::toResponse)
				.orElseThrow(() -> new UserNotFoundException(id));
	}

	// @fixed: wrong approach; service level mediator (not ok that controller knows about repository and vice versa)
	@Transactional
	public UserResponse create(CreateUserRequest userData) {
		countryValidationService.requireKnownCountry(userData.address());

		User existing = userRepository.findByEmailIgnoreCase(userData.email()).orElse(null);
		if (existing != null && existing.isEmailVerified()) {
			throw new DuplicateEmailException(userData.email());
		}

		User user;
		if (existing == null) {
			user = userRepository.save(userMapper.toNewUser(userData));
		} else {
			userMapper.applyCreateOverwrite(existing, userData);
			user = existing;
		}

		emailVerificationWorkflow.requestVerification(user);
		return userMapper.toResponse(user);
	}

	// optimistic / pessimistic locking
	@Transactional
	public UserResponse update(Long id, UpdateUserRequest userData) {
		User user = userRepository.findById(id)
				.orElseThrow(() -> new UserNotFoundException(id));
		if (!user.getEmail().equalsIgnoreCase(userData.email())
				&& userRepository.existsByEmailIgnoreCase(userData.email())) {
			throw new DuplicateEmailException(userData.email());
		}
		countryValidationService.requireKnownCountry(userData.address());
		userMapper.applyUpdate(user, userData);
		return userMapper.toResponse(user);
	}

	@Transactional
	public void delete(Long id) {
		if (!userRepository.existsById(id)) {
			throw new UserNotFoundException(id);
		}
		userRepository.deleteById(id);
	}

}