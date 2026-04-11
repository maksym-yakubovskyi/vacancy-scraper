package com.example.vacancyscraper.filter.impl;

import com.example.vacancyscraper.dto.VacancyFilterRequest;
import com.example.vacancyscraper.filter.BaseFilter;
import com.example.vacancyscraper.filter.VacancyFilter;
import com.example.vacancyscraper.model.Vacancy;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

@Component
public class WorkModeFilter extends BaseFilter implements VacancyFilter {

    @Override
    public Specification<Vacancy> apply(VacancyFilterRequest req) {
        if (isEmpty(req.workMode())) return null;

        return (root, query, cb) ->
                cb.equal(cb.lower(root.get("workMode")), req.workMode().toLowerCase());
    }
}
