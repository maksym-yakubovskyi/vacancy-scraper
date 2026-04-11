package com.example.vacancyscraper.filter;

import com.example.vacancyscraper.dto.VacancyFilterRequest;
import com.example.vacancyscraper.model.Vacancy;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
@RequiredArgsConstructor
public class VacancySpecificationBuilder {

    private final List<VacancyFilter> filters;

    public Specification<Vacancy> build(VacancyFilterRequest request) {

        Specification<Vacancy> spec = (root, query, cb) -> cb.conjunction();

        for (VacancyFilter filter : filters) {
            Specification<Vacancy> next = filter.apply(request);

            if (next != null) {
                spec = spec.and(next);
            }
        }

        return spec;
    }
}