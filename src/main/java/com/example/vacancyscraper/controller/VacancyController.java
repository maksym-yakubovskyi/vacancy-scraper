package com.example.vacancyscraper.controller;

import com.example.vacancyscraper.dto.PageResponse;
import com.example.vacancyscraper.dto.VacancyFilterRequest;
import com.example.vacancyscraper.dto.VacancyResponse;
import com.example.vacancyscraper.mapper.PageMapper;
import com.example.vacancyscraper.service.VacancyQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Vacancies", description = "Vacancies search API")
@Slf4j
@RestController
@RequestMapping("/api/vacancies")
@RequiredArgsConstructor
public class VacancyController {

    private final VacancyQueryService service;
    private final PageMapper pageMapper;

    @Operation(
            summary = "Search vacancies",
            description = "Returns paginated list of vacancies based on filters"
    )
    @PostMapping("/search")
    public ResponseEntity<PageResponse<VacancyResponse>> getVacancies(
            @Valid @RequestBody VacancyFilterRequest request
    ) {
        var result = service.getVacancies(request);

        log.info("VacancyController getVacancies result: total={} page={}",
                result.getTotalElements(),
                result.getNumber());

        return ResponseEntity.ok(pageMapper.toPageResponse(result));
    }
}
