import tailwindcss from "@tailwindcss/vite";
import react from "@vitejs/plugin-react";
import { configDefaults, defineConfig } from "vitest/config";

// The browser calls same-origin /api/v1/...; in development Vite forwards it to Spring Boot, so
// the browser never makes a cross-origin request (no CORS needed for local work). The end-to-end tests
// point the proxy at their own backend through EXOVERSE_API_PROXY_TARGET (see e2e/README.md).
export default defineConfig({
  plugins: [react(), tailwindcss()],
  server: {
    port: 5173,
    proxy: {
      "/api": { target: process.env.EXOVERSE_API_PROXY_TARGET ?? "http://localhost:8080", changeOrigin: false },
    },
  },
  test: {
    environment: "jsdom",
    setupFiles: ["./src/test/setup.ts"],
    css: false,
    // At most half the logical cores. Every test file builds its own jsdom, so at the default (all cores but
    // one) every worker starts jsdom, React, Testing Library and MSW at the same moment; on a busy machine
    // that starved the first test of each file past Testing Library's 1-second waits (measured in the M4
    // test-stability investigation: the same tests took 5-10 times longer than when run alone).
    maxWorkers: "50%",
    exclude: [...configDefaults.exclude, "e2e/**"], // Playwright specs, run by `npm run e2e`
  },
});
