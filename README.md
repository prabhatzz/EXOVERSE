# EXOVERSE

## Worlds beyond our own

*Explore Beyond What We Know.*

Exoverse is an immersive astronomy exploration platform that makes the mysteries of space accessible through interactive experiences, scientific discoveries, cinematic visualizations and evidence-based explanations.

Our goal is to make complex astronomical concepts easy to understand without sacrificing scientific accuracy.

## 🌌 Project Vision

Explore distant worlds, understand cosmic phenomena, discover the possibilities of the universe and experience theoretical concepts through an engaging, visually immersive platform.

## 🚀 Technology Stack

### Frontend

- React
- TypeScript
- Vite
- React Router
- Tailwind CSS
- Three.js
- React Three Fiber
- GSAP

### Backend

- Java 21
- Spring Boot
- Spring Data JPA
- Maven
- Flyway (database schema migrations only)
- Spring Security (planned for M9)

### Database

- MySQL

### Machine Learning & AI

Python for offline ML (in the separate `exoverse-ml` repository) and, from M13, the internal AI service.

**Planned ML Labs:**

1. Exoplanet Finder
2. Mars Rover Terrain Segmentation
3. Spacecraft Anomaly Detection

**AI:**

- AI Astronomy Research Assistant
- Retrieval-Augmented Generation (RAG)
- Answers cite retrieved sources; the assistant does not invent citations.

### Infrastructure & DevOps

- Docker
- Docker Compose
- GitHub Actions
- AWS
- Amazon S3
- Amazon CloudFront

## 🛰️ Product Features

### Release 1: Public Astronomy Atlas

- Interactive astronomical topic exploration.
- Exoplanets, planets, galaxies and cosmic phenomena.
- Global search and curated Explore collections.
- Experiences featuring interactive 3D viewers, simulations and What If scenarios.
- Immersive planetary and black-hole experiences.
- Evidence labels: Observed, Established, Theoretical, Hypothesis and Speculative.
- Scientific provenance for every published numerical value.

### Release 2: Intelligent Exploration

- User accounts, saved topics and exploration history.
- AI Astronomy Research Assistant grounded in scientific sources and citations.
- Exoplanet Finder: predicts candidates only. It does not confirm planets.
- Mars Rover Terrain Segmentation Lab.
- Spacecraft Anomaly Detection Lab.

ML predictions and AI-generated explanations are presented with their limitations and scientific context.

## 🔬 Scientific Integrity

Scientific honesty is a core principle of Exoverse.

We clearly distinguish between different levels of scientific evidence:

- **Observed:** What has been directly measured or seen.
- **Established:** What is strongly supported by scientific evidence.
- **Theoretical:** What follows from mathematical or physical models but is not directly confirmed.
- **Hypothesis:** A proposal that active research is still testing.
- **Speculative:** Possibilities with no current evidence.

**Under investigation** is a separate research status indicating that a subject is currently being actively investigated. It is not an evidence label.

Habitability does not mean life has been discovered, and theoretical possibilities are never presented as established scientific facts.

## 📁 Repository Structure

```text
EXOVERSE/
│
├── frontend/             # React application
├── backend/              # Java Spring Boot application
├── infrastructure/       # Docker and deployment
├── docs/                 # Project documentation
│
├── .github/
│   └── workflows/        # CI/CD pipelines
│
├── README.md
├── CLAUDE.md
├── .gitignore
└── LICENSE
```

Machine learning development, datasets, experiments and model training live in a separate repository:

**exoverse-ml**

## 🐳 Run Exoverse with Docker Compose

Requires Docker with Compose v2, and nothing else: Java and Node run in the containers. The Compose files are in
`infrastructure/docker/`. The first build downloads Maven, the libraries and the base images, so it needs a
network and several minutes. Behind a TLS-inspecting proxy, set `EXOVERSE_EXTRA_CA_CERT_PEM` first (see
`.env.example` there). It covers npm only: the API image has no such setting, so its build fails if the proxy also
re-signs `repo.maven.apache.org`.

**Development:** MySQL, the API, and the Vite dev server with hot module replacement. Stop any
`npm run dev` or Spring Boot you run yourself first, because Compose uses the same ports. From
`infrastructure/docker/`:

```powershell
docker compose up --build   # the first time, after a git pull, and after changing backend code or dependencies
docker compose up           # every other time (add -d to run it in the background)
```

From the repository root, the same command is `docker compose --project-directory infrastructure/docker up`.

- http://localhost:5173: the app. Edit files under `frontend/src` in your editor, and the browser updates
  through hot module replacement. `/api` is proxied to the API.
