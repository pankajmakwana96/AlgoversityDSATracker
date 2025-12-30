package com.dsaprep.api.specification;

import com.dsaprep.api.entity.Company;
import com.dsaprep.api.entity.Difficulty;
import com.dsaprep.api.entity.Pattern;
import com.dsaprep.api.entity.Question;
import com.dsaprep.api.entity.Topic;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

/**
 * JPA Specifications for building dynamic queries on Question entity
 * Supports combined filtering by topic, pattern, company, difficulty, and keyword
 */
public class QuestionSpecification {

    /**
     * Base specification that only includes active questions
     */
    public static Specification<Question> isActive() {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.isTrue(root.get("isActive"));
    }

    /**
     * Filter by topic ID (Many-to-Many relationship)
     */
    public static Specification<Question> hasTopic(Long topicId) {
        return (root, query, criteriaBuilder) -> {
            if (topicId == null) {
                return criteriaBuilder.conjunction();
            }

            Join<Question, Topic> topicJoin = root.join("topics", JoinType.INNER);
            return criteriaBuilder.equal(topicJoin.get("id"), topicId);
        };
    }

    /**
     * Filter by pattern ID (Many-to-One relationship)
     */
    public static Specification<Question> hasPattern(Long patternId) {
        return (root, query, criteriaBuilder) -> {
            if (patternId == null) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.equal(root.get("pattern").get("id"), patternId);
        };
    }

    /**
     * Filter by company ID (Many-to-Many relationship)
     */
    public static Specification<Question> hasCompany(Long companyId) {
        return (root, query, criteriaBuilder) -> {
            if (companyId == null) {
                return criteriaBuilder.conjunction();
            }

            Join<Question, Company> companyJoin = root.join("companies", JoinType.INNER);
            return criteriaBuilder.equal(companyJoin.get("id"), companyId);
        };
    }

    /**
     * Filter by difficulty level
     */
    public static Specification<Question> hasDifficulty(Difficulty difficulty) {
        return (root, query, criteriaBuilder) -> {
            if (difficulty == null) {
                return criteriaBuilder.conjunction();
            }

            return criteriaBuilder.equal(root.get("difficulty"), difficulty);
        };
    }

    /**
     * Filter by keyword (searches in title and description)
     */
    public static Specification<Question> containsKeyword(String keyword) {
        return (root, query, criteriaBuilder) -> {
            if (keyword == null || keyword.trim().isEmpty()) {
                return criteriaBuilder.conjunction();
            }

            String searchPattern = "%" + keyword.toLowerCase() + "%";
            return criteriaBuilder.or(
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("title")), searchPattern),
                    criteriaBuilder.like(criteriaBuilder.lower(root.get("description")), searchPattern)
            );
        };
    }

    /**
     * Custom ordering by pattern display order, then difficulty, then ID
     * This maintains the learning progression order
     */
    public static Specification<Question> withPatternOrdering(CriteriaQuery<?> query, Root<Question> root, CriteriaBuilder cb) {
        if (query == null) {
            return null;
        }

        // Join with pattern to access display_order
        Join<Question, Pattern> patternJoin = root.join("pattern", JoinType.LEFT);

        // Create ordering: COALESCE(pattern.displayOrder, 999), difficulty, id
        Expression<Integer> displayOrderWithDefault = cb.coalesce(
                patternJoin.get("displayOrder"),
                999
        );

        query.orderBy(
                cb.asc(displayOrderWithDefault),
                cb.asc(root.get("difficulty")),
                cb.asc(root.get("id"))
        );

        return null;
    }

    /**
     * Build combined specification from multiple filters
     * All non-null filters are combined with AND logic
     */
    public static Specification<Question> buildCombinedSpec(
            Long topicId,
            Long patternId,
            Long companyId,
            Difficulty difficulty,
            String keyword) {

        return Specification.where(isActive())
                .and(hasTopic(topicId))
                .and(hasPattern(patternId))
                .and(hasCompany(companyId))
                .and(hasDifficulty(difficulty))
                .and(containsKeyword(keyword));
    }
}
