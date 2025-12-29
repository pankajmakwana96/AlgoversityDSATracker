package com.dsaprep.api.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Entity representing a coding pattern (e.g., Two Pointers, Sliding Window)
 * Patterns help categorize questions by solution approach
 */
@Entity
@Table(name = "patterns", indexes = {
    @Index(name = "idx_pattern_name", columnList = "name")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Pattern {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String whenToUse;

    @Column(length = 500)
    private String iconUrl;

    @Column(nullable = false)
    private Integer displayOrder = 0;

    @OneToMany(mappedBy = "pattern", cascade = CascadeType.ALL, orphanRemoval = false)
    @Builder.Default
    private List<Question> questions = new ArrayList<>();

    @Column(nullable = false)
    private Boolean active = true;
}