- http://localhost:8080/actuator/health: the API's health, including its MySQL connection.
- MySQL on `127.0.0.1:3306` (this machine only), with its data in the named volume `docker_exoverse_mysql_data`.

After changing backend code, rebuild the API with `docker compose up -d --build api`. After changing
`package.json`, `package-lock.json`, `index.html` or `vite.config.ts`, rebuild the frontend with
`docker compose up -d --build frontend`.

The app's page is served once the API is healthy, about a minute after `up` with a new database.

**Data.** A new database has the tables and no topics, so the app says that nothing is published yet. No approved
seed bundle exists, and none is invented here. Bundles are loaded only by hand, with the `seed` service, from
`infrastructure/docker/`:

```powershell
docker compose run --rm seed --bundle seed/<folder>           # dry run: checks the bundle, writes nothing
docker compose run --rm seed --bundle seed/<folder> --apply   # loads it; running it again changes nothing
```

Load topics before anything that refers to them: `--bundle`, then `--relationships`, then `--experiences`.
`backend/seed/` has a README for each kind.

**Ports in use.** Each host port has a setting: `MYSQL_PORT`, `API_PORT`, `FRONTEND_PORT` and `WEB_PORT`.

`docker compose stop` stops the services, and `docker compose down` also removes their containers. Both keep
the database volume. Only `docker compose down -v` deletes it, with all its data.

**Production images:** Nginx serves the built frontend and forwards `/api` and `/actuator/health` to the
API. From `infrastructure/docker/`:

```powershell
docker compose -f docker-compose.yml -f docker-compose.prod.yml up --build   # http://localhost:8081
```

Ports and MySQL credentials come from the environment or an uncommitted `.env` file in
`infrastructure/docker/` (see `.env.example` there).

`infrastructure/docker/OFFLINE_DEMO.md` describes the network-disconnected demonstration harness
(`node infrastructure/docker/offline-demo.mjs`), which runs these images with MySQL and the API cut off from
the internet, and the physical disconnection that the M3 demonstration needs.

## ☕ Backend (local)

Requires a JDK 21 and, for the tests, Docker (Testcontainers starts its own MySQL). Maven comes with the wrapper.
With MySQL running (`docker compose -f infrastructure/docker/docker-compose.yml up -d mysql` from the repository
root), from `backend/`:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/exoverse?useUnicode=true&characterEncoding=utf8&connectionTimeZone=UTC&forceConnectionTimeZoneToSession=true"
$env:DB_USERNAME = "exoverse"
$env:DB_PASSWORD = "exoverse_dev_password"
./mvnw spring-boot:run                       # http://localhost:8080; Flyway creates or updates the tables
./mvnw verify                                # every test
./mvnw test "-DforkCount=3"                  # the same tests in three JVMs, if the machine has memory to spare
```

## 💻 Frontend (local)

Requires Node.js 22.13.0 or newer. From `frontend/`:

```powershell
npm ci          # install exactly what package-lock.json records
npm run dev     # http://localhost:5173; /api is proxied to the backend on http://localhost:8080
npm run typecheck   # src/, then e2e/
npm run lint    # ESLint, recommended rules (frontend/eslint.config.js); warnings fail it too
npm test        # Vitest + React Testing Library + MSW (mocks exist only in tests)
npm run build
npm run e2e     # Playwright journey test against the real stack; see frontend/e2e/README.md
```

**Two TypeScript packages.** The type check and the build use TypeScript 7, installed under the alias
`typescript-7`. typescript-eslint still needs the TypeScript 6.0 compiler API, which TypeScript 7.0 does not
ship, so the package name `typescript` is an alias of `@typescript/typescript6`, used only by the linter.
Both install a `tsc` command, so `npx tsc` may run either version: use `npm run typecheck`, which runs
TypeScript 7 by its path. Upgrade TypeScript through the `typescript-7` entry. Once typescript-eslint
supports TypeScript 7 ([typescript-eslint#10940](https://github.com/typescript-eslint/typescript-eslint/issues/10940)),
return to a single `typescript` entry. (The alias is not named `@typescript/native`, the name in the
TypeScript 7.0 announcement, because typescript-eslint 8.76 already reserves that name for TypeScript 7.1 or
newer, and npm 10 and 11 then resolve the tree differently.)

## 🛠️ Project Status

Release 1 is in development. `docs/EXOVERSE_STATUS_AND_DECISIONS.md` records which milestones are complete, which
are blocked and which decisions are open.

## 📄 License

This project is licensed under the MIT License.