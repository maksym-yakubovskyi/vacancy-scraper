package com.example.vacancyscraper.filter.impl;

import com.example.vacancyscraper.dto.VacancyFilterRequest;
import com.example.vacancyscraper.filter.VacancyFilter;
import com.example.vacancyscraper.model.Vacancy;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class SkillsFilter implements VacancyFilter {

    @Override
    public Specification<Vacancy> apply(VacancyFilterRequest req) {
        if (req.skills() == null || req.skills().isEmpty()) return null;

        return (root, query, cb) -> {
            query.distinct(true);

            return root.join("skills").get("name").in(
                    req.skills().stream()
                            .map(String::toLowerCase)
                            .toList()
            );
        };
    }
}
