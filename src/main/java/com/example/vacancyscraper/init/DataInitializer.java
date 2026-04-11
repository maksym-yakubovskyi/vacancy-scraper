package com.example.vacancyscraper.init;

import com.example.vacancyscraper.repository.VacancyRepository;
import com.example.vacancyscraper.service.VacancyService;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final VacancyService vacancyService;
    private final VacancyRepository vacancyRepository;

    @Override
    public void run(String @NonNull ... args) {
        if (vacancyRepository.count() == 0) {
            System.out.println("Initial data loading...");
            vacancyService.fetchAndSaveVacancies();
        } else {
            System.out.println("Data already exists, skipping init.");
        }
    }
}
