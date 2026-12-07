import { describe, expect, it } from "vitest";

describe("MSW v3 test harness (onUnhandledFrame: 'error')", () => {
  it("does not let a request without a matching handler succeed", async () => {
    const outcome = await fetch("http://127.0.0.1/__msw-unhandled-probe__").then(
      (response) => ({ ok: response.ok, status: response.status }),
      () => ({ ok: false, status: 0 }),
    );

    expect(outcome.ok).toBe(false);
  });
});
