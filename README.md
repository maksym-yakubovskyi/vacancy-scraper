# Vacancy Scraper API

Application for collecting vacancies from an external source and providing a REST API for searching and filtering them.

---

## Overview

The application parses job vacancies from an external API, stores them in a PostgreSQL database, and exposes an API for querying the data with filtering and pagination support.

---

## Features

* Automated vacancies parsing (~8000+ records)
* Data persistence in PostgreSQL
* REST API for вакансії search
* Dynamic filtering:

    * title
    * location
    * company
    * tags
    * skills
    * salary range
    * work mode
* Pagination and sorting
* Scheduled data updates
* Duplicate handling
* Batch processing for performance optimization

---

## Tech Stack

* Java 21
* Spring Boot
* Spring Data JPA (Hibernate)
* PostgreSQL
* OkHttp (HTTP client)
* Docker & Docker Compose

---

## API

### Search vacancies

**POST** `/api/vacancies/search`

Example request:

```json
{
  "title": "java",
  "location": "remote",
  "page": 0,
  "size": 10
}
```

Response:

* paginated list of vacancies
* includes metadata (total elements, pages, etc.)

---

## Architecture

The application follows a layered architecture:

* **Controller** – handles HTTP requests
* **Service** – business logic and orchestration
* **Batch Service** – optimized batch processing
* **Parser** – external API data collection
* **Repository** – database access layer

---

## Data Flow

1. Application starts
2. Initial data is fetched from external API
3. Data is processed in batches
4. Stored in PostgreSQL
5. Scheduler updates data periodically
6. API provides filtered access to stored data

---

## Running the Project

See `INSTALL.md` for detailed instructions on how to run the project locally or using Docker.

---

## Swagger UI

API documentation is available at:

http://localhost:8080/swagger-ui/index.html

---

## Data dump

Sample scraped data is available in:

data/vacancies.csv

---

## Data collection logs

Logs of the data retrieval (scraping) process are recorded in a Google Sheet:

[Google Sheets](https://docs.google.com/spreadsheets/d/1O7u49U7nJhdsJQRff-DYwnQct7vKee1uPfsAklMSOFw/edit?usp=sharing)

Each entry includes:

- Start time of the scraping process
- End time of the scraping process
- Number of vacancies retrieved

---

## Notes

* Data is automatically fetched and stored on application startup
* A scheduled job updates vacancies every hour
* Database schema is managed automatically via Hibernate

---