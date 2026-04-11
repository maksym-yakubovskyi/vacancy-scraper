package com.example.vacancyscraper.mapper;

import com.example.vacancyscraper.dto.VacancyResponse;
import com.example.vacancyscraper.model.Skill;
import com.example.vacancyscraper.model.Tag;
import com.example.vacancyscraper.model.Vacancy;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

@Component
public class VacancyMapper {

    public VacancyResponse toDto(Vacancy v) {
        return VacancyResponse.builder()
                .id(v.getId())
                .title(v.getTitle())
                .company(v.getCompany())
                .location(v.getLocation())
                .externalUrl(v.getExternalLink())
                .internalUrl(v.getInternalLink())
                .workMode(v.getWorkMode())
                .salaryMin(v.getSalaryMin())
                .salaryMax(v.getSalaryMax())
                .tags(mapTags(v.getTags()))
                .skills(mapSkills(v.getSkills()))
                .build();
    }

    private Set<String> mapTags(Set<Tag> tags) {
        if (tags == null || tags.isEmpty()) return Set.of();

        return tags.stream()
                .map(Tag::getName)
                .collect(Collectors.toSet());
    }

    private Set<String> mapSkills(Set<Skill> skills) {
        if (skills == null || skills.isEmpty()) return Set.of();

        return skills.stream()
                .map(Skill::getName)
                .collect(Collectors.toSet());
    }
}
