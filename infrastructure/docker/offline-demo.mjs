#!/usr/bin/env node
// The network-disconnected demonstration harness. See OFFLINE_DEMO.md for what it proves and how to run it.
//
//   node infrastructure/docker/offline-demo.mjs [--build] [--keep]
//        [--seed-bundle <dir>] [--seed-relationships <dir>] [--seed-experiences <dir>] [--seed-fixtures <dir>]
//
// It uses only Node's standard library, Docker Compose and the frontend's installed Playwright, so it runs
// unchanged on Windows, macOS and Linux. It never touches the development stack: every Compose command
// names docker-compose.offline.yml, whose project (exoverse-offline) has its own containers and volume.
import { spawnSync } from "node:child_process";
import { createHash } from "node:crypto";
import { Resolver } from "node:dns/promises";
import { existsSync, readdirSync, readFileSync, statSync } from "node:fs";
import path from "node:path";

const HERE = import.meta.dirname;
const FRONTEND = path.resolve(HERE, "../../frontend");
const PROJECT = "exoverse-offline";
const COMPOSE = ["compose", "-f", "docker-compose.yml", "-f", "docker-compose.prod.yml", "-f", "docker-compose.offline.yml"];
const JOURNEY_DATABASE = "exoverse_e2e"; // frontend/e2e/db.ts: the journeys' setup step replaces its rows
const DEMO_DATABASE = "exoverse"; // where approved seed bundles go
const SEED_KINDS = { "--seed-bundle": "--bundle", "--seed-relationships": "--relationships", "--seed-experiences": "--experiences" };
// A host the containers must not be able to reach: one name (DNS) and one address (routing).
const EGRESS_PROBES = ["http://example.com/", "http://1.1.1.1/"];
// Public DNS servers asked directly (no local cache) when checking whether this machine is disconnected.
const DNS_PROBE_SERVERS = ["1.1.1.1", "8.8.8.8"];

function parseArguments(argv) {
  const options = { build: false, keep: false, seeds: [], fixtures: null };
  for (let i = 0; i < argv.length; i++) {
    const argument = argv[i];
    if (argument === "--build") options.build = true;
    else if (argument === "--keep") options.keep = true;
    else if (argument in SEED_KINDS || argument === "--seed-fixtures") {
      const value = argv[++i];
      if (!value || !existsSync(value) || !statSync(value).isDirectory()) fail(`${argument} needs an existing directory`);
      if (argument === "--seed-fixtures") options.fixtures = path.resolve(value);
      else options.seeds.push({ flag: SEED_KINDS[argument], directory: path.resolve(value) });
    } else fail(`unknown argument ${argument} (see OFFLINE_DEMO.md)`);
  }
  // Relationships and experiences refer to topics, so a main bundle is always loaded before them.
  if (options.seeds.length > 0 && !options.seeds.some((seed) => seed.flag === "--bundle")) {
    fail("--seed-relationships and --seed-experiences need --seed-bundle: this run's database starts empty");
  }
  options.seeds.sort((a, b) => (b.flag === "--bundle") - (a.flag === "--bundle"));
  if (options.fixtures && !options.seeds.some((seed) => seed.flag === "--bundle")) {
    fail("--seed-fixtures applies only with --seed-bundle");
  }
  return options;
}

function fail(message) {
  console.error(`offline-demo: ${message}`);
  process.exit(2);
}

/** Thrown when Ctrl+C ended the command that was running, so the run stops there and still cleans up. */
class Interrupted extends Error {}

/** Without a listener Ctrl+C would end this script at once and leave the stack running. */
let interrupted = false;
process.on("SIGINT", () => { interrupted = true; });

/** `result` is what a command that has just ended returned; without one, only Ctrl+C itself is checked. */
function checkInterrupted({ signal, status } = {}) {
  // 130: a program that ended itself on SIGINT (Docker, Playwright). 0xC000013A: Windows ended it on Ctrl+C.
  if (interrupted || signal === "SIGINT" || status === 130 || status === 0xc000013a) throw new Interrupted("interrupted");
}

/** Runs a command with its output shown; returns the exit code. */
function run(command, args, { cwd = HERE, env = {} } = {}) {
  const result = spawnSync(command, args, { cwd, env: { ...process.env, ...env }, stdio: "inherit" });
  if (result.error) throw result.error;
  checkInterrupted(result);
  return result.status;
}

/** Runs a command and returns its exit code and standard output (standard error is shown). */
function capture(command, args, { cwd = HERE, env = {} } = {}) {
  const result = spawnSync(command, args, { cwd, env: { ...process.env, ...env }, encoding: "utf8", stdio: ["ignore", "pipe", "inherit"] });
  if (result.error) throw result.error;
  checkInterrupted(result);
  return { status: result.status, stdout: result.stdout };
}

