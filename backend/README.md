# Book Illustrator - Backend Service

Backend service for the Book Illustrator platform built with Spring Boot, PostgreSQL, and Google Gemini Developer API. It transforms book text into a structured, illustrated storybook through an asynchronous multi-step pipeline.

---

## 1. Tech Stack
* **Java 21** & **Spring Boot 3.x**
* **Spring Data JPA / Hibernate** (with Pessimistic Locking)
* **PostgreSQL 16+** (via Docker Compose)
* **Google Gemini Developer API** (`gemini-3.6-flash` / `gemini-3.1-flash-image`)
* **Maven** (with `mvnw` wrapper)

---

## 2. Prerequisites
* **Java 21+**
* **Docker & Docker Compose** (for PostgreSQL)
* **Maven 3.9+** (Optional, `./mvnw` included)

---

## 3. Environment Configuration
The backend loads configuration from the `.env` file via `me.paulschwarz:spring-dotenv`.

Copy the sample environment file:
```bash
cp .env.example .env