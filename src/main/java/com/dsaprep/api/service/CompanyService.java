package com.dsaprep.api.service;

import com.dsaprep.api.dto.response.CompanyResponse;
import com.dsaprep.api.entity.Company;
import com.dsaprep.api.exception.ResourceNotFoundException;
import com.dsaprep.api.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for Company management
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;

    /**
     * Get all companies with question counts
     */
    @Cacheable(value = "companies:all", unless = "#result == null || #result.isEmpty()")
    @Transactional(readOnly = true)
    public List<CompanyResponse> getAllCompanies() {
        log.info("Fetching all companies");

        List<Company> companies = companyRepository.findAllByActiveOrderByDisplayOrder(true);

        return companies.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get company by ID
     */
    @Cacheable(value = "companies:detail", key = "#id", unless = "#result == null")
    @Transactional(readOnly = true)
    public CompanyResponse getCompanyById(Long id) {
        log.info("Fetching company by ID: {}", id);

        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with ID: " + id));

        return convertToResponse(company);
    }

    /**
     * Convert Company entity to CompanyResponse DTO
     */
    private CompanyResponse convertToResponse(Company company) {
        // For now, question count is 0 (will be updated when many-to-many relationship is added)
        Long questionCount = 0L;  // TODO: Count from junction table

        return CompanyResponse.builder()
                .id(company.getId())
                .name(company.getName())
                .logoUrl(company.getLogoUrl())
                .displayOrder(company.getDisplayOrder())
                .questionCount(questionCount)
                .build();
    }
}
