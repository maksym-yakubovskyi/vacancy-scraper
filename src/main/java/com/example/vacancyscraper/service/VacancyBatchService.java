package com.example.vacancyscraper.service;

import com.example.vacancyscraper.dto.ParsedVacancy;
import com.example.vacancyscraper.model.Skill;
import com.example.vacancyscraper.model.Tag;
import com.example.vacancyscraper.model.Vacancy;
import com.example.vacancyscraper.repository.SkillRepository;
import com.example.vacancyscraper.repository.TagRepository;
import com.example.vacancyscraper.repository.VacancyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class VacancyBatchService {
    private final VacancyRepository vacancyRepository;
    private final TagRepository tagRepository;
    private final SkillRepository skillRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void processBatch(List<ParsedVacancy> batch,
                             Set<String> actualLinks,
                             Map<String, Tag> existingTags,
                             Map<String, Skill> existingSkills) {
        long start = System.currentTimeMillis();

        int inputSize = batch.size();

        try {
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
            List<Skill> newSkills = new ArrayList<>();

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
                v.setWorkMode(p.workMode());
                v.setSalaryMax(p.salaryMax());
                v.setSalaryMin(p.salaryMin());
                v.setUpdatedAt(LocalDateTime.now());

                Set<Tag> tags = new HashSet<>();
                for (String tagName : p.tags()) {
                    Tag tag = existingTags.computeIfAbsent(tagName, name -> {
                        Tag t = new Tag();
                        t.setName(name);
                        newTags.add(t);
                        return t;
                    });
                    tags.add(tag);
                }

                Set<Skill> skills = new HashSet<>();
                for (String skillName : p.skills()) {
                    Skill skill = existingSkills.computeIfAbsent(skillName, name -> {
                        Skill s = new Skill();
                        s.setName(name);
                        newSkills.add(s);
                        return s;
                    });
                    skills.add(skill);
                }


                v.setTags(tags);
                v.setSkills(skills);

                toSave.add(v);
            }

            if (!newTags.isEmpty()) {
                tagRepository.saveAll(newTags);
            }

            if (!newSkills.isEmpty()) {
                skillRepository.saveAll(newSkills);
            }

            vacancyRepository.saveAll(toSave);

            long duration = System.currentTimeMillis() - start;

            log.debug("Batch processed | input={} unique={} saved={} newTags={} newSkills={} took={} ms thread={}",
                    inputSize,
                    unique.size(),
                    toSave.size(),
                    newTags.size(),
                    newSkills.size(),
                    duration,
                    Thread.currentThread().getName());

        } catch (Exception e) {

            log.warn("Batch processing failed | inputSize={}", inputSize, e);
            throw e;
        }
    }
}
