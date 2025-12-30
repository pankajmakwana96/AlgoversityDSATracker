package com.dsaprep.api.controller;

import com.dsaprep.api.dto.response.ApiResponse;
import com.dsaprep.api.dto.response.ImportResult;
import com.dsaprep.api.service.ExcelImportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

/**
 * REST Controller for admin operations
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@Tag(name = "Admin", description = "Administrative operations (requires ADMIN role)")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final ExcelImportService excelImportService;

    /**
     * Import questions from uploaded Excel file
     */
    @PostMapping(value = "/import/excel", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(
        summary = "Import questions from Excel file",
        description = "Upload an Excel file (.xlsx) to import questions with topics, patterns, and companies. " +
                     "Requires ADMIN role. The Excel file should have columns: Question, LeetCode Link, Tags, " +
                     "Difficulty, Topics, Companies."
    )
    public ResponseEntity<ApiResponse<ImportResult>> importFromExcel(
            @RequestParam("file") MultipartFile file) {

        log.info("Admin import request received: filename={}, size={} bytes",
                file.getOriginalFilename(), file.getSize());

        // Validate file
        if (file.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("File is empty", "EMPTY_FILE"));
        }

        if (!file.getOriginalFilename().endsWith(".xlsx")) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Only .xlsx files are supported", "INVALID_FILE_TYPE"));
        }

        try (InputStream inputStream = file.getInputStream()) {
            ImportResult result = excelImportService.importFromExcel(inputStream);

            if (result.getSuccess()) {
                return ResponseEntity.status(HttpStatus.CREATED)
                        .body(ApiResponse.success("Import completed successfully", result));
            } else {
                return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT)
                        .body(ApiResponse.success("Import completed with errors", result));
            }

        } catch (IOException e) {
            log.error("Failed to read uploaded Excel file", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to read Excel file: " + e.getMessage(), "IO_ERROR"));
        } catch (Exception e) {
            log.error("Unexpected error during import", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Import failed: " + e.getMessage(), "IMPORT_ERROR"));
        }
    }

    /**
     * Import questions from the default Excel file in resources/static
     */
    @PostMapping("/import/default")
    @Operation(
        summary = "Import from default Excel file",
        description = "Import questions from the default Excel file (Interview_Prep_Sheet_Complete.xlsx) " +
                     "located in resources/static. This is a convenience endpoint for loading initial data. " +
                     "Requires ADMIN role."
    )
    public ResponseEntity<ApiResponse<ImportResult>> importFromDefaultFile() {

        log.info("Admin import from default file requested");

        try {
            ClassPathResource resource = new ClassPathResource("static/Interview_Prep_Sheet_Complete.xlsx");

            if (!resource.exists()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error(
                                "Default Excel file not found at: static/Interview_Prep_Sheet_Complete.xlsx",
                                "FILE_NOT_FOUND"
                        ));
            }

            try (InputStream inputStream = resource.getInputStream()) {
                ImportResult result = excelImportService.importFromExcel(inputStream);

                if (result.getSuccess()) {
                    return ResponseEntity.status(HttpStatus.CREATED)
                            .body(ApiResponse.success("Import from default file completed successfully", result));
                } else {
                    return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT)
                            .body(ApiResponse.success("Import completed with errors", result));
                }
            }

        } catch (IOException e) {
            log.error("Failed to read default Excel file", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to read default Excel file: " + e.getMessage(), "IO_ERROR"));
        } catch (Exception e) {
            log.error("Unexpected error during import", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Import failed: " + e.getMessage(), "IMPORT_ERROR"));
        }
    }
}
