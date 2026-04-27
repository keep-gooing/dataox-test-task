# Techstars Job Scraper

A Spring Boot application that scrapes job postings from [jobs.techstars.com](https://jobs.techstars.com/jobs) and exposes them through a REST API.

---

## Features

- **Automated scraping** — fetches jobs from the Techstars/Getro API on a configurable schedule
- **HTML enrichment** — retrieves full job descriptions from individual job pages
- **Deduplication & sync** — creates new jobs, updates existing ones, and marks removed jobs as inactive
- **Multithreaded pipeline** — concurrent page fetching and HTML enrichment for speed
- **Filterable REST API** — filter by location, company, job function, tags, and date range
- **Pagination** — all list endpoints support page/size parameters
- **Scrape logs** — every run is recorded with timing and counts
- **Docker support** — one-command startup with Docker Compose

---

The scraping pipeline and the query API are **fully independent**:
- The scheduler runs in the background and keeps the DB up to date
- The API always reads from the DB and is never blocked by scraping

---

## API Reference

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/jobs` | Search jobs with filters + pagination |
| `GET` | `/api/job-functions` | List all job function categories |
| `POST` | `/api/scraper/sync` | Trigger a manual sync |
| `GET` | `/api/scraper/logs` | View scraping run history |

### GET /api/jobs — Query parameters

| Parameter | Type | Description |
|-----------|------|-------------|
| `locations` | `string[]` | Partial match on location names |
| `jobFunctions` | `string[]` | Filter by job function category |
| `companyNames` | `string[]` | Partial match on company name |
| `tags` | `string[]` | Partial match on industry tags |
| `activeOnly` | `boolean` | Default: `true` |
| `postedFrom` | `date` | Earliest posting date (ISO 8601) |
| `postedTo` | `date` | Latest posting date (ISO 8601) |
| `sortBy` | `string` | `postedAt` / `title` / `lastSyncedAt` |
| `sortDirection` | `string` | `ASC` / `DESC` (default: `DESC`) |
| `page` | `int` | Page index (0-based) |
| `size` | `int` | Page size (max 100, default 20) |

---

## Tech Stack

- Java 17 + Spring Boot 3
- Spring Data JPA + Hibernate
- MySQL 8 + Liquibase migrations
- OkHttp (API requests) + Jsoup (HTML parsing)
- MapStruct (object mapping)
- Docker + Docker Compose