# Testing

## Testing Strategy

Testing focuses on the parts of the application where incorrect behavior would have the greatest impact: pipeline business rules on the backend and important user-facing states on the frontend.

### Backend

Backend tests focus on the pipeline service and verify:

* pipeline step ordering;
* preventing a step from starting before the previous step succeeds;
* preventing a step from starting when it is already `RUNNING`;
* preventing a step from starting when it has already `SUCCEEDED`;
* retry behavior for partially completed generation;
* persistence of pipeline progress.

External Gemini calls are not used as part of the automated tests. Gemini image generation can be replaced with the configured mock image generation so tests do not consume API quota or depend on an external service.

### Frontend

Frontend tests focus on a small number of important components rather than testing every component.

The current tests cover:

* Login form rendering and validation;
* successful login and persistence of user information;
* login API failure state;
* Project Detail rendering based on persisted pipeline state;
* correct display of the current pipeline step;
* rendering of the appropriate generation action.

The tests intentionally focus on meaningful UI states such as **loading, error, and persisted workflow state**, rather than testing every presentational element or CSS detail.

### What is deliberately not tested

The test suite does not attempt to provide full end-to-end coverage.

The following are deliberately excluded:

* every visual/presentational component;
* CSS layout and styling;
* real Gemini API calls;
* real image generation;
* browser-level E2E flows;
* third-party service behavior.

These areas are either deterministic UI details or depend on external services and therefore provide less value than testing the application's own business logic.

## Test Report

The following results are from actual local test runs.

### Backend

Run:

```bash
./mvnw test
```

Actual output:

```text
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.992 s -- in dev.phu.gradion.book_illustrator.pipeline.service.PipelineServiceTest
[INFO] 
[INFO] Results:
[INFO]
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
[INFO] Total time:  19.528 s
[INFO] Finished at: 2026-08-15T01:20:29+07:00
[INFO] ------------------------------------------------------------------------
```

### Frontend

Run:

```bash
npm test -- --runInBand
```

Actual output:

```text
Test Suites: 2 passed, 2 total
Tests:       10 passed, 10 total
Snapshots:   0 total
Time:        3.366 s
Ran all test suites related to changed files.
```

The test report above must be kept as the output of a real test run and must not be replaced with an estimated or manually invented result.

## Testing Priorities

The highest priority is correctness of the pipeline state machine and protection against invalid workflow transitions. Frontend tests then verify that important backend states are represented correctly to the user.

The combination of backend business-rule tests, frontend state tests, and mocked external AI dependencies provides deterministic coverage of the most important application behavior without requiring full E2E infrastructure.
