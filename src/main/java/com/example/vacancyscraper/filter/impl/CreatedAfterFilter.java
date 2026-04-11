package com.example.vacancyscraper.filter.impl;

import com.example.vacancyscraper.dto.VacancyFilterRequest;
import com.example.vacancyscraper.filter.VacancyFilter;
import com.example.vacancyscraper.model.Vacancy;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class CreatedAfterFilter implements VacancyFilter {

    @Override
    public Specification<Vacancy> apply(VacancyFilterRequest req) {
        if (req.createdAfter() == null) return null;

        return (root, query, cb) ->
                cb.greaterThanOrEqualTo(root.get("createdAt"), req.createdAfter());
    }
}
