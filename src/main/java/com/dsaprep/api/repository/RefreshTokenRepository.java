package com.dsaprep.api.repository;

import com.dsaprep.api.entity.RefreshToken;
import com.dsaprep.api.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for RefreshToken entity
 */
@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {

    /**
     * Find refresh token by token string
     */
    Optional<RefreshToken> findByToken(String token);

    /**
     * Find refresh token by user
     */
    Optional<RefreshToken> findByUser(User user);

    /**
     * Delete refresh token by user
     */
    @Modifying
    void deleteByUser(User user);

    /**
     * Delete refresh token by token string
     */
    @Modifying
    void deleteByToken(String token);
}
