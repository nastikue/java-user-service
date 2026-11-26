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
	private final UserMapper userMapper;
	private final CountryValidationService countryValidationService;

	public UserService(
			UserRepository userRepository,
			UserMapper userMapper,
			CountryValidationService countryValidationService) {
		this.userRepository = userRepository;
		this.userMapper = userMapper;
		this.countryValidationService = countryValidationService;
	}

	public List<UserResponse> findAll() {
		return userRepository.findAll().stream()
				.map(userMapper::toResponse) //  user -> userMapper.toResponse(user)
				.toList();
	}

	public UserResponse findById(Long id) {
		return userRepository.findById(id)
				.map(userMapper::toResponse)
				.orElseThrow(() -> new UserNotFoundException(id));
	}

	// @fixed: wrong approach; service level mediator (not ok that controller knows about repository and vice versa)
	@Transactional
	public UserResponse create(CreateUserRequest userData) { // renaming (not a simple request)
		if (userRepository.existsByEmailIgnoreCase(userData.email())) {
			throw new DuplicateEmailException(userData.email());
		}
		countryValidationService.requireKnownCountry(userData.address());
		User user = userMapper.toNewUser(userData);
		User saved = userRepository.save(user);
		return userMapper.toResponse(saved);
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