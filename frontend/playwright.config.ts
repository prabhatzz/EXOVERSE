import { defineConfig, devices } from "@playwright/test";
import path from "node:path";
import { e2eJdbcUrl, rootPassword } from "./e2e/db";

/**
 * End-to-end tests against the real stack: Spring Boot on port 18080 with its own `exoverse_e2e`
 * database, and Vite on port 5174 proxying /api to it. The ports differ from the development servers
 * (8080, 5173), so both can run at once. Requires the local MySQL container; see e2e/README.md.
 * CI (.github/workflows/e2e.yml) runs this same configuration with CI=true: no server is reused, and an
 * HTML report is written for the job to upload when it fails.
 *
 * E2E_BASE_URL, when set, names an application that is already running (CI's Docker job and the offline
 * demonstration use the Nginx image): the same tests run against it, and Playwright starts no server.
 * That application's API must use the `exoverse_e2e` database, because the setup step replaces its rows.
 */
const RUNNING_APP_URL = process.env.E2E_BASE_URL;
const BACKEND_PORT = 18080;
const FRONTEND_PORT = 5174;
const BACKEND_DIR = path.resolve(import.meta.dirname, "../backend");
const MAVEN_WRAPPER = path.join(BACKEND_DIR, process.platform === "win32" ? "mvnw.cmd" : "mvnw");

export default defineConfig({
  testDir: "./e2e",
  forbidOnly: !!process.env.CI,
  retries: 0,
  workers: 1,
  reporter: process.env.CI ? [["list"], ["html", { open: "never" }]] : "list",
  use: {
    baseURL: RUNNING_APP_URL ?? `http://localhost:${FRONTEND_PORT}`,
    trace: "retain-on-failure",
  },
  projects: [
    { name: "seed", testMatch: /seed\.setup\.ts/ },
    { name: "chromium", use: { ...devices["Desktop Chrome"] }, dependencies: ["seed"] },
  ],
  webServer: RUNNING_APP_URL ? [] : [
    {
      command: `"${MAVEN_WRAPPER}" -q spring-boot:run`,
      cwd: BACKEND_DIR,
      url: `http://localhost:${BACKEND_PORT}/actuator/health`,
      env: {
        DB_URL: e2eJdbcUrl,
        DB_USERNAME: "root",
        DB_PASSWORD: rootPassword,
        SERVER_PORT: String(BACKEND_PORT),
      },
      timeout: 240_000,
      reuseExistingServer: !process.env.CI,
      // In CI the backend's log goes to the job output, so a failed start can be diagnosed there.
      stdout: process.env.CI ? "pipe" : "ignore",
    },
    {
      // --bypass-lock: Vite allows one dev server per project; this one runs beside your own on 5173.
      command: `npm run dev -- --port ${FRONTEND_PORT} --strictPort --bypass-lock`,
      url: `http://localhost:${FRONTEND_PORT}`,
      env: { EXOVERSE_API_PROXY_TARGET: `http://localhost:${BACKEND_PORT}` },
      timeout: 60_000,
      reuseExistingServer: !process.env.CI,
    },
  ],
});
