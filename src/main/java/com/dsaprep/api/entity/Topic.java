package com.dsaprep.api.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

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

    @OneToMany(mappedBy = "topic", cascade = CascadeType.ALL, orphanRemoval = false)
    @Builder.Default
    private List<Question> questions = new ArrayList<>();

    @Column(nullable = false)
    private Boolean active = true;
}
