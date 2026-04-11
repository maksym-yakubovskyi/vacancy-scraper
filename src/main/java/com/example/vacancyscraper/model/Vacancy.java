package com.example.vacancyscraper.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "vacancies")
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

    @ManyToMany
    @JoinTable(
            name = "vacancy_tags",
            joinColumns = @JoinColumn(name = "vacancy_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private Set<Tag> tags = new HashSet<>();

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
