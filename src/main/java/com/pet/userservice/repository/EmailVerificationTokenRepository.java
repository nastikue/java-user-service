package com.pet.userservice.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EmailVerificationTokenRepository extends JpaRepository<EmailVerificationToken, Long> {

	@EntityGraph(attributePaths = { "user", "user.address" })
	Optional<EmailVerificationToken> findByTokenAndConsumedFalse(String token);

	@EntityGraph(attributePaths = "user")
	List<EmailVerificationToken> findByConsumedFalseAndUser_EmailIgnoreCase(String email);

	@Modifying
	@Query("update EmailVerificationToken t set t.consumed = true where t.user.id = :userId and t.consumed = false")
	void consumeActiveTokensForUser(@Param("userId") Long userId);

}