package com.example.vacancyscraper.init;

import com.example.vacancyscraper.integration.google.GoogleSheetsService;
import com.example.vacancyscraper.repository.VacancyRepository;
import com.example.vacancyscraper.service.VacancyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final VacancyService vacancyService;
    private final VacancyRepository vacancyRepository;
    private final GoogleSheetsService sheetsService;

    @Override
    public void run(String @NonNull ... args) {
        LocalDateTime start = LocalDateTime.now();

        long count = vacancyRepository.count();

        if (count == 0) {
            log.info("Initial data loading started");

            try {
                int result = vacancyService.fetchAndSaveVacancies();

                LocalDateTime end = LocalDateTime.now();
                long newCount = vacancyRepository.count();

                sheetsService.logScraping(start, end, result);

                log.info("Initial data loading finished | totalVacancies={}",newCount);

            } catch (Exception e) {
                log.warn("Scheduler failed", e);
            }
        } else {
            log.info("Data already exists ({} records), skipping initialization.", count);
        }
    }
}
