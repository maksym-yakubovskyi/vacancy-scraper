package com.example.vacancyscraper.scheduler;

import com.example.vacancyscraper.integration.google.GoogleSheetsService;
import com.example.vacancyscraper.service.VacancyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class VacancyScheduler {

    private final VacancyService service;
    private final GoogleSheetsService sheetsService;

    @Scheduled(fixedDelay = 3600000)
    public void update() {

        LocalDateTime start = LocalDateTime.now();

        log.info("Scheduler started");

        try {
            int result = service.fetchAndSaveVacancies();

            LocalDateTime end = LocalDateTime.now();

            sheetsService.logScraping(start, end, result);

            log.info("Scheduler finished");

        } catch (Exception e) {
            log.warn("Scheduler failed", e);
        }
    }
}