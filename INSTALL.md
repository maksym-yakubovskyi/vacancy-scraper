# INSTALL.md

## Requirements

* Java 21
* Maven 3.9+
* Docker and Docker Compose (recommended)

---

## Run with Docker (recommended)

### 1. Clone the repository

```bash
git clone <your-repo-url>
cd vacancy-scraper
```

### 2. Build and start services

```bash
docker-compose up --build
```

### 3. Access the application

```
http://localhost:8080
```

### 4. Stop services

```bash
docker-compose down
```

---

## Run locally (without Docker)

### 1. Start PostgreSQL

Ensure PostgreSQL is running locally and create a database:

```sql
CREATE DATABASE vacancies;
```

---

### 2. Configure environment variables

Set the following variables in your system or IDE:

```
DB_USERNAME=postgres
DB_PASSWORD=postgres
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/vacancies
```

---

### 3. Build the project

```bash
mvn clean install
```

---

### 4. Run the application

```bash
mvn spring-boot:run
```

Alternatively, run `VacancyScraperApplication` from your IDE.

---

## Configuration

The application uses the following environment variables:

| Variable              | Description         | Default                                    |
| --------------------- | ------------------- | ------------------------------------------ |
| DB_USERNAME           | Database username   | postgres                                   |
| DB_PASSWORD           | Database password   | postgres                                   |
| SPRING_DATASOURCE_URL | Database connection | jdbc:postgresql://localhost:5432/vacancies |

---