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
    exclude: [...configDefaults.exclude, "e2e/**"], // Playwright specs, run by `npm run e2e`
  },
});
