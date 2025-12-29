package com.dsaprep.api.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entity representing a solution approach for a question
 * A question can have multiple solutions (brute force, optimal, etc.)
 */
@Entity
@Table(name = "solutions", indexes = {
    @Index(name = "idx_solution_question", columnList = "question_id"),
    @Index(name = "idx_solution_order", columnList = "question_id,approachOrder")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Solution {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @Column(nullable = false, length = 100)
    private String approachName; // "Brute Force", "Optimal", "Two Pointers", etc.

    @Column(nullable = false)
    private Integer approachOrder = 1; // 1, 2, 3 for ordering multiple solutions

    @Column(columnDefinition = "TEXT")
    private String explanation;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String code;

    @Column(nullable = false, length = 50)
    private String language; // java, python, cpp, javascript

    @Column(length = 100)
    private String timeComplexity; // O(n), O(n log n), etc.

    @Column(length = 100)
    private String spaceComplexity; // O(1), O(n), etc.

    @Column(nullable = false)
    private Boolean active = true;
}