const compose = (args, database) => run("docker", [...COMPOSE, ...args], { env: { OFFLINE_DATABASE: database } });
// Starts or updates the stack from local images only: nothing is pulled or built.
const up = (database) => compose(["up", "--detach", "--wait", "--wait-timeout", "300", "--pull", "never", "--no-build"], database);

const results = [];
function record(check, status, detail = "") {
  results.push({ check, status, detail });
  console.log(`\n[${status}] ${check}${detail ? `: ${detail}` : ""}\n`);
  return status === "PASS";
}

async function httpStatus(url, timeout = 10_000) {
  let answer;
  try {
    const response = await fetch(url, { signal: AbortSignal.timeout(timeout) });
    answer = { status: response.status, body: await response.text() };
  } catch (error) {
    answer = { status: 0, body: String(error) };
  }
  checkInterrupted();
  return answer;
}

/**
 * Whether this machine itself can reach the internet. It is reported as disconnected only when it can neither
 * reach a public address or name over HTTP nor resolve a public name through public DNS servers. A script cannot
 * see cables or radios, so the person running the demonstration still confirms the physical disconnection.
 */
async function machineNetwork() {
  const reached = [];
  for (const url of EGRESS_PROBES) {
    const { status } = await httpStatus(url, 5_000);
    if (status !== 0) reached.push(url);
  }
  const resolver = new Resolver({ timeout: 3_000, tries: 1 });
  resolver.setServers(DNS_PROBE_SERVERS);
  try {
    await resolver.resolve4("example.com");
    reached.push(`DNS via ${DNS_PROBE_SERVERS.join(", ")}`);
  } catch {
    // no answer: what a disconnected machine gives
  }
  checkInterrupted();
  return reached;
}

/** The probes that a service's container reached; an empty list means every probe was blocked. */
function containerEgress(service) {
  return EGRESS_PROBES.filter((url) =>
    run("docker", [...COMPOSE, "exec", "-T", service, "wget", "-q", "-T", "5", "-O", "/dev/null", url], { env: { OFFLINE_DATABASE: JOURNEY_DATABASE } }) === 0);
}

/** What was demonstrated: without this, a saved summary could not be tied to a commit, an image or a bundle. */
const provenance = [];
function recordProvenance(options, images) {
  const commit = capture("git", ["rev-parse", "HEAD"]);
  const changes = capture("git", ["status", "--porcelain", "--untracked-files=no"]);
  provenance.push(`run at ${new Date().toISOString()}`, commit.status !== 0 || changes.status !== 0
    ? "checkout unknown: git failed"
    : `checkout ${commit.stdout.trim()}${changes.stdout.trim() === "" ? "" : ", with uncommitted changes"}`);
  for (const image of images) {
    provenance.push(`image ${image} ${capture("docker", ["image", "inspect", "--format", "{{.Id}} created {{.Created}}", image]).stdout.trim()}`);
  }
  for (const seed of options.seeds) {
    for (const name of readdirSync(seed.directory).filter((file) => file.endsWith(".json")).sort()) {
      const sha256 = createHash("sha256").update(readFileSync(path.join(seed.directory, name))).digest("hex");
      provenance.push(`${seed.flag.slice(2)} ${name} sha256 ${sha256}`);
    }
  }
  console.log(provenance.join("\n"));
}

