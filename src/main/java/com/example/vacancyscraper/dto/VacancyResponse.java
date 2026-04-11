package com.example.vacancyscraper.dto;

import lombok.Builder;

import java.math.BigDecimal;
import java.util.Set;

@Builder
public record VacancyResponse(
        Long id,
        String title,
        String company,
        String location,
        String externalUrl,
        String internalUrl,
        String workMode,
        BigDecimal salaryMin,
        BigDecimal salaryMax,
        Set<String> tags,
        Set<String> skills
) {}
