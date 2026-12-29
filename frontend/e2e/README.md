# End-to-end tests (Playwright)

Tests against the real backend and MySQL. The journeys (`journey.spec.ts`):

- Home → Search → Topic page: the M3 exit gate's end-to-end test, which also covers the M4 homepage.
- Home → a collection card → that collection on the Explore page → Topic page (M4).
- Topic → a related topic's own connections → the next topic (M4).
- Explore filtered by evidence label and collection, through the second page and a reload (M4).
- Search from a filtered Explore page: the terms go in the URL and switch the filters off, the results page
  through, Back and Forward move between the list and the search, and Clear search returns to all topics (M4).

No unpublished topic is reachable (`visibility.spec.ts`, M4). The fixture has a DRAFT and a RETIRED topic, each
with an alias, linked to and from published topics through a VERIFIED source. The spec first checks that the
fixture holds exactly these rows, so it cannot pass because they are missing:

- Their addresses show Topic not found.
- The top-nav search and the Explore search find neither, by whole words, exact name, exact alias or prefix.
- The collection's count on the home page and in the Explore filter, and its Explore list (with and without an
  evidence label), include published topics only.
- Neither appears in a topic's Related topics, in either direction, or in a related topic's own connections.

The whole catalogue (`catalogue.spec.ts`, M4): Explore's pages together list every topic once, as many as the page
says there are, and every topic listed opens, with a source beside each value it shows. It names no topic, so it
holds for whatever the fixture contains.

The foundation (`foundation.spec.ts`): what component tests cannot prove, because jsdom has no layout.

- A topic's measurements show value, uncertainty, unit, kind, evidence label and source; a draft value never shows.
- Back returns to the position a list was left at.
- Every search suggestion is visible when reached by keyboard, and a link leads to all results.
- Data still loads after the browser reports that it is offline.
- At phone and tablet widths no page scrolls sideways, and the search box is wide and tall enough to use.

The topic page's 3D view (`experience.spec.ts`, F3.6):

- The topic opens on its planet, a still picture. Entering draws the same planet in a real WebGL 2 context; Three.js,
  the scene chunk and the experience request load only then. Drag, keys and Reset view work, no button turns or
  zooms, and Escape leaves with the focus back on Enter observatory.
- The entered planet has its own address: a refresh keeps it and Back leaves it.
- Without WebGL 2, and with reduced motion preferred, the still picture stays, and nothing of the scene is requested.
- A real world, TRAPPIST-1e, never gets the invented planet, although its fixture has a published `PLANET_VIEWER`: it
  shows a drawing that says it is not a picture of it, and requests neither the poster nor the scene.

The shared universe (`universe.spec.ts`):

- One sky lies behind every page, without WebGL, and stays when the visitor goes on.
- A word leans towards the pointer and goes back when it leaves.
- The page scrolls as the wheel says, its parts unfold on the way, and none is left half shown.
- With reduced motion preferred everything simply stands in its place.
- There is no sound, nor anything that could make one, until it is asked for; it lasts the visit and no longer.
- Entering in one column, the planet glides to its new place and never jumps.
- On paper everything is there, dark on white.
- When the window or a phone changes shape, the planet stays lit until its new surface is ready.
- With the text at twice its size, a phone shows the whole header and no page scrolls sideways.
- At that size every word of a page's title is whole at 320 pixels, and still larger than usual.
- Close to the ground on phones and tablets, the instructions keep a contrast of at least 4.5:1.

Headless Chromium provides WebGL 2 through SwiftShader, its software renderer, so these tests need no GPU.
That was checked on Windows and in Playwright's Ubuntu 24.04 image.

## Run locally

1. Start MySQL: `docker compose -f infrastructure/docker/docker-compose.yml up -d mysql` (from the repository root).
2. Once per machine: `npx playwright install chromium` (from `frontend/`).
3. From `frontend/`: `npm run e2e`.

Playwright starts Spring Boot on port 18080 and Vite on port 5174, so your development servers on
8080 and 5173 can keep running. The backend uses its own database, `exoverse_e2e`, which it creates on
first start; Flyway migrates it. A setup step then replaces its rows with a small synthetic fixture
(`seed.setup.ts`). The development database `exoverse` is never touched.

Overrides: `EXOVERSE_MYSQL_CONTAINER`, `MYSQL_ROOT_PASSWORD` and `MYSQL_PORT` (defaults from the Compose file).

Every journey imports `test` from `same-origin.ts`, which blocks and fails any request the page makes to
another origin: the application must work without external APIs, CDNs or remote assets.

## Against a running application

With `E2E_BASE_URL` set, Playwright starts no server and tests the application at that URL, for example the
Nginx image. That application's API must use the `exoverse_e2e` database (the setup step replaces its rows),
and `EXOVERSE_MYSQL_CONTAINER` must name its MySQL container. CI's Docker job and the offline demonstration
(`infrastructure/docker/OFFLINE_DEMO.md`) run the journeys this way.

## In CI

`.github/workflows/e2e.yml` runs these tests on every pull request to `develop` and every push to `develop`;
the owner moved this forward from M8 on 20 December 2026 (decision AD-3). The job starts the Compose MySQL
service, compiles the backend, installs Chromium, and runs `npm run e2e`. GitHub sets `CI=true`, so
Playwright starts its own servers as above and never reuses one, `test.only` fails the run, the backend's
log appears in the job output, and an HTML report is written. When the job fails, the report is uploaded as
the `playwright-report` artifact (kept for 7 days); unzip it and run `npx playwright show-report <folder>`.

A second job in the same workflow, `full-stack-journeys`, builds the production images, starts MySQL, the API
and Nginx with Compose (`up --wait` returns once all three healthchecks pass), and runs the same journeys
against Nginx on port 8081 with `E2E_BASE_URL`. On failure it uploads the report and the containers' logs as
the `full-stack-report` artifact, and it always stops the stack.
