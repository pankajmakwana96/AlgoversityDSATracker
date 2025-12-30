package com.dsaprep.api.service;

import com.dsaprep.api.dto.response.ImportResult;
import com.dsaprep.api.entity.*;
import com.dsaprep.api.repository.CompanyRepository;
import com.dsaprep.api.repository.PatternRepository;
import com.dsaprep.api.repository.QuestionRepository;
import com.dsaprep.api.repository.TopicRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for importing questions from Excel file
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ExcelImportService {

    private final QuestionRepository questionRepository;
    private final TopicRepository topicRepository;
    private final PatternRepository patternRepository;
    private final CompanyRepository companyRepository;

    // Excel column indices (0-based)
    private static final int COL_QUESTION = 0;
    private static final int COL_LEETCODE_LINK = 1;
    private static final int COL_TAGS = 2;
    private static final int COL_DIFFICULTY = 3;
    private static final int COL_TOPICS = 7;
    private static final int COL_COMPANIES = 8;

    /**
     * Import questions from Excel file
     */
    @Transactional
    public ImportResult importFromExcel(InputStream excelFile) {
        long startTime = System.currentTimeMillis();

        ImportResult result = ImportResult.builder()
                .success(false)
                .totalRows(0)
                .questionsCreated(0)
                .questionsSkipped(0)
                .topicsCreated(0)
                .patternsCreated(0)
                .companiesCreated(0)
                .importedAt(LocalDateTime.now())
                .build();

        try {
            Workbook workbook = new XSSFWorkbook(excelFile);
            Sheet sheet = workbook.getSheetAt(0);

            log.info("Starting Excel import from sheet: {}", sheet.getSheetName());

            // Skip header row (row 0) and progress row (row 1)
            int totalRows = sheet.getLastRowNum() - 1; // Subtract header and progress row
            result.setTotalRows(totalRows);

            // Track created entities to avoid duplicates
            Map<String, Topic> topicsCache = new HashMap<>();
            Map<String, Pattern> patternsCache = new HashMap<>();
            Map<String, Company> companiesCache = new HashMap<>();

            // Process each row
            for (int rowIndex = 2; rowIndex <= sheet.getLastRowNum(); rowIndex++) {
                Row row = sheet.getRow(rowIndex);
                if (row == null) {
                    continue;
                }

                try {
                    processRow(row, rowIndex, result, topicsCache, patternsCache, companiesCache);
                } catch (Exception e) {
                    String error = String.format("Row %d: %s", rowIndex + 1, e.getMessage());
                    result.addError(error);
                    log.warn("Error processing row {}: {}", rowIndex + 1, e.getMessage());
                }
            }

            workbook.close();

            // Set final statistics
            result.setTopicsCreated(topicsCache.size());
            result.setPatternsCreated(patternsCache.size());
            result.setCompaniesCreated(companiesCache.size());
            result.setSuccess(true);
            result.setMessage(String.format(
                    "Successfully imported %d questions (%d skipped). Created %d topics, %d patterns, %d companies.",
                    result.getQuestionsCreated(),
                    result.getQuestionsSkipped(),
                    result.getTopicsCreated(),
                    result.getPatternsCreated(),
                    result.getCompaniesCreated()
            ));

            long duration = System.currentTimeMillis() - startTime;
            result.setDurationMs(duration);

            log.info("Excel import completed in {}ms: {}", duration, result.getMessage());

        } catch (IOException e) {
            result.setSuccess(false);
            result.setMessage("Failed to read Excel file: " + e.getMessage());
            result.addError("IO Error: " + e.getMessage());
            log.error("Failed to import Excel file", e);
        } catch (Exception e) {
            result.setSuccess(false);
            result.setMessage("Unexpected error during import: " + e.getMessage());
            result.addError("Unexpected error: " + e.getMessage());
            log.error("Unexpected error during Excel import", e);
        }

        return result;
    }

    /**
     * Process a single row from Excel
     */
    private void processRow(Row row, int rowIndex, ImportResult result,
                           Map<String, Topic> topicsCache,
                           Map<String, Pattern> patternsCache,
                           Map<String, Company> companiesCache) {

        // Extract data from row
        String questionTitle = getCellValue(row, COL_QUESTION);
        String leetcodeLink = getCellValue(row, COL_LEETCODE_LINK);
        String tagsStr = getCellValue(row, COL_TAGS);
        String difficultyStr = getCellValue(row, COL_DIFFICULTY);
        String topicsStr = getCellValue(row, COL_TOPICS);
        String companiesStr = getCellValue(row, COL_COMPANIES);

        // Validate required fields
        if (questionTitle == null || questionTitle.trim().isEmpty()) {
            result.addWarning("Row " + (rowIndex + 1) + ": Missing question title, skipping");
            result.setQuestionsSkipped(result.getQuestionsSkipped() + 1);
            return;
        }

        if (difficultyStr == null || difficultyStr.trim().isEmpty()) {
            result.addWarning("Row " + (rowIndex + 1) + ": Missing difficulty for '" + questionTitle + "', skipping");
            result.setQuestionsSkipped(result.getQuestionsSkipped() + 1);
            return;
        }

        // Check if question already exists
        if (questionRepository.findByTitleContainingIgnoreCaseAndIsActiveTrue(questionTitle, org.springframework.data.domain.PageRequest.of(0, 1))
                .getContent().stream().anyMatch(q -> q.getTitle().equalsIgnoreCase(questionTitle))) {
            result.addWarning("Row " + (rowIndex + 1) + ": Question '" + questionTitle + "' already exists, skipping");
            result.setQuestionsSkipped(result.getQuestionsSkipped() + 1);
            return;
        }

        // Parse difficulty
        Difficulty difficulty;
        try {
            difficulty = Difficulty.valueOf(difficultyStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            result.addWarning("Row " + (rowIndex + 1) + ": Invalid difficulty '" + difficultyStr + "' for '" + questionTitle + "', skipping");
            result.setQuestionsSkipped(result.getQuestionsSkipped() + 1);
            return;
        }

        // Get or create pattern
        Pattern pattern = null;
        if (tagsStr != null && !tagsStr.trim().isEmpty()) {
            pattern = getOrCreatePattern(tagsStr.trim(), patternsCache);
        }

        // Get or create topics (multiple)
        Set<Topic> topics = new HashSet<>();
        if (topicsStr != null && !topicsStr.trim().isEmpty()) {
            topics = getOrCreateTopics(topicsStr, topicsCache);
        }

        // Get or create companies (multiple)
        Set<Company> companies = new HashSet<>();
        if (companiesStr != null && !companiesStr.trim().isEmpty()) {
            companies = getOrCreateCompanies(companiesStr, companiesCache);
        }

        // Create question
        Question question = Question.builder()
                .title(questionTitle.trim())
                .externalLink(leetcodeLink != null ? leetcodeLink.trim() : null)
                .difficulty(difficulty)
                .pattern(pattern)
                .topics(topics)
                .companies(companies)
                .isActive(true)
                .build();

        questionRepository.save(question);
        result.setQuestionsCreated(result.getQuestionsCreated() + 1);

        if ((rowIndex - 1) % 50 == 0) {
            log.info("Imported {} questions...", result.getQuestionsCreated());
        }
    }

    /**
     * Get cell value as string
     */
    private String getCellValue(Row row, int columnIndex) {
        Cell cell = row.getCell(columnIndex);
        if (cell == null) {
            return null;
        }

        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            case FORMULA -> cell.getCellFormula();
            default -> null;
        };
    }

    /**
     * Get or create pattern
     */
    private Pattern getOrCreatePattern(String patternName, Map<String, Pattern> cache) {
        String key = patternName.toLowerCase();

        if (cache.containsKey(key)) {
            return cache.get(key);
        }

        // Check if exists in database
        Optional<Pattern> existing = patternRepository.findAll().stream()
                .filter(p -> p.getName().equalsIgnoreCase(patternName))
                .findFirst();

        if (existing.isPresent()) {
            cache.put(key, existing.get());
            return existing.get();
        }

        // Create new pattern
        Pattern pattern = Pattern.builder()
                .name(patternName)
                .description("Imported from Excel")
                .displayOrder(cache.size())
                .active(true)
                .build();

        Pattern saved = patternRepository.save(pattern);
        cache.put(key, saved);

        log.info("Created new pattern: {}", patternName);
        return saved;
    }

    /**
     * Get or create topics (handles comma-separated list)
     */
    private Set<Topic> getOrCreateTopics(String topicsStr, Map<String, Topic> cache) {
        return Arrays.stream(topicsStr.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(topicName -> getOrCreateTopic(topicName, cache))
                .collect(Collectors.toSet());
    }

    /**
     * Get or create a single topic
     */
    private Topic getOrCreateTopic(String topicName, Map<String, Topic> cache) {
        String key = topicName.toLowerCase();

        if (cache.containsKey(key)) {
            return cache.get(key);
        }

        // Check if exists in database
        Optional<Topic> existing = topicRepository.findAll().stream()
                .filter(t -> t.getName().equalsIgnoreCase(topicName))
                .findFirst();

        if (existing.isPresent()) {
            cache.put(key, existing.get());
            return existing.get();
        }

        // Create new topic
        Topic topic = Topic.builder()
                .name(topicName)
                .description("Imported from Excel")
                .displayOrder(cache.size())
                .active(true)
                .build();

        Topic saved = topicRepository.save(topic);
        cache.put(key, saved);

        log.info("Created new topic: {}", topicName);
        return saved;
    }

    /**
     * Get or create companies (handles comma-separated list)
     */
    private Set<Company> getOrCreateCompanies(String companiesStr, Map<String, Company> cache) {
        return Arrays.stream(companiesStr.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(companyName -> getOrCreateCompany(companyName, cache))
                .collect(Collectors.toSet());
    }

    /**
     * Get or create a single company
     */
    private Company getOrCreateCompany(String companyName, Map<String, Company> cache) {
        String key = companyName.toLowerCase();

        if (cache.containsKey(key)) {
            return cache.get(key);
        }

        // Check if exists in database
        Optional<Company> existing = companyRepository.findAll().stream()
                .filter(c -> c.getName().equalsIgnoreCase(companyName))
                .findFirst();

        if (existing.isPresent()) {
            cache.put(key, existing.get());
            return existing.get();
        }

        // Create new company
        Company company = Company.builder()
                .name(companyName)
                .displayOrder(cache.size())
                .active(true)
                .build();

        Company saved = companyRepository.save(company);
        cache.put(key, saved);

        log.info("Created new company: {}", companyName);
        return saved;
    }
}
