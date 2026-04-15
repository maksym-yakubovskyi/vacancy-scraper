package com.example.vacancyscraper.integration.google;

import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.model.ValueRange;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.GoogleCredentials;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import com.google.api.client.json.gson.GsonFactory;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class GoogleSheetsService {

    private static final String APPLICATION_NAME = "Job Scraper";
    private static final String RANGE = "Аркуш1!A1";

    private final Sheets sheetsService;

    @Value("${app.google.sheets.spreadsheet-id}")
    private String spreadsheetId;

    public GoogleSheetsService() throws Exception {
        this.sheetsService = createSheetsService();
    }

    private Sheets createSheetsService() throws Exception {
        log.debug("Initializing Google Sheets service");

        GoogleCredentials credentials = GoogleCredentials
                .fromStream(new ClassPathResource("credentials.json").getInputStream())
                .createScoped(List.of("https://www.googleapis.com/auth/spreadsheets"));

        Sheets service = new Sheets.Builder(
                GoogleNetHttpTransport.newTrustedTransport(),
                GsonFactory.getDefaultInstance(),
                new HttpCredentialsAdapter(credentials))
                .setApplicationName(APPLICATION_NAME)
                .build();

        log.debug("Google Sheets service initialized successfully");

        return service;
    }

    public void logScraping(LocalDateTime start, LocalDateTime end, int count) {
        log.info("Sending scraping log to Google Sheets");

        try {
            List<Object> row = List.of(
                    start.toString(),
                    end.toString(),
                    count
            );

            ValueRange body = new ValueRange()
                    .setValues(List.of(row));

            sheetsService.spreadsheets().values()
                    .append(spreadsheetId, RANGE, body)
                    .setValueInputOption("RAW")
                    .execute();

            log.info("Successfully logged scraping data to Google Sheets");
        } catch (Exception e) {
            log.warn("Failed to write scraping log to Google Sheets", e);
        }
    }
}
