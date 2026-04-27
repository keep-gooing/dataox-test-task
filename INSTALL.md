# INSTALL.md
## Prerequisites

| Tool | Version |
|------|--------|
| Docker & Docker Compose | latest |
| Java | 17+ |
| Maven | 3.8+ |
| MySQL | 8.0+ |

---

## Option A — Run with Docker Compose

```bash
# 1. Clone the repository
git clone <your-repo-url>
cd dataox-test-task

# 2. Build and start
docker compose up --build

# The API is available at http://localhost:8080
```

---

## Option B — Run locally

### 1. Create the database

```sql
CREATE DATABASE dataox_test;
```

### 2. Create .env file in the project root

```properties
DB_URL=jdbc:mysql://localhost:3306/dataox_test?createDatabaseIfNotExist=true&serverTimezone=UTC
DB_USERNAME=root
DB_PASSWORD=yourpassword
```

### 3. Build

```bash
mvn clean package -DskipTests
```

### 4. Run

```bash
java -jar target/dataox-test-task-0.0.1-SNAPSHOT.jar
```

---

## Triggering the scraper manually

After the app starts, trigger an immediate sync via:

```bash
curl -X POST http://localhost:8080/api/scraper/sync
```

Then check the logs:

```bash
curl http://localhost:8080/api/scraper/logs
```

---

## Scheduling

By default, the scraper runs every day at 03:00 AM.  
Override with the `SCRAPER_CRON` environment variable in `docker-compose.yaml`:

```properties
# Every hour
SCRAPER_CRON=0 0 * * * ?
```

---

## Running tests

```bash
mvn test
```