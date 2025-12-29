package com.dsaprep.api.repository;

import com.dsaprep.api.entity.Progress;
import com.dsaprep.api.entity.ProgressStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Progress entity
 */
@Repository
public interface ProgressRepository extends JpaRepository<Progress, Long> {

    /**
     * Find progress by user and question
     */
    Optional<Progress> findByUserIdAndQuestionId(UUID userId, Long questionId);

    /**
     * Find all progress for a user
     */
    List<Progress> findByUserId(UUID userId);

    /**
     * Find progress by user and status
     */
    List<Progress> findByUserIdAndStatus(UUID userId, ProgressStatus status);

    /**
     * Count progress by user and status
     */
    Long countByUserIdAndStatus(UUID userId, ProgressStatus status);

    /**
     * Count total questions attempted by user (status != NOT_STARTED)
     */
    @Query("SELECT COUNT(p) FROM Progress p WHERE p.user.id = :userId AND p.status != 'NOT_STARTED'")
    Long countAttemptedQuestions(@Param("userId") UUID userId);

    /**
     * Get total time spent by user (in seconds)
     */
    @Query("SELECT COALESCE(SUM(p.timeSpentSeconds), 0) FROM Progress p WHERE p.user.id = :userId")
    Long getTotalTimeSpent(@Param("userId") UUID userId);

    /**
     * Check if progress exists for user and question
     */
    Boolean existsByUserIdAndQuestionId(UUID userId, Long questionId);
}
