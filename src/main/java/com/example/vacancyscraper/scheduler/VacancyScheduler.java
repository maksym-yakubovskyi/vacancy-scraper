package com.example.vacancyscraper.scheduler;

import com.example.vacancyscraper.service.VacancyService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class VacancyScheduler {

    private final VacancyService service;

    @Scheduled(fixedDelay = 3600000)
    public void update() {
        service.fetchAndSaveVacancies();
    }
}