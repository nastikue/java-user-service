package com.pet.userservice.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
	// EntityGraph: one SQL with JOIN to user_address for list/get endpoints — pairs with LAZY on User.address (avoids N+1).
	@EntityGraph(attributePaths = "address")
	@Override
	List<User> findAll();

	@EntityGraph(attributePaths = "address")
	@Override
	Optional<User> findById(Long id);

	Optional<User> findByEmailIgnoreCase(String email);

	boolean existsByEmailIgnoreCase(String email);

	@EntityGraph(attributePaths = "address")
	List<User> findAllByEmailVerifiedTrue();

	@EntityGraph(attributePaths = "address")
	Optional<User> findByIdAndEmailVerifiedTrue(Long id);

}