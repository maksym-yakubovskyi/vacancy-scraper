package com.example.vacancyscraper.filter.impl;

import com.example.vacancyscraper.dto.VacancyFilterRequest;
import com.example.vacancyscraper.filter.VacancyFilter;
import com.example.vacancyscraper.model.Vacancy;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class TagsFilter implements VacancyFilter {

    @Override
    public Specification<Vacancy> apply(VacancyFilterRequest req) {
        if (req.tags() == null || req.tags().isEmpty()) return null;

        return (root, query, cb) -> {
            query.distinct(true);

            return root.join("tags").get("name").in(
                    req.tags().stream()
                            .map(String::toLowerCase)
                            .toList()
            );
        };
    }
}