package com.example.vacancyscraper.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(
        name = "vacancies",
        indexes = {
                @Index(name = "idx_vacancy_created_at", columnList = "createdAt"),
                @Index(name = "idx_vacancy_work_mode", columnList = "workMode"),
                @Index(name = "idx_vacancy_company", columnList = "company")
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vacancy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false,length = 500)
    private String title;

    private String location;

    @Column(nullable = false,length = 500)
    private String company;

    @Column(nullable = false, unique = true,length = 500)
    private String internalLink;

    @Column(nullable = false,length = 500)
    private String externalLink;

    @Column(length = 50)
    private String workMode;

    @Column(precision = 12, scale = 2)
    private BigDecimal salaryMin;

    @Column(precision = 12, scale = 2)
    private BigDecimal salaryMax;

    @ManyToMany
    @JoinTable(
            name = "vacancy_tags",
            joinColumns = @JoinColumn(name = "vacancy_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private Set<Tag> tags = new HashSet<>();

    @ManyToMany
    @JoinTable(
            name = "vacancy_skills",
            joinColumns = @JoinColumn(name = "vacancy_id"),
            inverseJoinColumns = @JoinColumn(name = "skill_id")
    )
    private Set<Skill> skills = new HashSet<>();

    @Column(nullable = false,updatable = false)
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
