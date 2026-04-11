package com.example.vacancyscraper.parser;

import com.example.vacancyscraper.client.HttpClientService;
import com.example.vacancyscraper.dto.ParsedVacancy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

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

        log.info("Start parsing vacancies...");

        JsonNode firstPage = fetchRawPage(0);

        int total = firstPage.path("results").path("count").asInt();
        int totalPages = (int) Math.ceil((double) total / PAGE_SIZE);

        log.info("Total вакансій: {}, сторінок: {}", total, totalPages);

        consumer.accept(parseJobs(firstPage));

        try (ExecutorService executor = Executors.newFixedThreadPool(THREADS)) {
            CompletionService<List<ParsedVacancy>> cs =
                    new ExecutorCompletionService<>(executor);

            for (int page = 1; page < totalPages; page++) {
                int currentPage = page;

                cs.submit(() -> {
                    log.info("Thread {} processing page {}",
                            Thread.currentThread().getName(), currentPage);

                    return safeFetchAndParse(currentPage);
                });

            }

            for (int i = 1; i < totalPages; i++) {
                try {
                    List<ParsedVacancy> batch = cs.take().get();

                    if (batch != null && !batch.isEmpty()) {
                        consumer.accept(batch);
                    }

                } catch (Exception e) {
                    log.error("Error processing page", e);
                }
            }
        }
    }

    private List<ParsedVacancy> safeFetchAndParse(int page) {
        try {
            JsonNode pageJson = fetchRawPage(page);
            return parseJobs(pageJson);
        } catch (Exception e) {
            log.error("Failed page {}", page, e);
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
                String json = httpClient.post(API_URL, body);
                return objectMapper.readTree(json);
            } catch (Exception e) {
                log.warn("Retry {} for page {}", i + 1, page, e);
            }
        }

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
            log.debug("Skipping job due to missing fields: {}", job);
            return Optional.empty();
        }

        String internalUrl = "https://jobs.techstars.com/companies/"
                + orgSlug
                + "/jobs/"
                + jobSlug;

        String company = job.path("organization")
                .path("name").asString("N/A");

        String location = job.path("locations").isArray()
                && !job.path("locations").isEmpty()
                ? job.path("locations").get(0).asString()
                : "N/A";

        Set<String> tags = extractTags(job);

        return Optional.of(new ParsedVacancy(
                title,
                company,
                location,
                externalUrl,
                internalUrl,
                tags
        ));
    }

    private Set<String> extractTags(JsonNode job) {
        Set<String> tags = new HashSet<>();

        job.path("organization")
                .path("industry_tags")
                .forEach(t -> tags.add(t.asString()));

        return tags;
    }

    private String getText(JsonNode node, String field) {
        JsonNode value = node.get(field);
        return value != null && !value.isNull() ? value.asString() : null;
    }
}