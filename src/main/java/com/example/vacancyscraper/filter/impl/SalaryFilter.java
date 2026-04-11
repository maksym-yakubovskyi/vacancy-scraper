package com.example.vacancyscraper.filter.impl;

import com.example.vacancyscraper.dto.VacancyFilterRequest;
import com.example.vacancyscraper.filter.VacancyFilter;
import com.example.vacancyscraper.model.Vacancy;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class SalaryFilter implements VacancyFilter {

    @Override
    public Specification<Vacancy> apply(VacancyFilterRequest req) {
        if (req.salaryFrom() == null && req.salaryTo() == null) return null;

        return (root, query, cb) -> {

            if (req.salaryFrom() != null && req.salaryTo() != null) {
                return cb.and(
                        cb.lessThanOrEqualTo(root.get("salaryMin"), req.salaryTo()),
                        cb.greaterThanOrEqualTo(root.get("salaryMax"), req.salaryFrom())
                );
            }

            if (req.salaryFrom() != null) {
                return cb.greaterThanOrEqualTo(root.get("salaryMax"), req.salaryFrom());
            }

            return cb.lessThanOrEqualTo(root.get("salaryMin"), req.salaryTo());
        };
    }
}
