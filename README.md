# Book Illustrator Studio

An AI-powered application that generates art styles, characters, portraits, and chapter illustrations for books through a robust, state-machine driven pipeline[cite: 1].

---

## 1. Project Overview
Book Illustrator Studio orchestrates a multi-step generative workflow[cite: 1]:
1. **Style Generation:** Generates consistent art styles from book text or custom user prompts[cite: 1].
2. **Characters Extraction:** Identifies and structures character profiles and visual descriptions[cite: 1].
3. **Portraits Generation:** Produces visual portraits for extracted characters[cite: 1].
4. **Chapters Parsing:** Extracts chapters and generates scene prompts[cite: 1].
5. **Illustrations Generation:** Renders book illustrations corresponding to each chapter[cite: 1].

Workflow progress is persisted in the database, allowing users to safely refresh pages or resume projects from any state.

---

## 2. Architecture & Tech Stack
- **Backend:** Spring Boot (Java 21), Spring Data JPA, Hibernate, Maven.
- **Frontend:** React (SPA), React Router, Axios, Context API[cite: 1, 2, 3, 5].
- **Database:** PostgreSQL (with Flyway database migrations / schema persistence).
- **AI Integration:** Google Gemini API with fallback Mock Image Generation for deterministic test runs and quota management[cite: 1, 2].

---

## 3. Prerequisites
Ensure the following tools are installed on your machine:
- **Java 21+** (JDK)
- **Node.js 18+** & **npm**
- **Docker** and **Docker Compose**
- **Git**

---

## 4. Environment Variables
Create a root `.env` file from the provided `.env.example`:

```bash
cp .env.example .env