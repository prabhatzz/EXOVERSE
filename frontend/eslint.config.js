// ESLint for the frontend (Technical Blueprint v0.3 section 10: CI runs it after the type check).
// Recommended rules only. Run with `npm run lint`; warnings fail it as errors do.
//
// typescript-eslint reads TypeScript through the TypeScript 6.0 compiler API, which TypeScript 7.0 does
// not ship. So in package.json `typescript` is an alias of @typescript/typescript6 (used only by this
// linter), and the type check and the build run TypeScript 7 from the `typescript-7` alias.
// See the root README.md, "Frontend (local)".
import js from "@eslint/js";
import reactHooks from "eslint-plugin-react-hooks";
import reactRefresh from "eslint-plugin-react-refresh";
import { defineConfig, globalIgnores } from "eslint/config";
import tseslint from "typescript-eslint";

export default defineConfig([
  globalIgnores(["dist", "coverage", "playwright-report", "test-results"]),
  {
    files: ["**/*.{ts,tsx}"],
    extends: [js.configs.recommended, tseslint.configs.recommended],
  },
  {
    // The React rules apply to the application's React code. The end-to-end tests and the Vite and
    // Playwright configuration run in Node, not in React.
    files: ["src/**/*.{ts,tsx}"],
    extends: [reactHooks.configs.flat.recommended, reactRefresh.configs.vite],
  },
]);
