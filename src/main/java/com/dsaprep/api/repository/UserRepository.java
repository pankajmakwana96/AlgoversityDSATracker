package com.dsaprep.api.repository;

import com.dsaprep.api.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for User entity
 */
@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    /**
     * Find user by email
     */
    Optional<User> findByEmail(String email);

    /**
     * Check if email already exists
     */
    Boolean existsByEmail(String email);

    /**
     * Find user by provider and provider ID (for OAuth2)
     */
    Optional<User> findByProviderAndProviderId(String provider, String providerId);
}
