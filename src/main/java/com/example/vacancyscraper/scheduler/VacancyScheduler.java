package com.example.vacancyscraper.scheduler;

import com.example.vacancyscraper.service.VacancyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class VacancyScheduler {

    private final VacancyService service;

    @Scheduled(fixedDelay = 3600000)
    public void update() {

        long start = System.currentTimeMillis();

        log.info("Scheduler started");

        try {
            service.fetchAndSaveVacancies();

            long duration = System.currentTimeMillis() - start;

            log.info("Scheduler finished | took={} ms", duration);

        } catch (Exception e) {
            log.warn("Scheduler failed", e);
        }
    }
}