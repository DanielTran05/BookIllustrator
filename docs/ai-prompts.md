# AI-Assisted Development Artifacts

This document records representative prompts that were actually used during development. The goal is to preserve the AI-assisted workflow, not to provide a transcript.

## 1. Gemini text-pipeline prompt

> Using the book context and established visual style from the previous interaction, identify the main characters suitable for visual illustration.
>
> Return at most 2 characters.
>
> For each character:
> - Provide the character's name.
> - Provide a detailed visual image-generation prompt.
> - Include age, gender, physical appearance, hair, face, body/build, clothing, and other important visual characteristics.
> - Preserve the established visual style.
>
> Return ONLY the JSON array required by the response schema.
>
> Do NOT include analysis, rationale, explanations, story summary, headings, markdown, emojis, introductory text, or text outside the JSON array.

## 2. Chapter-generation prompt

> Based on the book context and the established visual style, create exactly 1 chapter scene for illustration.
>
> Return ONLY a JSON array using the required name/prompt structure.
>
> The scene prompt must describe setting, characters present, character actions, composition, lighting, atmosphere, and relevant visual details.
>
> Reuse the established character appearances and visual style.
>
> Do NOT include literary analysis, explanation, rationale, story summary, visual style analysis, headings, markdown, emojis, introductory text, or text outside the JSON array.
>
> Maximum prompt length: 150 words. Return exactly one item.

## 3. Backend concurrency/retry prompt

> Review the existing pipeline service and implement concurrency protection so two concurrent requests cannot start the same project step or trigger duplicate Gemini calls.
>
> Keep the transaction that claims the step short; do not hold a database transaction while calling Gemini.
>
> Preserve FAILED-step retry behavior and avoid regenerating already-successful image artifacts.

## 4. Frontend testing prompt

> Inspect the existing frontend and add a small meaningful test suite for the most important components.
>
> Cover login/session behavior and ProjectDetail/pipeline states, including loading, error, persisted backend state, retry, and current-step rendering.
>
> Mock API requests. Do not call the real backend or Gemini.
>
> Do not invent UI text, endpoints, props, or component behavior. Adapt tests to the actual codebase and report the real test output.

## 5. Testing/reporting prompt

> Produce a concise TESTING.md describing the backend and frontend testing strategy, what is deliberately not tested, and the actual results of a real local test run.
>
> Do not fabricate test counts or results.

## 6. Startup/reproducibility prompt

> Make the application easy for another developer to run locally. Use .env.example for required environment variables, keep real secrets out of Git, and provide start/test scripts for the backend and frontend.
