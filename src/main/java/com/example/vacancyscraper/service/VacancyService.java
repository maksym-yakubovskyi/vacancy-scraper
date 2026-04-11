package com.example.vacancyscraper.service;

import com.example.vacancyscraper.model.Tag;
import com.example.vacancyscraper.parser.JobParser;
import com.example.vacancyscraper.repository.TagRepository;
import com.example.vacancyscraper.repository.VacancyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class VacancyService {

    private final JobParser parser;
    private final VacancyRepository vacancyRepository;
    private final TagRepository tagRepository;
    private final VacancyBatchService batchService;

    public void fetchAndSaveVacancies() {
        log.info("Starting Vacancies sync...");

        Set<String> actualLinks = new HashSet<>();

        Map<String, Tag> existingTags = tagRepository.findAll().stream()
                .collect(Collectors.toMap(Tag::getName, t -> t));

        parser.parse(batch ->
                batchService.processBatch(batch, actualLinks, existingTags)
        );

        vacancyRepository.deleteAllNotIn(actualLinks);

        log.info("Sync finished. Actual вакансій: {}", actualLinks.size());
    }

}
