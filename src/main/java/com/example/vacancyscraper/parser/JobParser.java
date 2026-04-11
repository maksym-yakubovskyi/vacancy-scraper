package com.example.vacancyscraper.parser;

import com.example.vacancyscraper.client.HttpClientService;
import com.example.vacancyscraper.dto.ParsedVacancy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;

@Slf4j
@Component
@RequiredArgsConstructor
public class JobParser {

    private static final String API_URL =
            "https://api.getro.com/api/v2/collections/89/search/jobs";

    private static final int PAGE_SIZE = 20;
    private static final int THREADS = 5;

    private final HttpClientService httpClient;
    private final ObjectMapper objectMapper;

    public void parse(Consumer<List<ParsedVacancy>> consumer) {
        long start = System.currentTimeMillis();

        log.info("Parsing started");

        JsonNode firstPage = fetchRawPage(0);

        int total = firstPage.path("results").path("count").asInt();
        int totalPages = (int) Math.ceil((double) total / PAGE_SIZE);

        log.info("Vacancies total={}, pages={}", total, totalPages);

        consumer.accept(parseJobs(firstPage));

        try (ExecutorService executor = Executors.newFixedThreadPool(THREADS)) {
            CompletionService<List<ParsedVacancy>> cs =
                    new ExecutorCompletionService<>(executor);

            for (int page = 1; page < totalPages; page++) {
                int currentPage = page;

                cs.submit(() -> safeFetchAndParse(currentPage));
            }

            for (int i = 1; i < totalPages; i++) {
                try {
                    List<ParsedVacancy> batch = cs.take().get();

                    if (batch != null && !batch.isEmpty()) {
                        consumer.accept(batch);
                    }

                } catch (Exception e) {
                    log.warn("Failed to process page result", e);
                }
            }
        }
        long duration = System.currentTimeMillis() - start;

        log.info("Parsing finished | total={} | pages={} | took={} ms",
                total, totalPages, duration);
    }

    private List<ParsedVacancy> safeFetchAndParse(int page) {
        try {
            JsonNode pageJson = fetchRawPage(page);
            List<ParsedVacancy> result = parseJobs(pageJson);

            log.debug("Page {} parsed, size={}", page, result.size());

            return result;
        } catch (Exception e) {
            log.warn("Failed page {}", page, e);
            return Collections.emptyList();
        }
    }

    private JsonNode fetchRawPage(int page) {
        String body = """
                {
                  "hitsPerPage": %d,
                  "page": %d,
                  "query": ""
                }
                """.formatted(PAGE_SIZE, page);

        int attempts = 3;

        for (int i = 0; i < attempts; i++) {
            try {
                return objectMapper.readTree(httpClient.post(API_URL, body));
            } catch (Exception e) {
                log.warn("Request failed (attempt {}/{}) for page {}", i + 1, attempts, page);
            }
        }

        log.warn("Exceeded retries for page {}", page);
        throw new RuntimeException("Failed page " + page);
    }

    private List<ParsedVacancy> parseJobs(JsonNode root) {

        JsonNode jobs = root.path("results").path("jobs");

        if (!jobs.isArray()) {
            return Collections.emptyList();
        }

        List<ParsedVacancy> result = new ArrayList<>();

        for (JsonNode job : jobs) {
            mapJob(job).ifPresent(result::add);
        }

        return result;
    }

    private Optional<ParsedVacancy> mapJob(JsonNode job) {

        String title = getText(job, "title");
        String externalUrl = getText(job, "url");

        String orgSlug = job.path("organization").path("slug").asString(null);
        String jobSlug = job.path("slug").asString(null);

        if (title == null || orgSlug == null || jobSlug == null) {
            log.debug("Skipped invalid job");
            return Optional.empty();
        }

        String internalUrl = "https://jobs.techstars.com/companies/"
                + orgSlug
                + "/jobs/"
                + jobSlug;

        String company = job.path("organization")
                .path("name").asString("N/A");

        String location = extractLocation(job);

        String workMode = job.path("work_mode").asString(null);

        BigDecimal salaryMin = extractSalary(job, "compensation_amount_min_cents");
        BigDecimal salaryMax = extractSalary(job, "compensation_amount_max_cents");

        Set<String> tags = extractTags(job);
        Set<String> skills = extractSkills(job);

        return Optional.of(ParsedVacancy.builder()
                .title(title)
                .company(company)
                .location(location)
                .externalUrl(externalUrl)
                .internalUrl(internalUrl)
                .workMode(workMode)
                .salaryMin(salaryMin)
                .salaryMax(salaryMax)
                .tags(tags)
                .skills(skills)
                .build());
    }

    private String extractLocation(JsonNode job) {

        JsonNode locations = job.path("locations");

        if (locations.isArray() && !locations.isEmpty()) {
            return locations.get(0).asString();
        }

        JsonNode details = job.path("location_details");
        if (details.isArray() && !details.isEmpty()) {
            return details.get(0).path("name").asString("N/A");
        }

        return "N/A";
    }

    private BigDecimal extractSalary(JsonNode job, String field) {

        if (job.hasNonNull(field)) {
            long cents = job.get(field).asLong();

            return BigDecimal.valueOf(cents)
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        }

        return null;
    }

    private Set<String> extractTags(JsonNode job) {
        Set<String> tags = new HashSet<>();

        job.path("organization")
                .path("industry_tags")
                .forEach(t -> tags.add(t.asString()));

        return tags;
    }

    private Set<String> extractSkills(JsonNode job) {
        Set<String> skills = new HashSet<>();

        job.path("skills")
                .forEach(s -> skills.add(s.asString()));

        return skills;
    }

    private String getText(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value != null && !value.isNull() ? value.asString() : null;
    }
}