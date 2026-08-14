# Architecture & Design Decisions

## Decision 1 — Stack and storage

**Decision:** Use Spring Boot + PostgreSQL for the backend, React for the frontend, and Flyway for database migrations.

The backend uses Spring Data JPA for persistence, while PostgreSQL stores users, sessions, projects, pipeline steps, characters, and generated-content metadata.

**Why:** This stack is simple enough for the assignment while still providing transactional database operations and persistent workflow state. PostgreSQL was preferred over an in-memory solution because pipeline progress must survive application restarts and page refreshes.

**AI override:** AI initially suggested introducing more infrastructure such as Redis, Kafka, or a separate job queue for the pipeline. I deliberately did not adopt that recommendation because the current application is a single-application assignment and does not require distributed processing. Adding those components would increase complexity without solving a demonstrated requirement.

---

## Decision 2 — Model pipeline progress in the database

**Decision:** Represent the illustration workflow using persisted `PipelineStep` records rather than keeping the current step only in frontend state.

Each project has ordered pipeline steps with statuses such as:

* `PENDING`
* `RUNNING`
* `SUCCEEDED`
* `FAILED`

The backend validates the previous step before allowing the next step to start.

This means a page refresh does not reset the workflow. The frontend reloads the project and pipeline state from the backend and reconstructs the UI from the persisted state.

**Why:** The database is the source of truth for workflow progress. Browser state is temporary and cannot safely represent a persistent pipeline.

**AI override:** AI suggested relying more heavily on frontend state to control the current pipeline step. I rejected this because it would allow the UI to become inconsistent with the backend after a refresh, a second browser tab, or another request.

---

## Decision 3 — Prevent duplicate execution

**Decision:** A pipeline step cannot be started when its persisted status is already `RUNNING` or `SUCCEEDED`.

The backend performs the validation before changing the step to `RUNNING`.

The step transition is persisted inside a transaction, with the start operation using a separate transaction boundary where appropriate:

```java
@Transactional(propagation = Propagation.REQUIRES_NEW)
```

The frontend also reflects the `RUNNING` state, but frontend disabling is treated only as a UX improvement, not as the concurrency protection.

**Why:** A user can refresh the page, double-click a button, open multiple tabs, or send duplicate requests. Therefore duplicate-execution protection must exist on the backend.

**AI override:** AI suggested treating the frontend loading/disabled state as the primary protection against duplicate generation. I deliberately rejected that approach because frontend state cannot protect against concurrent HTTP requests.

---

## Decision 4 — Retry only missing work

**Decision:** Retry operations should reuse successfully persisted results instead of regenerating everything.

For example, when generating character portraits, characters that already have a `portraitPath` are skipped:

```java
if (character.getPortraitPath() != null) {
    continue;
}
```

This allows a partially completed generation operation to continue from the missing items.

**Why:** Gemini is an external dependency and generation can fail because of network errors, API errors, or quota limits. Persisting successful results makes retries incremental and avoids unnecessary API calls.

**AI override:** AI initially proposed simply restarting the entire generation operation on failure. I changed this to an incremental retry approach because regenerating already-successful characters wastes API quota and can also produce inconsistent visual results.

---

## Decision 5 — Gemini interaction continuity and image-generation fallback

**Decision:** Related text-generation steps preserve the Gemini interaction ID returned by the previous interaction. The latest interaction ID is persisted and passed to the next generation request when continuation is required.

Image generation is additionally configurable through:

```yaml
gemini:
  mock-image-generation: true
```

When mock mode is enabled, a local image is returned instead of consuming the Gemini image-generation API.

**Why:** Continuing the interaction helps preserve book/style context across generation steps. Mock image generation makes development and automated testing deterministic and avoids consuming Gemini quota.

**AI override:** AI suggested depending entirely on the live Gemini image API for the generation pipeline. I deliberately added mock image generation because the image API is quota-limited and external. This allows the pipeline and tests to be verified even when real image generation is unavailable.

---

## Decision 6 — If I had one more day

If I had one additional day, I would prioritize **hardening concurrency and integration behavior** rather than adding new user-facing features.

Specifically, I would:

1. Add a stronger database-level concurrency test for two simultaneous requests attempting to start the same pipeline step.
2. Add an integration test covering the complete five-step happy path with Gemini mocked.
3. Improve failure/retry state handling so failed long-running operations are easier to resume and diagnose.
4. Review API error responses and make them more consistent for frontend handling.

I would not spend the additional day adding Redis, Kafka, a distributed job queue, or a more complex authentication system because those would increase infrastructure complexity without being necessary for the current requirements.
