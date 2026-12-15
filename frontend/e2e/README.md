# End-to-end tests (Playwright)

Two journey tests against the real backend and MySQL:

- Home → Search → Topic page: the M3 exit gate's end-to-end test, which also covers the M4 homepage.
- Home → a collection card → that collection on the Explore page → Topic page (M4).

## Run locally

1. Start MySQL: `docker compose -f infrastructure/docker/docker-compose.yml up -d mysql` (from the repository root).
2. Once per machine: `npx playwright install chromium` (from `frontend/`).
3. From `frontend/`: `npm run e2e`.

Playwright starts Spring Boot on port 18080 and Vite on port 5174, so your development servers on
8080 and 5173 can keep running. The backend uses its own database, `exoverse_e2e`, which it creates on
first start; Flyway migrates it. A setup step then replaces its rows with a small synthetic fixture
(`seed.setup.ts`). The development database `exoverse` is never touched.

Overrides: `EXOVERSE_MYSQL_CONTAINER`, `MYSQL_ROOT_PASSWORD` and `MYSQL_PORT` (defaults from the Compose file).

## Not in CI yet

CI has no MySQL service or backend for the frontend job, so these tests run locally only. Running them in
CI belongs with the Compose services for the backend and frontend (TRAPPIST-1e Visitor Plan C2 and C4; M8).
