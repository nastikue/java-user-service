package com.example.userservice.service;

import com.example.userservice.dto.CreateUserRequest;
import com.example.userservice.dto.UpdateUserRequest;
import com.example.userservice.dto.UserResponse;
import com.example.userservice.repository.User;
import com.example.userservice.repository.UserRepository;
import com.example.userservice.service.exception.DuplicateEmailException;
import com.example.userservice.service.exception.UserNotFoundException;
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
				.map(UserResponse::from)
				.toList();
	}

	public UserResponse findById(Long id) {
		return userRepository.findById(id)
				.map(UserResponse::from)
				.orElseThrow(() -> new UserNotFoundException(id));
	}

	@Transactional
	public UserResponse create(CreateUserRequest request) {
		if (userRepository.existsByEmailIgnoreCase(request.email())) {
			throw new DuplicateEmailException(request.email());
		}
		User user = new User(request.name(), request.email());
		return UserResponse.from(userRepository.save(user));
	}

	@Transactional
	public UserResponse update(Long id, UpdateUserRequest request) {
		User user = userRepository.findById(id)
				.orElseThrow(() -> new UserNotFoundException(id));
		if (!user.getEmail().equalsIgnoreCase(request.email())
				&& userRepository.existsByEmailIgnoreCase(request.email())) {
			throw new DuplicateEmailException(request.email());
		}
		user.setName(request.name());
		user.setEmail(request.email());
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