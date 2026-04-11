package com.example.vacancyscraper.service;

import com.example.vacancyscraper.dto.ParsedVacancy;
import com.example.vacancyscraper.model.Tag;
import com.example.vacancyscraper.model.Vacancy;
import com.example.vacancyscraper.repository.TagRepository;
import com.example.vacancyscraper.repository.VacancyRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class VacancyBatchService {
    private final VacancyRepository vacancyRepository;
    private final TagRepository tagRepository;

    @Transactional
    public void processBatch(List<ParsedVacancy> batch,
                             Set<String> actualLinks,
                             Map<String, Tag> existingTags) {

        Map<String, ParsedVacancy> unique = batch.stream()
                .collect(Collectors.toMap(
                        ParsedVacancy::internalUrl,
                        v -> v,
                        (v1, v2) -> v1
                ));

        List<String> links = new ArrayList<>(unique.keySet());
        actualLinks.addAll(links);

        Map<String, Vacancy> existing = vacancyRepository
                .findByInternalLinkIn(links)
                .stream()
                .collect(Collectors.toMap(Vacancy::getInternalLink, v -> v));

        List<Vacancy> toSave = new ArrayList<>();
        List<Tag> newTags = new ArrayList<>();

        for (ParsedVacancy p : unique.values()) {

            Vacancy v = existing.get(p.internalUrl());

            if (v == null) {
                v = new Vacancy();
                v.setCreatedAt(LocalDateTime.now());
            }

            v.setTitle(p.title());
            v.setCompany(p.company());
            v.setLocation(p.location());
            v.setInternalLink(p.internalUrl());
            v.setExternalLink(p.externalUrl());
            v.setUpdatedAt(LocalDateTime.now());

            Set<Tag> tags = new HashSet<>();

            for (String tagName : p.tags()) {
                Tag tag = existingTags.get(tagName);

                if (tag == null) {
                    tag = new Tag();
                    tag.setName(tagName);
                    existingTags.put(tagName, tag);
                    newTags.add(tag);
                }

                tags.add(tag);
            }

            v.setTags(tags);
            toSave.add(v);
        }

        if (!newTags.isEmpty()) {
            tagRepository.saveAll(newTags);
        }

        vacancyRepository.saveAll(toSave);

        log.info("Batch processed: size={}, newTags={}, thread={}",
                toSave.size(),
                newTags.size(),
                Thread.currentThread().getName());
    }
}
