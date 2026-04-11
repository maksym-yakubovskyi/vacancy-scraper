package com.example.vacancyscraper.service;

import com.example.vacancyscraper.filter.VacancySpecificationBuilder;
import com.example.vacancyscraper.dto.VacancyFilterRequest;
import com.example.vacancyscraper.dto.VacancyResponse;
import com.example.vacancyscraper.mapper.VacancyMapper;
import com.example.vacancyscraper.model.Vacancy;
import com.example.vacancyscraper.repository.VacancyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class VacancyQueryService {

    private final VacancyRepository repository;
    private final VacancyMapper mapper;
    private final VacancySpecificationBuilder builder;

    public Page<VacancyResponse> getVacancies(VacancyFilterRequest req) {

        Specification<Vacancy> spec = builder.build(req);

        Pageable pageable = PageRequest.of(
                req.page(),
                req.size(),
                Sort.by("createdAt").descending()
        );

        return repository.findAll(spec, pageable)
                .map(mapper::toDto);
    }
}