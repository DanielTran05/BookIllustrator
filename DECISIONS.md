# Architecture Decisions

## 1. Backend Technology

**Decision**

Use Java 21 with Spring Boot for the backend.

**Reason**

Spring Boot provides the required foundation for building REST APIs,
database access, validation, testing, and integration with external
services. Java 21 is the selected Java version for this project.

---

## 2. Database

**Decision**

Use PostgreSQL as the primary relational database.

**Reason**

The application contains relational data such as users, projects,
pipeline steps, attempts, characters, chapters, and generated assets.
PostgreSQL is suitable for modelling and querying these relationships.

---

## 3. Database Migration

**Decision**

Use Flyway for database schema migrations.

**Reason**

Database schema changes should be version-controlled and reproducible
across development environments. Flyway allows schema changes to be
tracked as migration scripts instead of relying on Hibernate to create
or modify the database schema automatically.

---

## 4. Pipeline Execution Model

**Decision**

Represent each project processing stage as a PipelineStep.

The initial pipeline consists of:

- STYLE
- CHARACTERS
- PORTRAITS
- CHAPTERS
- ILLUSTRATIONS

**Reason**

Each stage has its own lifecycle and can fail or be retried independently.
Representing the stages explicitly also allows the application to expose
progress to the user.

---

## 5. Attempt Model

**Decision**

An Attempt represents one complete execution of a PipelineStep.

A status transition does not create a new Attempt.

For example:

PENDING → RUNNING → SUCCEEDED

is one Attempt.

If the execution fails and the user retries:

Attempt 1:
PENDING → RUNNING → FAILED

Attempt 2:
PENDING → RUNNING → SUCCEEDED

**Reason**

This preserves the execution history of each pipeline step and allows
failed executions to be retried without overwriting previous attempts.

---

## 6. AI Integration

**Decision**

Keep Gemini integration behind a service layer instead of calling the
Gemini API directly from controllers.

**Reason**

This separates the application workflow from the external AI provider
and makes the Gemini integration easier to test, replace, and maintain.