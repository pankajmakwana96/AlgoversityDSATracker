package com.dsaprep.api.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

/**
 * Entity representing a company that asks interview questions
 */
@Entity
@Table(name = "companies", indexes = {
    @Index(name = "idx_company_name", columnList = "name")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(length = 500)
    private String logoUrl;

    @Column(length = 255)
    private String website;

    @Column(nullable = false)
    private Integer displayOrder = 0;

    @ManyToMany(mappedBy = "companies")
    @Builder.Default
    private Set<Question> questions = new HashSet<>();

    @Column(nullable = false)
    private Boolean active = true;
}
