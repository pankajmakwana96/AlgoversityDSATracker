package com.dsaprep.api.repository;

import com.dsaprep.api.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Company entity
 */
@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {

    /**
     * Find company by name
     */
    Optional<Company> findByName(String name);

    /**
     * Find all active companies ordered by display order
     */
    List<Company> findByActiveTrueOrderByDisplayOrderAsc();

    /**
     * Find all companies by active status ordered by display order
     */
    List<Company> findAllByActiveOrderByDisplayOrder(Boolean active);

    /**
     * Search companies by name (case-insensitive, partial match)
     */
    List<Company> findByNameContainingIgnoreCaseAndActiveTrue(String name);

    /**
     * Check if company name exists
     */
    Boolean existsByName(String name);
}
