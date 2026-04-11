package com.example.vacancyscraper.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

public record VacancyFilterRequest(

        String title,
        String location,
        String company,
        String workMode,

        Set<String> skills,
        Set<String> tags,

        BigDecimal salaryFrom,
        BigDecimal salaryTo,

        LocalDateTime createdAfter,

        @Min(0)
        Integer page,

        @Min(1)
        Integer size

) {
    public VacancyFilterRequest {
        page = (page == null) ? 0 : page;
        size = (size == null) ? 10 : size;
    }

    @AssertTrue(message = "salaryFrom must be <= salaryTo")
    public boolean isSalaryValid() {
        if (salaryFrom == null || salaryTo == null) return true;
        return salaryFrom.compareTo(salaryTo) <= 0;
    }
}
