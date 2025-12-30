package com.dsaprep.api.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

/**
 * Entity representing a DSA topic (e.g., Arrays, Trees, Graphs)
 */
@Entity
@Table(name = "topics", indexes = {
    @Index(name = "idx_topic_name", columnList = "name")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Topic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 500)
    private String iconUrl;

    @Column(nullable = false)
    private Integer displayOrder = 0;

    @ManyToMany(mappedBy = "topics", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Question> questions = new HashSet<>();

    @Column(nullable = false)
    private Boolean active = true;
}
