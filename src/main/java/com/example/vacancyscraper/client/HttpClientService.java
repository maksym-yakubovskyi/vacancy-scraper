package com.example.vacancyscraper.client;

import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Duration;
import java.util.Objects;

@Slf4j
@Component
public class HttpClientService {
    private static final MediaType JSON
            = MediaType.parse("application/json");

    private final OkHttpClient client;

    public HttpClientService() {
        this.client = new OkHttpClient.Builder()
                .callTimeout(Duration.ofSeconds(10))
                .connectTimeout(Duration.ofSeconds(5))
                .readTimeout(Duration.ofSeconds(10))
                .build();
    }
    public String post(String url, String jsonBody) {
        RequestBody body = RequestBody.create(jsonBody, JSON);

        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .header("User-Agent", "Mozilla/5.0")
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .header("Origin", "https://jobs.techstars.com")
                .header("Referer", "https://jobs.techstars.com/jobs")
                .build();

        long start = System.currentTimeMillis();

        try (Response response = client.newCall(request).execute()) {
            long duration = System.currentTimeMillis() - start;

            if (!response.isSuccessful()) {
                log.warn("HTTP {} failed in {} ms", response.code(), duration);
                throw new RuntimeException("HTTP error: " + response.code());
            }

            log.debug("HTTP {} success in {} ms", url, duration);

            return Objects.requireNonNull(response.body()).string();
        } catch (IOException e) {
            long duration = System.currentTimeMillis() - start;

            log.warn("HTTP request failed in {} ms: {}",duration, url, e);
            throw new RuntimeException(e);
        }
    }
}