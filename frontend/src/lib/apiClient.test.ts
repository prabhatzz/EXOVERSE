import { http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";
import { problemResponse, SEARCH_URL } from "../test/searchFixtures";
import { server } from "../test/msw/server";
import { ApiError, apiGet } from "./apiClient";
import { shouldRetry } from "./queryClient";

describe("apiGet", () => {
  it("requests /api/v1 with URL-encoded query parameters and parses the JSON body", async () => {
    const seen: URL[] = [];
    server.use(
      http.get(SEARCH_URL, ({ request }) => {
        seen.push(new URL(request.url));
        return HttpResponse.json({ ok: true });
      }),
    );

    const body = await apiGet<{ ok: boolean }>("/topics/search", { q: "a&b=c d", page: 0, size: 8 });

    expect(body).toEqual({ ok: true });
    expect(seen[0]?.pathname).toBe("/api/v1/topics/search");
    expect(seen[0]?.searchParams.get("q")).toBe("a&b=c d");
    expect(seen[0]?.searchParams.get("page")).toBe("0");
    expect(seen[0]?.searchParams.get("size")).toBe("8");
  });

  it("turns a problem+json response into an ApiError carrying the status and problem body", async () => {
    server.use(http.get(SEARCH_URL, () => problemResponse(400, "urn:exoverse:error:validation-failed", "Validation Failed")));

    const error = await apiGet("/topics/search", { q: "x" }).catch((e: unknown) => e);

    expect(error).toBeInstanceOf(ApiError);
    expect((error as ApiError).status).toBe(400);
    expect((error as ApiError).problem?.type).toBe("urn:exoverse:error:validation-failed");
  });

  it("still reports the status when the error body is not JSON", async () => {
    server.use(http.get(SEARCH_URL, () => new HttpResponse("Bad gateway", { status: 502 })));

    const error = (await apiGet("/topics/search", { q: "x" }).catch((e: unknown) => e)) as ApiError;

    expect(error.status).toBe(502);
    expect(error.problem).toBeNull();
  });

  it("reports a network failure as an ApiError with a null status", async () => {
    server.use(http.get(SEARCH_URL, () => HttpResponse.error()));

    const error = (await apiGet("/topics/search", { q: "x" }).catch((e: unknown) => e)) as ApiError;

    expect(error).toBeInstanceOf(ApiError);
    expect(error.status).toBeNull();
  });

  it("rethrows the abort error unchanged when the caller cancels", async () => {
    server.use(http.get(SEARCH_URL, () => HttpResponse.json({})));
    const controller = new AbortController();
    controller.abort();

    const error = await apiGet("/topics/search", { q: "x" }, controller.signal).catch((e: unknown) => e);

    expect(error).not.toBeInstanceOf(ApiError);
    expect((error as Error).name).toBe("AbortError");
  });
});

describe("shouldRetry", () => {
  it("retries network and 5xx failures at most twice", () => {
    expect(shouldRetry(0, new ApiError("net", null, null))).toBe(true);
    expect(shouldRetry(1, new ApiError("boom", 503, null))).toBe(true);
    expect(shouldRetry(2, new ApiError("boom", 503, null))).toBe(false);
  });

  it("never retries a 4xx or an unexpected error", () => {
    expect(shouldRetry(0, new ApiError("bad", 400, null))).toBe(false);
    expect(shouldRetry(0, new SyntaxError("bad json"))).toBe(false);
  });
});
