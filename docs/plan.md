# Project Plan

## Goal

Build a full-stack Book Illustrator application that turns a book's text into a five-step illustration workflow:

1. Style
2. Characters
3. Portraits
4. Chapters
5. Illustrations

## Implementation plan

### 1. Core project and persistence
- Model users, sessions, projects, pipeline steps, characters, and chapters.
- Persist pipeline progress in PostgreSQL so refresh/restart does not lose state.
- Store book text and generated images on the local filesystem.

### 2. Gemini text pipeline
- Send the book content once for the initial style step.
- Continue later text-generation steps with the Gemini interaction ID.
- Request structured JSON for characters and chapters.
- Enforce the hard limits of 2 characters and 1 chapter on the server.

### 3. Image pipeline
- Generate one portrait per character.
- Generate one illustration per chapter using the established style and character references.
- Skip already-generated artifacts during retry.
- Provide a mock image-generation mode so local development and tests do not consume image quota.

### 4. Pipeline reliability
- Allow only user-triggered, ordered step execution.
- Persist RUNNING / SUCCEEDED / FAILED state.
- Prevent duplicate execution with database locking and state validation.
- Allow FAILED steps to be retried.
- Recover stale RUNNING steps so a server crash cannot leave a project permanently stuck.

### 5. User experience
- Provide identity/session flow.
- Show project list and project detail.
- Show the current pipeline step and progress.
- Show loading, error, empty, and retry states.
- Restore project state from the backend after refresh.

### 6. Testing and delivery
- Add backend tests for step ordering, progress, retry, caps, and recovery.
- Add frontend tests for login and important project/pipeline states.
- Document testing strategy and real test results.
- Document architectural decisions and AI overrides.
- Provide startup/test scripts and environment examples.
