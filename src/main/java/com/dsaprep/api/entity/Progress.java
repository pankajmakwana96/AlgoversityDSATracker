package com.dsaprep.api.entity;

import com.dsaprep.api.entity.audit.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entity representing a user's progress on a specific question
 * Tracks attempt count, time spent, status, and personal notes
 */
@Entity
@Table(
    name = "user_progress",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_user_question", columnNames = {"user_id", "question_id"})
    },
    indexes = {
        @Index(name = "idx_progress_user", columnList = "user_id"),
        @Index(name = "idx_progress_question", columnList = "question_id"),
        @Index(name = "idx_progress_status", columnList = "user_id,status")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Progress extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ProgressStatus status = ProgressStatus.NOT_STARTED;

    @Column(nullable = false)
    private Integer attemptCount = 0;

    @Column(nullable = false)
    private Long timeSpentSeconds = 0L; // Total time spent in seconds

    private LocalDateTime firstSolvedAt;

    private LocalDateTime lastAttemptAt;

    @Column(columnDefinition = "TEXT")
    private String notes; // User's personal notes for this question

    // Helper method to increment attempt count
    public void incrementAttempt() {
        this.attemptCount++;
        this.lastAttemptAt = LocalDateTime.now();
    }

    // Helper method to add time spent
    public void addTimeSpent(long seconds) {
        this.timeSpentSeconds += seconds;
    }

    // Helper method to mark as solved
    public void markSolved() {
        this.status = ProgressStatus.SOLVED;
        if (this.firstSolvedAt == null) {
            this.firstSolvedAt = LocalDateTime.now();
        }
        this.lastAttemptAt = LocalDateTime.now();
    }
}
