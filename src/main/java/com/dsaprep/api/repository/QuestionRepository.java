package com.dsaprep.api.repository;

import com.dsaprep.api.entity.Difficulty;
import com.dsaprep.api.entity.Question;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository interface for Question entity
 * Uses JpaSpecificationExecutor for complex filtering
 */
@Repository
public interface QuestionRepository extends JpaRepository<Question, Long>, JpaSpecificationExecutor<Question> {

    /**
     * Find all active questions with pagination
     */
    Page<Question> findByIsActiveTrueOrderByCreatedAtDesc(Pageable pageable);

    /**
     * Find all active questions sorted by pattern display order, then by difficulty
     */
    @Query("SELECT q FROM Question q LEFT JOIN q.pattern p WHERE q.isActive = true " +
           "ORDER BY COALESCE(p.displayOrder, 999), q.difficulty, q.id")
    Page<Question> findAllActiveOrderedByPattern(Pageable pageable);

    /**
     * Find questions by topic (through Many-to-Many relationship)
     */
    @Query("SELECT q FROM Question q JOIN q.topics t WHERE t.id = :topicId AND q.isActive = true")
    Page<Question> findByTopicIdAndIsActiveTrue(@Param("topicId") Long topicId, Pageable pageable);

    /**
     * Find questions by pattern
     */
    Page<Question> findByPatternIdAndIsActiveTrue(Long patternId, Pageable pageable);

    /**
     * Find questions by difficulty
     */
    Page<Question> findByDifficultyAndIsActiveTrue(Difficulty difficulty, Pageable pageable);

    /**
     * Search questions by title
     */
    Page<Question> findByTitleContainingIgnoreCaseAndIsActiveTrue(String keyword, Pageable pageable);

    /**
     * Find questions by company (through Many-to-Many relationship)
     */
    @Query("SELECT q FROM Question q JOIN q.companies c WHERE c.id = :companyId AND q.isActive = true")
    Page<Question> findByCompanyId(@Param("companyId") Long companyId, Pageable pageable);

    /**
     * Count questions by difficulty
     */
    Long countByDifficultyAndIsActiveTrue(Difficulty difficulty);

    /**
     * Count questions by topic (through Many-to-Many relationship)
     */
    @Query("SELECT COUNT(q) FROM Question q JOIN q.topics t WHERE t.id = :topicId AND q.isActive = true")
    Long countByTopicIdAndIsActiveTrue(@Param("topicId") Long topicId);

    /**
     * Count questions by pattern
     */
    Long countByPatternIdAndIsActiveTrue(Long patternId);
}