async function main(options) {

  // The merged configuration, read before anything runs: the project name guards the `down --volumes`
  // below, and the password and port follow any .env settings.
  const config = capture("docker", [...COMPOSE, "config", "--format", "json"], { env: { OFFLINE_DATABASE: JOURNEY_DATABASE } });
  if (config.status !== 0) fail("docker compose config failed");
  const merged = JSON.parse(config.stdout);
  if (merged.name !== PROJECT) fail(`refusing to run: the project is "${merged.name}", not "${PROJECT}"`);
  const rootPassword = merged.services.mysql.environment.MYSQL_ROOT_PASSWORD;
  const mysqlContainer = merged.services.mysql.container_name;
  const webPort = merged.services.web.ports[0].published;
  const appUrl = `http://127.0.0.1:${webPort}`;

  if (options.build) {
    console.log("Building the production images (this step needs the network) ...");
    if (compose(["build"], JOURNEY_DATABASE) !== 0) fail("the image build failed");
  }
  // Every image must already be on this machine: `up` below never pulls or builds.
  const images = [merged.services.mysql.image, merged.services.api.image, merged.services.web.image];
  for (const image of images) {
    if (capture("docker", ["image", "inspect", "--format", "{{.Id}}", image]).status !== 0) {
      fail(`image ${image} is missing: run once with --build while the network is still connected`);
    }
  }

  recordProvenance(options, images);

  // Recorded first, before the stack exists. NOT MET is not a failure: an online run is a rehearsal.
  const machineReached = await machineNetwork();
  const disconnected = record("this machine's network is disconnected", machineReached.length === 0 ? "PASS" : "NOT MET",
    machineReached.length === 0 ? "no public address, name or DNS server answered" : `reached: ${machineReached.join(", ")}; this run is a rehearsal`);

  // A clean start: this project's containers and its own database volume only.
  stackTouched = true;
  compose(["down", "--volumes", "--remove-orphans"], JOURNEY_DATABASE);

  if (!record("stack starts from local images with no network access", up(JOURNEY_DATABASE) === 0 ? "PASS" : "FAIL")) {
    compose(["ps", "--all"], JOURNEY_DATABASE);
    compose(["logs", "--no-color", "--tail", "100"], JOURNEY_DATABASE);
    return finish(options, appUrl);
  }

  // The isolation itself: the network has no gateway, MySQL and the API are on nothing else, and the API
  // cannot reach the internet by name or by address.
  const network = capture("docker", ["network", "inspect", "--format", "{{.Internal}}", `${PROJECT}_offline`]);
  const internal = network.stdout.trim() === "true";
  const attachments = ["mysql", "api"].map((service) => {
    const id = capture("docker", [...COMPOSE, "ps", "--quiet", service], { env: { OFFLINE_DATABASE: JOURNEY_DATABASE } }).stdout.trim();
    const networks = capture("docker", ["inspect", "--format", "{{range $name, $_ := .NetworkSettings.Networks}}{{$name}} {{end}}", id]).stdout.trim();
    return `${service}: ${networks}`;
  });
  const onlyOffline = attachments.every((line) => line.split(": ")[1] === `${PROJECT}_offline`);
  record("MySQL and the API are only on an internal network", internal && onlyOffline ? "PASS" : "FAIL",
    `internal=${internal}; ${attachments.join("; ")}`);
  const apiReached = containerEgress("api");
  record("the API container cannot reach the internet", apiReached.length === 0 ? "PASS" : "FAIL",
    apiReached.length === 0 ? `blocked: ${EGRESS_PROBES.join(", ")}` : `reached: ${apiReached.join(", ")}`);
  // Nginx is also on host-facing, a normal network, only so that its port can be published. While this machine
  // is online that network has a route out; once the machine is disconnected it has none. Reaching out while
  // the machine is disconnected would be a failure.
  const webReached = containerEgress("web");
  const webBlocked = webReached.length === 0;
  record("the Nginx container cannot reach the internet", webBlocked ? "PASS" : disconnected ? "FAIL" : "NOT MET",
    webBlocked ? `blocked: ${EGRESS_PROBES.join(", ")}`
      : `reached: ${webReached.join(", ")}${disconnected ? "" : " (expected while this machine is online)"}`);

  const health = await httpStatus(`${appUrl}/actuator/health`);
  record("health through Nginx is UP (it includes the MySQL connection)", health.status === 200 ? "PASS" : "FAIL",
    `HTTP ${health.status} ${health.body.slice(0, 80)}`);

  // The repository's Playwright journeys against Nginx, with the synthetic fixture in exoverse_e2e. Their
  // shared `test` (frontend/e2e/same-origin.ts) fails any test whose page requests another origin.
  const journeys = run(process.execPath, [path.join(FRONTEND, "node_modules/@playwright/test/cli.js"), "test"], {
    cwd: FRONTEND,
    env: { E2E_BASE_URL: appUrl, EXOVERSE_MYSQL_CONTAINER: mysqlContainer, MYSQL_ROOT_PASSWORD: rootPassword },
  });
  record("Playwright journeys pass against the offline stack", journeys === 0 ? "PASS" : "FAIL");

  if (options.seeds.length === 0) {
    record("approved seed bundle loads offline", "SKIPPED",
      "no bundle was given; none is approved yet, so this run is not the M3 demonstration");
  } else {
    await loadSeeds(options, appUrl);
  }
  return finish(options, appUrl);
}

