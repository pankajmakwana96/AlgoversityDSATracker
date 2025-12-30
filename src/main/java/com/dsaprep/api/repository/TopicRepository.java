package com.dsaprep.api.repository;

import com.dsaprep.api.entity.Topic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Topic entity
 */
@Repository
public interface TopicRepository extends JpaRepository<Topic, Long> {

    /**
     * Find topic by name
     */
    Optional<Topic> findByName(String name);

    /**
     * Find all active topics ordered by display order
     */
    List<Topic> findByActiveTrueOrderByDisplayOrderAsc();

    /**
     * Find all topics by active status ordered by display order
     */
    List<Topic> findAllByActiveOrderByDisplayOrder(Boolean active);

    /**
     * Check if topic name exists
     */
    Boolean existsByName(String name);
}
