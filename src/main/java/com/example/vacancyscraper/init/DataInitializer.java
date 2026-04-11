package com.example.vacancyscraper.init;

import com.example.vacancyscraper.repository.VacancyRepository;
import com.example.vacancyscraper.service.VacancyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final VacancyService vacancyService;
    private final VacancyRepository vacancyRepository;

    @Override
    public void run(String @NonNull ... args) {
        long start = System.currentTimeMillis();
        long count = vacancyRepository.count();

        if (count == 0) {
            log.info("Initial data loading started");

            try {
                vacancyService.fetchAndSaveVacancies();
                long duration = System.currentTimeMillis() - start;
                long newCount = vacancyRepository.count();

                log.info("Initial data loading finished | totalVacancies={} | took={} ms",
                        newCount,
                        duration);

            } catch (Exception e) {
                log.warn("Scheduler failed", e);
            }
        } else {
            log.info("Data already exists ({} records), skipping initialization.", count);
        }
    }
}
