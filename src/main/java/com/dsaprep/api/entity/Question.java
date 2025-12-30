package com.dsaprep.api.entity;

import com.dsaprep.api.entity.audit.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Entity representing a DSA interview question
 * Contains problem statement, solutions, and metadata
 */
@Entity
@Table(name = "questions", indexes = {
    @Index(name = "idx_question_title", columnList = "title"),
    @Index(name = "idx_question_difficulty", columnList = "difficulty"),
    @Index(name = "idx_question_active", columnList = "isActive")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Question extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String problemStatement;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Difficulty difficulty;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "question_topics",
        joinColumns = @JoinColumn(name = "question_id"),
        inverseJoinColumns = @JoinColumn(name = "topic_id"),
        indexes = {
            @Index(name = "idx_qt_question", columnList = "question_id"),
            @Index(name = "idx_qt_topic", columnList = "topic_id")
        }
    )
    @Builder.Default
    private Set<Topic> topics = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pattern_id")
    private Pattern pattern;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "question_companies",
        joinColumns = @JoinColumn(name = "question_id"),
        inverseJoinColumns = @JoinColumn(name = "company_id"),
        indexes = {
            @Index(name = "idx_qc_question", columnList = "question_id"),
            @Index(name = "idx_qc_company", columnList = "company_id")
        }
    )
    @Builder.Default
    private Set<Company> companies = new HashSet<>();

    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("approachOrder ASC")
    @Builder.Default
    private List<Solution> solutions = new ArrayList<>();

    @Column(columnDefinition = "TEXT")
    private String conceptExplanation;

    @Column(length = 500)
    private String externalLink; // LeetCode, HackerRank, etc.

    @Column(columnDefinition = "TEXT")
    private String hints; // JSON array of progressive hints

    @Column(nullable = false)
    private Boolean isActive = true;

    // Helper methods for bidirectional relationships
    public void addSolution(Solution solution) {
        solutions.add(solution);
        solution.setQuestion(this);
    }

    public void removeSolution(Solution solution) {
        solutions.remove(solution);
        solution.setQuestion(null);
    }

    public void addCompany(Company company) {
        companies.add(company);
        company.getQuestions().add(this);
    }

    public void removeCompany(Company company) {
        companies.remove(company);
        company.getQuestions().remove(this);
    }

    public void addTopic(Topic topic) {
        topics.add(topic);
        topic.getQuestions().add(this);
    }

    public void removeTopic(Topic topic) {
        topics.remove(topic);
        topic.getQuestions().remove(this);
    }
}
