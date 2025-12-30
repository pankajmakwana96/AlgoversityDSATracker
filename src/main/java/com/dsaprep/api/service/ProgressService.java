package com.dsaprep.api.service;

import com.dsaprep.api.dto.request.ProgressRequest;
import com.dsaprep.api.dto.response.PagedResponse;
import com.dsaprep.api.dto.response.ProgressDashboardResponse;
import com.dsaprep.api.dto.response.ProgressResponse;
import com.dsaprep.api.dto.response.StreakResponse;
import com.dsaprep.api.entity.*;
import com.dsaprep.api.exception.ResourceNotFoundException;
import com.dsaprep.api.repository.ProgressRepository;
import com.dsaprep.api.repository.QuestionRepository;
import com.dsaprep.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for managing user progress tracking
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProgressService {

    private final ProgressRepository progressRepository;
    private final QuestionRepository questionRepository;
    private final UserRepository userRepository;

    /**
     * Create or update progress for a question
     */
    @Transactional
    @CacheEvict(value = {"progress:user", "progress:dashboard"}, allEntries = true)
    public ProgressResponse createOrUpdateProgress(UUID userId, ProgressRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Question question = questionRepository.findById(request.getQuestionId())
                .orElseThrow(() -> new ResourceNotFoundException("Question", "id", request.getQuestionId()));

        // Find existing progress or create new
        Progress progress = progressRepository.findByUserIdAndQuestionId(userId, request.getQuestionId())
                .orElse(Progress.builder()
                        .user(user)
                        .question(question)
                        .attemptCount(0)
                        .timeSpentSeconds(0L)
                        .build());

        // Update fields
        ProgressStatus oldStatus = progress.getStatus();
        progress.setStatus(request.getStatus());

        // Increment attempt if status changed from NOT_STARTED
        if (oldStatus == ProgressStatus.NOT_STARTED && request.getStatus() != ProgressStatus.NOT_STARTED) {
            progress.incrementAttempt();
        }

        // Add time spent if provided
        if (request.getTimeSpentSeconds() != null && request.getTimeSpentSeconds() > 0) {
            progress.addTimeSpent(request.getTimeSpentSeconds());
        }

        // Mark as solved if status is SOLVED and not already solved
        if (request.getStatus() == ProgressStatus.SOLVED && oldStatus != ProgressStatus.SOLVED) {
            progress.markSolved();
        }

        // Update notes
        if (request.getNotes() != null) {
            progress.setNotes(request.getNotes());
        }

        Progress savedProgress = progressRepository.save(progress);
        log.info("Progress updated for user {} on question {}: {}", userId, request.getQuestionId(), request.getStatus());

        return convertToResponse(savedProgress);
    }

    /**
     * Get all progress for current user with pagination
     */
    @Cacheable(value = "progress:user", key = "#userId + '-' + #page + '-' + #size")
    @Transactional(readOnly = true)
    public PagedResponse<ProgressResponse> getUserProgress(UUID userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "updatedAt"));

        // Get all progress for user
        List<Progress> allProgress = progressRepository.findByUserId(userId);

        // Manual pagination
        int start = page * size;
        int end = Math.min(start + size, allProgress.size());
        List<Progress> pageContent = allProgress.subList(start, end);

        List<ProgressResponse> responses = pageContent.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());

        return PagedResponse.<ProgressResponse>builder()
                .content(responses)
                .currentPage(page)
                .pageSize(size)
                .totalElements((long) allProgress.size())
                .totalPages((int) Math.ceil((double) allProgress.size() / size))
                .isFirst(page == 0)
                .isLast(end >= allProgress.size())
                .hasNext(end < allProgress.size())
                .hasPrevious(page > 0)
                .build();
    }

    /**
     * Get progress for specific question
     */
    @Transactional(readOnly = true)
    public ProgressResponse getProgressByQuestion(UUID userId, Long questionId) {
        Progress progress = progressRepository.findByUserIdAndQuestionId(userId, questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Progress not found for question", "questionId", questionId));
        return convertToResponse(progress);
    }

    /**
     * Get user's progress dashboard with comprehensive statistics
     */
    @Cacheable(value = "progress:dashboard", key = "#userId")
    @Transactional(readOnly = true)
    public ProgressDashboardResponse getDashboard(UUID userId) {
        List<Progress> allProgress = progressRepository.findByUserId(userId);

        // Overall statistics
        long totalQuestions = questionRepository.count();
        long totalSolved = progressRepository.countByUserIdAndStatus(userId, ProgressStatus.SOLVED);
        long totalInProgress = progressRepository.countByUserIdAndStatus(userId, ProgressStatus.IN_PROGRESS);
        long totalRevision = progressRepository.countByUserIdAndStatus(userId, ProgressStatus.REVISION);

        double completionPercentage = totalQuestions > 0
            ? (totalSolved * 100.0) / totalQuestions
            : 0.0;

        // Difficulty statistics
        ProgressDashboardResponse.DifficultyStats difficultyStats = calculateDifficultyStats(userId);

        // Topic progress (top 5 topics by solved count)
        Map<String, Long> topicProgress = calculateTopicProgress(allProgress);

        // Recent activity
        LocalDateTime oneWeekAgo = LocalDateTime.now().minus(7, ChronoUnit.DAYS);
        LocalDateTime oneMonthAgo = LocalDateTime.now().minus(30, ChronoUnit.DAYS);

        long questionsThisWeek = allProgress.stream()
                .filter(p -> p.getLastAttemptAt() != null && p.getLastAttemptAt().isAfter(oneWeekAgo))
                .count();

        long questionsThisMonth = allProgress.stream()
                .filter(p -> p.getLastAttemptAt() != null && p.getLastAttemptAt().isAfter(oneMonthAgo))
                .count();

        // Time tracking
        long totalTimeSpent = progressRepository.getTotalTimeSpent(userId);
        long averageTime = totalSolved > 0 ? totalTimeSpent / totalSolved : 0;

        // Streak calculation
        StreakResponse streak = calculateStreak(userId);

        return ProgressDashboardResponse.builder()
                .totalQuestions(totalQuestions)
                .totalSolved(totalSolved)
                .totalInProgress(totalInProgress)
                .totalMarkedForRevision(totalRevision)
                .completionPercentage(Math.round(completionPercentage * 100.0) / 100.0)
                .difficultyStats(difficultyStats)
                .topicProgress(topicProgress)
                .questionsThisWeek(questionsThisWeek)
                .questionsThisMonth(questionsThisMonth)
                .totalTimeSpentSeconds(totalTimeSpent)
                .averageTimePerQuestion(averageTime)
                .currentStreak(streak.getCurrentStreak())
                .longestStreak(streak.getLongestStreak())
                .build();
    }

    /**
     * Get user's solving streak
     */
    @Transactional(readOnly = true)
    public StreakResponse getStreak(UUID userId) {
        return calculateStreak(userId);
    }

    /**
     * Update existing progress
     */
    @Transactional
    @CacheEvict(value = {"progress:user", "progress:dashboard"}, allEntries = true)
    public ProgressResponse updateProgress(UUID userId, Long progressId, ProgressRequest request) {
        Progress progress = progressRepository.findById(progressId)
                .orElseThrow(() -> new ResourceNotFoundException("Progress", "id", progressId));

        // Verify ownership
        if (!progress.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Progress not found or access denied", "id", progressId);
        }

        // Update fields
        ProgressStatus oldStatus = progress.getStatus();
        progress.setStatus(request.getStatus());

        if (request.getTimeSpentSeconds() != null && request.getTimeSpentSeconds() > 0) {
            progress.addTimeSpent(request.getTimeSpentSeconds());
        }

        if (request.getStatus() == ProgressStatus.SOLVED && oldStatus != ProgressStatus.SOLVED) {
            progress.markSolved();
        } else if (request.getStatus() != ProgressStatus.NOT_STARTED) {
            progress.incrementAttempt();
        }

        if (request.getNotes() != null) {
            progress.setNotes(request.getNotes());
        }

        Progress savedProgress = progressRepository.save(progress);
        return convertToResponse(savedProgress);
    }

    /**
     * Delete progress
     */
    @Transactional
    @CacheEvict(value = {"progress:user", "progress:dashboard"}, allEntries = true)
    public void deleteProgress(UUID userId, Long progressId) {
        Progress progress = progressRepository.findById(progressId)
                .orElseThrow(() -> new ResourceNotFoundException("Progress", "id", progressId));

        // Verify ownership
        if (!progress.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Progress not found or access denied", "id", progressId);
        }

        progressRepository.delete(progress);
        log.info("Progress deleted: id={}, userId={}", progressId, userId);
    }

    // ==================== Private Helper Methods ====================

    /**
     * Calculate difficulty-based statistics
     */
    private ProgressDashboardResponse.DifficultyStats calculateDifficultyStats(UUID userId) {
        List<Progress> solvedProgress = progressRepository.findByUserIdAndStatus(userId, ProgressStatus.SOLVED);

        long easySolved = solvedProgress.stream()
                .filter(p -> p.getQuestion().getDifficulty() == Difficulty.EASY)
                .count();
        long mediumSolved = solvedProgress.stream()
                .filter(p -> p.getQuestion().getDifficulty() == Difficulty.MEDIUM)
                .count();
        long hardSolved = solvedProgress.stream()
                .filter(p -> p.getQuestion().getDifficulty() == Difficulty.HARD)
                .count();

        long easyTotal = questionRepository.countByDifficultyAndIsActiveTrue(Difficulty.EASY);
        long mediumTotal = questionRepository.countByDifficultyAndIsActiveTrue(Difficulty.MEDIUM);
        long hardTotal = questionRepository.countByDifficultyAndIsActiveTrue(Difficulty.HARD);

        return ProgressDashboardResponse.DifficultyStats.builder()
                .easySolved(easySolved)
                .easyTotal(easyTotal)
                .mediumSolved(mediumSolved)
                .mediumTotal(mediumTotal)
                .hardSolved(hardSolved)
                .hardTotal(hardTotal)
                .build();
    }

    /**
     * Calculate topic progress (top 5 topics)
     * Since questions can have multiple topics, we count each topic separately
     */
    private Map<String, Long> calculateTopicProgress(List<Progress> allProgress) {
        return allProgress.stream()
                .filter(p -> p.getStatus() == ProgressStatus.SOLVED)
                .flatMap(p -> p.getQuestion().getTopics().stream())
                .collect(Collectors.groupingBy(
                        Topic::getName,
                        Collectors.counting()
                ))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(5)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new
                ));
    }

    /**
     * Calculate user's solving streak
     */
    private StreakResponse calculateStreak(UUID userId) {
        List<Progress> solvedProgress = progressRepository.findByUserIdAndStatus(userId, ProgressStatus.SOLVED);

        if (solvedProgress.isEmpty()) {
            return StreakResponse.builder()
                    .currentStreak(0)
                    .longestStreak(0)
                    .solvedToday(false)
                    .daysUntilStreakBreak(1)
                    .build();
        }

        // Get unique solve dates sorted descending
        List<LocalDate> solveDates = solvedProgress.stream()
                .map(p -> p.getFirstSolvedAt().toLocalDate())
                .distinct()
                .sorted(Comparator.reverseOrder())
                .collect(Collectors.toList());

        LocalDate today = LocalDate.now();
        LocalDate lastSolved = solveDates.get(0);
        boolean solvedToday = lastSolved.equals(today);

        // Calculate current streak
        int currentStreak = 0;
        LocalDate checkDate = today;

        for (LocalDate solveDate : solveDates) {
            if (solveDate.equals(checkDate) || solveDate.equals(checkDate.minusDays(1))) {
                currentStreak++;
                checkDate = solveDate.minusDays(1);
            } else {
                break;
            }
        }

        // Calculate longest streak
        int longestStreak = 0;
        int tempStreak = 1;

        for (int i = 0; i < solveDates.size() - 1; i++) {
            long daysBetween = ChronoUnit.DAYS.between(solveDates.get(i + 1), solveDates.get(i));
            if (daysBetween <= 1) {
                tempStreak++;
            } else {
                longestStreak = Math.max(longestStreak, tempStreak);
                tempStreak = 1;
            }
        }
        longestStreak = Math.max(longestStreak, tempStreak);

        int daysUntilBreak = solvedToday ? 0 : 1;

        return StreakResponse.builder()
                .currentStreak(currentStreak)
                .longestStreak(longestStreak)
                .lastSolvedDate(lastSolved)
                .solvedToday(solvedToday)
                .daysUntilStreakBreak(daysUntilBreak)
                .build();
    }

    /**
     * Convert Progress entity to ProgressResponse DTO
     */
    private ProgressResponse convertToResponse(Progress progress) {
        return ProgressResponse.builder()
                .id(progress.getId())
                .questionId(progress.getQuestion().getId())
                .questionTitle(progress.getQuestion().getTitle())
                .questionDifficulty(progress.getQuestion().getDifficulty())
                .status(progress.getStatus())
                .attemptCount(progress.getAttemptCount())
                .timeSpentSeconds(progress.getTimeSpentSeconds())
                .firstSolvedAt(progress.getFirstSolvedAt())
                .lastAttemptAt(progress.getLastAttemptAt())
                .notes(progress.getNotes())
                .createdAt(progress.getCreatedAt())
                .updatedAt(progress.getUpdatedAt())
                .build();
    }
}
