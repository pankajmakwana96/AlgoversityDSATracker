package com.dsaprep.api.repository;

import com.dsaprep.api.entity.Pattern;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Pattern entity
 */
@Repository
public interface PatternRepository extends JpaRepository<Pattern, Long> {

    /**
     * Find pattern by name
     */
    Optional<Pattern> findByName(String name);

    /**
     * Find all active patterns ordered by display order
     */
    List<Pattern> findByActiveTrueOrderByDisplayOrderAsc();

    /**
     * Check if pattern name exists
     */
    Boolean existsByName(String name);
}
