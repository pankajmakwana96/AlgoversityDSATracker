package com.dsaprep.api.entity;

/**
 * Enum representing the status of a user's progress on a question
 */
public enum ProgressStatus {
    NOT_STARTED,   // Question not attempted yet
    IN_PROGRESS,   // Currently working on the question
    SOLVED,        // Successfully solved
    REVISION       // Marked for revision/practice
}
