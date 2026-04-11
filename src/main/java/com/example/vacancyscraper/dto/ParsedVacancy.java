package com.example.vacancyscraper.dto;

import java.util.Set;

public record ParsedVacancy(
        String title,
        String company,
        String location,
        String externalUrl,
        String internalUrl,
        Set<String> tags
) {}
