package com.example.vacancyscraper.filter;

import com.example.vacancyscraper.dto.VacancyFilterRequest;
import com.example.vacancyscraper.model.Vacancy;
import org.springframework.data.jpa.domain.Specification;

public interface VacancyFilter {

    Specification<Vacancy> apply(VacancyFilterRequest request);

}
