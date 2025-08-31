# News Search UI
React + Vite single-page app for the News Search Microservice (consumes the Spring Boot backend).

> This is a lightweight UI with minimal use of css 

---

## Stack
- React (JSX)
- Vite (dev server & build)
- Node 20+
- npm
- Vitest (unit tests) — optional but recommended
- Built assets served via Nginx in Docker (production)

---

## What this UI provides
- Search box to query news (keyword)
- Pagination (previous / next)
- Offline toggle (uses backend `offline=true` endpoint which reads local sample data)
- Displays: source (website), article title/headline, description, article URL, published date
- Shows time taken for a request (measured client-side)
- Uses HATEOAS links from backend when available

---

## Prerequisites
- Node.js 20.x (or compatible)
- npm (8+)
- Backend running and accessible (default `http://localhost:8080`)

---

## Environment variables (local / production)
Vite requires env variables prefixed with `VITE_` for usage in client code:

- `VITE_NEWS_SEARCH_API_BASE_URL` — base URL of the backend API (default `http://localhost:8080`)

Example `.env.development` (local dev):

> Note: In Docker, pass `VITE_NEWS_SEARCH_API_BASE_URL` at build time or use runtime replacement via nginx config.

---

## Local Development (fast)
```bash
# 1. Install
npm install

# 2. Run dev server (hot module reload)
npm run dev
# Vite dev server default port: 5173 -> http://localhost:5173

# 2. Run test
npm run test

# Build production bundle
npm run build
# Dist output (Vite): ./dist

npm run preview
# starts a lightweight preview server (default port 4173 unless changed)

# Build docker image (assumes Dockerfile present)
docker build -t news-frontend:latest .

# Run container and map port 80 of container to host 3000
docker run -d -p 3000:80 \
  -e VITE_NEWS_SEARCH_API_BASE_URL=http://localhost:8080 \
  --name news-frontend news-frontend:latest
# UI will be available at http://localhost:3000

```
---

## How to run against local backend (step-by-step)
- Start backend (see backend README). Default backend URL: http://localhost:8080.
- Set VITE_NEWS_SEARCH_API_BASE_URL=http://localhost:8080.
- npm install
- npm run dev
- Open http://localhost:5173 and test search by keyword (e.g., apple).