/** Points the API at the demonstration database, then loads each bundle there: a dry run, then --apply. */
async function loadSeeds(options, appUrl) {
  if (!record("API restarts on the demonstration database", up(DEMO_DATABASE) === 0 ? "PASS" : "FAIL")) return;
  for (const seed of options.seeds) {
    const mounts = ["-v", `${seed.directory}:/seed/input:ro`];
    const loaderArgs = [seed.flag, "/seed/input", "--allow-remote"];
    if (seed.flag === "--bundle") {
      mounts.push("-v", `${options.fixtures ?? path.resolve(HERE, "../../backend/src/test/resources/fixtures/nasa")}:/seed/fixtures:ro`);
      loaderArgs.push("--fixtures", "/seed/fixtures");
    }
    // The loader is the reviewed command-line tool already in the API image (backend/seed/*/README.md),
    // run in a one-off container on the same internal network. It gets the API's database settings.
    const loader = (extra) => run("docker", [...COMPOSE, "run", "--rm", "--no-deps", "--pull", "never", "-T", ...mounts, "--entrypoint", "java", "api",
      "-Dloader.main=com.exoverse.seed.SeedMain", "-cp", "/app/app.jar", "org.springframework.boot.loader.launch.PropertiesLauncher",
      ...loaderArgs, ...extra], { env: { OFFLINE_DATABASE: DEMO_DATABASE } });
    const label = `${seed.flag.slice(2)} ${seed.directory}`;
    if (!record(`seed dry run: ${label}`, loader([]) === 0 ? "PASS" : "FAIL")) return;
    if (!record(`seed apply: ${label}`, loader(["--apply"]) === 0 ? "PASS" : "FAIL")) return;
  }
  // Every topic the main bundle publishes must be served through Nginx.
  for (const seed of options.seeds.filter((entry) => entry.flag === "--bundle")) {
    const bundle = JSON.parse(readFileSync(path.join(seed.directory, "bundle.json"), "utf8"));
    for (const topic of bundle.topics.filter((entry) => entry.publicationStatus === "PUBLISHED")) {
      const response = await httpStatus(`${appUrl}/api/v1/topics/${encodeURIComponent(topic.slug)}`);
      record(`topic served offline: ${topic.slug}`, response.status === 200 ? "PASS" : "FAIL", `HTTP ${response.status}`);
      console.log(`  open ${appUrl}/topic/${topic.slug} (with --keep)`);
    }
  }
}

function finish(options, appUrl) {
  console.log("\nOffline demonstration harness");
  for (const line of provenance) console.log(`  ${line}`);
  for (const { check, status, detail } of results) console.log(`  ${status.padEnd(7)} ${check}${detail ? ` (${detail})` : ""}`);
  const failed = results.some((result) => result.status === "FAIL");
  console.log(failed ? "\nResult: FAILED" : "\nResult: all checks that ran passed");
  // The conditions this run can observe. Whether the bundle is the owner-approved one is the owner's
  // confirmation, never this script's: it only reports what it saw.
  const notMet = [];
  if (failed) notMet.push("a check failed");
  if (options.seeds.every((seed) => seed.flag !== "--bundle")) notMet.push("no seed bundle was loaded");
  if (results.some((result) => result.status === "NOT MET")) notMet.push("the machine or a container was still online");
  if (results.some((result) => result.status === "SKIPPED")) notMet.push("a check was skipped");
  console.log(notMet.length === 0
    ? "M3 demonstration conditions observed: all. M3 still needs the owner's confirmation that the bundle loaded is the approved TRAPPIST-1e bundle."
    : `M3 demonstration conditions not met: ${notMet.join("; ")}. M3 stays blocked (OFFLINE_DEMO.md).`);
  if (options.keep) {
    console.log(`\nThe stack is still running at ${appUrl}. Stop it with:`);
    console.log(`  docker ${COMPOSE.join(" ")} down --volumes`);
  } else {
    compose(["down", "--volumes", "--remove-orphans"], JOURNEY_DATABASE);
  }
  // exitCode rather than process.exit(): fetch's sockets close first (Node on Windows can abort otherwise).
  process.exitCode = failed ? 1 : 0;
}

/** True once this run has begun to replace the project's containers and volume, so there is something to remove. */
let stackTouched = false;
const options = parseArguments(process.argv.slice(2));
try {
  await main(options);
} catch (error) {
  // An error or Ctrl+C part-way: no summary, no result, and nothing left running unless --keep asks for it.
  console.error(`\noffline-demo: stopped before the end: ${error instanceof Interrupted ? "interrupted" : error.stack}`);
  if (stackTouched && !options.keep) {
    spawnSync("docker", [...COMPOSE, "down", "--volumes", "--remove-orphans"],
      { cwd: HERE, env: { ...process.env, OFFLINE_DATABASE: JOURNEY_DATABASE }, stdio: "inherit" });
  }
  process.exitCode = error instanceof Interrupted ? 130 : 1;
}
