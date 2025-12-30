package com.dsaprep.api.controller;

import com.dsaprep.api.dto.response.ApiResponse;
import com.dsaprep.api.dto.response.CompanyResponse;
import com.dsaprep.api.service.CompanyService;
import com.dsaprep.api.util.AppConstants;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for Company management
 */
@Slf4j
@RestController
@RequestMapping(AppConstants.API_V1 + "/companies")
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;

    /**
     * Get all companies
     * GET /api/v1/companies
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<CompanyResponse>>> getAllCompanies() {
        log.info("REST request to get all companies");

        List<CompanyResponse> companies = companyService.getAllCompanies();

        return ResponseEntity.ok(
                ApiResponse.<List<CompanyResponse>>builder()
                        .success(true)
                        .data(companies)
                        .message("Companies retrieved successfully")
                        .build()
        );
    }

    /**
     * Get company by ID
     * GET /api/v1/companies/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CompanyResponse>> getCompanyById(@PathVariable Long id) {
        log.info("REST request to get company by ID: {}", id);

        CompanyResponse company = companyService.getCompanyById(id);

        return ResponseEntity.ok(
                ApiResponse.<CompanyResponse>builder()
                        .success(true)
                        .data(company)
                        .message("Company retrieved successfully")
                        .build()
        );
    }
}
