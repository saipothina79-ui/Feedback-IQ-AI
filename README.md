# AI Product Feedback Intelligence (FeedbackIQ)

A small, production-style system that turns raw product feedback into decision-ready signals: sentiment, key themes, and emerging clusters. It’s designed like an internal product analytics tool—simple UI, clean APIs, and a separate inference service—so it reads like real engineering work instead of a notebook demo.

## What it does

- Ingests feedback from users (support tickets, app reviews, surveys).
- Performs real-time analysis:
  - Sentiment score + label (positive / neutral / negative)
  - Theme extraction (top keywords)
  - “Urgency” score (simple heuristic from sentiment intensity + cue words)
- Builds topic clusters on demand across stored feedback (TF‑IDF + KMeans) and surfaces:
  - Cluster name (derived from top terms)
  - Cluster size and representative terms
- Provides a dashboard to search, filter, and monitor trends.

## Why this is relevant for an AI/Software Engineering internship

This project is intentionally built as an **AI system**, not just a model:
- **TypeScript frontend**: a usable dashboard with filters, charts, and forms
- **Java backend services**: REST API, persistence, validation, and service boundaries
- **AWS-ready design**: containerized services, stateless APIs, and clear environment config
- **AI inference service**: separated FastAPI service for maintainability and independent scaling
- **Model + data pipeline concerns**: inference contracts, clustering batch job endpoint, and predictable outputs

## Tech stack

- **Frontend:** React + TypeScript (Vite), Recharts
- **Backend:** Java 17, Spring Boot, Spring Data JPA
- **AI / ML Service:** Python 3.11, FastAPI, scikit‑learn, vaderSentiment
- **Database:** Postgres
- **DevOps:** Docker, docker-compose

## Quick start (Docker)

Prereqs: Docker Desktop

1) From the repo root:
- Run: `docker compose up --build`

2) Open:
- UI: http://localhost:3000
- Backend API: http://localhost:8080/api
- ML service health: http://localhost:8000/health

The first boot will create the database tables automatically.

## How to use

1) Submit feedback in the “New feedback” panel.
2) Use filters (sentiment, urgency, search) to explore.
3) Click “Rebuild clusters” to generate topic clusters across all stored feedback.
4) Use the “Clusters” panel to spot what’s trending.

## API overview

Backend (Spring Boot):
- POST `/api/feedback` — create feedback (text, source, optional product area)
- GET `/api/feedback` — list feedback (supports query params)
- GET `/api/stats` — sentiment and urgency counts
- POST `/api/clusters/rebuild` — recompute clusters
- GET `/api/clusters` — list current clusters

ML service (FastAPI):
- POST `/analyze` — sentiment + keywords + urgency for a single text
- POST `/cluster` — clustering for a list of texts (TF‑IDF + KMeans)
- GET `/health` — health check

## Notes on “AI” choices

This repo intentionally avoids giant model downloads so it runs quickly in Docker:
- Sentiment uses **VADER** (fast, no extra corpora)
- Themes use **TF‑IDF keywords**
- Clustering uses **KMeans** (sensible baseline)

If you want LLM summaries, there’s a safe extension point in the ML service:
- Set `LLM_PROVIDER=openai` and `OPENAI_API_KEY=...` and the service will generate short summaries. By default it uses deterministic local summaries so the project runs out-of-the-box.

## Repo layout

- `frontend/` — React TypeScript UI
- `backend-java/` — Spring Boot API + Postgres persistence
- `ml-service/` — FastAPI inference + clustering
- `docker-compose.yml` — local orchestration

## Suggested “resume bullets” (you can paste and customize)

- Built a containerized feedback intelligence platform (React/TypeScript + Spring Boot + FastAPI) that converts raw customer feedback into sentiment, themes, urgency scoring, and topic clusters.
- Designed clean service boundaries between Java REST APIs and a Python inference microservice, improving maintainability and enabling independent scaling of ML workloads.
- Implemented TF‑IDF + KMeans clustering to identify emerging product issues and surfaced cluster insights through a searchable dashboard with trend metrics.
- Delivered a reproducible developer experience using Docker Compose (Postgres + API + inference + UI) with health checks and environment-based configuration.

## License

MIT (see LICENSE).
