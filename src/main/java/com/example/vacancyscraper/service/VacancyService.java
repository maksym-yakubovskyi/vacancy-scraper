package com.example.vacancyscraper.service;

import com.example.vacancyscraper.model.Skill;
import com.example.vacancyscraper.model.Tag;
import com.example.vacancyscraper.parser.JobParser;
import com.example.vacancyscraper.repository.SkillRepository;
import com.example.vacancyscraper.repository.TagRepository;
import com.example.vacancyscraper.repository.VacancyRepository;
import org.springframework.transaction.annotation.Transactional;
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
    private final SkillRepository skillRepository;
    private final VacancyBatchService batchService;

    @Transactional
    public int fetchAndSaveVacancies() {
        long start = System.currentTimeMillis();

        long beforeCount = vacancyRepository.count();

        log.info("Vacancy sync started | beforeCount={}", beforeCount);

        Set<String> actualLinks = new HashSet<>();

        Map<String, Tag> existingTags = tagRepository.findAll().stream()
                .collect(Collectors.toMap(Tag::getName, t -> t));

        Map<String, Skill> existingSkills = skillRepository.findAll().stream()
                        .collect(Collectors.toMap(Skill::getName, s -> s));
        try {

            parser.parse(batch ->
                    batchService.processBatch(batch, actualLinks, existingTags, existingSkills)
            );

            int deleted = 0;

            if (!actualLinks.isEmpty()) {
                long beforeDelete = vacancyRepository.count();
                vacancyRepository.deleteAllNotIn(actualLinks);
                long afterDelete = vacancyRepository.count();
                deleted = (int) (beforeDelete - afterDelete);
            }

            long afterCount = vacancyRepository.count();
            long duration = System.currentTimeMillis() - start;

            log.info(
                    "Vacancy sync finished | before={} after={} processedLinks={} deleted={} took={} ms",
                    beforeCount,
                    afterCount,
                    actualLinks.size(),
                    deleted,
                    duration
            );

        } catch (Exception e) {
            log.error("Vacancy sync failed", e);
            throw e;
        }

        return actualLinks.size();
    }
}
