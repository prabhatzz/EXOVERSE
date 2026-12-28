# Network-disconnected demonstration harness

Technical Blueprint v0.3 sets the M3 exit gate as: "the slice demoed end to end from a clean docker compose up
with the network disconnected". This harness rehearses that demonstration and checks it. **It does not complete
M3.** M3 stays blocked until the owner-approved TRAPPIST-1e seed bundle exists (`backend/seed/trappist-1e/`,
intentionally empty today) and the demonstration below has been run with it, on a machine whose network is
actually disconnected.

## What it checks

`offline-demo.mjs` starts the production images (MySQL, the API and Nginx) as their own Compose project,
`exoverse-offline`, from a fresh database volume, and reports each check as PASS, FAIL or SKIPPED:

1. All three images (`mysql:8.4`, `exoverse-api:local`, `exoverse-web:local`) are already on this machine,
   and the stack starts from them: nothing is pulled or built (`--pull never --no-build`; the seed loader's
   one-off container also uses `--pull never`). A missing image stops the run before anything starts.
2. **This machine's network is disconnected.** PASS only when this machine can reach neither `example.com`
   nor `1.1.1.1` over HTTP and gets no answer from the public DNS servers `1.1.1.1` and `8.8.8.8`. Otherwise
   NOT MET: the run is a rehearsal. A script cannot see cables or radios; see "Physical disconnection" below.
3. MySQL and the API are attached only to an `internal` Docker network, which has no gateway, so they cannot
   reach the internet or this machine. Nginx is also on a second network, only so that Docker can publish
   its port (Docker publishes no port from an internal network). Nginx serves files and forwards to the API.
4. From the API container, a request to `example.com` (by name) and to `1.1.1.1` (by address) must fail.
5. The same requests from the Nginx container. Its second network has a route out while this machine is
   online, so they may succeed during a rehearsal (NOT MET); on a disconnected machine they must fail, and
   success there is a FAIL.
6. `/actuator/health` through Nginx is UP, which includes the API's MySQL connection.
7. The repository's Playwright journeys (`frontend/e2e`) pass against Nginx, with their synthetic fixture in
   the `exoverse_e2e` database. Every journey also fails if the page requests anything from another origin
   (`frontend/e2e/same-origin.ts`): an external API, CDN, font or image would be caught.
8. Only when bundles are given: the API is switched to the `exoverse` database, each bundle is loaded with
   the reviewed seed loader (`com.exoverse.seed.SeedMain`, run from the API image on the same internal
   network) as a dry run and then with `--apply`, and every PUBLISHED topic in the main bundle must be served
   through Nginx.

The harness creates no content. With no bundle given, check 8 is SKIPPED. The synthetic journey fixture
proves that the journeys work; it is never evidence for M3. Only an owner-approved bundle may be passed to it.

The last line of the summary states whether this run observed every M3 demonstration condition: no FAIL, no
NOT MET, no SKIPPED, and a main bundle loaded. Even then it is not the owner's acceptance: whether the bundle
is the approved TRAPPIST-1e bundle, and whether M3 is met, are the owner's to confirm.

## Run it

From the repository root, with Docker running and the frontend's dependencies and Chromium installed
(`npm ci` and `npx playwright install chromium` in `frontend/`):

```powershell
# Once, while still online: build the images, then run every check.
node infrastructure/docker/offline-demo.mjs --build

# Later, with or without a network: run every check from the local images.
node infrastructure/docker/offline-demo.mjs

# The M3 demonstration, once the bundle is approved: disconnect the network (below), then
node infrastructure/docker/offline-demo.mjs --seed-bundle backend/seed/trappist-1e --keep
```

## Physical disconnection

For the M3 demonstration the machine itself is disconnected, not only the containers:

1. While still online, from the repository root: install the frontend's dependencies and Chromium
   (`npm ci` and `npx playwright install chromium` in `frontend/`), then run
   `node infrastructure/docker/offline-demo.mjs --build` once. This builds `exoverse-api:local` and
   `exoverse-web:local`; `mysql:8.4` must also be present (`docker image inspect mysql:8.4`).
2. Disconnect every network path of the machine: turn Wi-Fi off (or airplane mode), unplug any Ethernet cable,
   and disconnect VPN, mobile tethering and any USB or Bluetooth network adapter. Docker Desktop keeps
   running: its containers talk over its own virtual network, which needs no internet.
3. Confirm by hand that the machine is offline, for example by opening any public website in a browser.
4. Run the demonstration command above. Check 2 must be PASS, and so must every other check.
5. With `--keep`, show the application in a browser at `http://127.0.0.1:8082`, then stop the stack with the
   command the harness prints. Reconnect afterwards.

The summary is the record of the run. It names the time, the Git commit (and whether tracked files had
uncommitted changes), the three image ids and the SHA-256 of every bundle file, beside the machine's state. An online run, or a run without
the approved bundle, is a rehearsal only.

| Option | Meaning |
| --- | --- |
| `--build` | Build the production images first. This needs the network (Maven and npm downloads). |
| `--keep` | Leave the stack running afterwards (on `http://127.0.0.1:8082`), to show it in a browser. The command to stop it is printed. |
| `--seed-bundle <dir>` | An approved bundle (`bundle.json`, `measurements.json`) to load into the `exoverse` database. |
| `--seed-relationships <dir>`, `--seed-experiences <dir>` | Approved relationship or experience bundles, always loaded after the main bundle, which must be given too. |
| `--seed-fixtures <dir>` | The archive fixtures that fixture-origin measurements are checked against (default `backend/src/test/resources/fixtures/nasa`). |

Settings: `OFFLINE_WEB_PORT` (default 8082) and the `MYSQL_*` variables, from the environment or
`infrastructure/docker/.env`. Behind a TLS-inspecting proxy, `--build` needs `EXOVERSE_EXTRA_CA_CERT_PEM`
(see `.env.example`) for npm; the API image has no such setting.

Exit codes: 0 all checks that ran passed, 1 a check failed, 2 bad usage or missing images, 130 interrupted.
Ctrl+C or an unexpected error also removes the stack, unless `--keep` was given.

## What it never touches

Every Compose command names `docker-compose.offline.yml`, whose project name is `exoverse-offline`; the script
refuses to run under any other name. Its MySQL container is `exoverse-offline-mysql`, it publishes no MySQL
port, and its volume is `exoverse-offline_exoverse_mysql_data`, which the harness removes at the end (unless
`--keep`). The development stack, `exoverse-mysql` and `docker_exoverse_mysql_data` are not touched.

## What it does not prove

- The browser and Playwright run on this machine and reach Nginx through its published port. During a
  rehearsal this machine's own network is still connected: the internal network proves that the API and
  MySQL need no internet, and the same-origin check proves that the pages need none. Only a run with check 2
  PASS is a run on a disconnected machine.
- It cannot tell whether a bundle is owner-approved. The loader validates the bundle; approval is recorded by
  the owner, not by this harness.
- A clean `docker compose up` for the gate means these production images. The development stack (Vite) is not
  what is demonstrated.
