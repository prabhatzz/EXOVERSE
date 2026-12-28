import { http, HttpResponse } from "msw";
import { expect, it } from "vitest";
import { server } from "../../test/msw/server";
import { getTopic, getRelatedTopics, isValidSlug } from "./api";

it.each(["", "a/b", "A", "α", "a".repeat(121)])("rejects malformed route slug %s", slug => {
  expect(isValidSlug(slug)).toBe(false);
});

it("reads the detail, and as many related topics as the API allows instead of its default of 10", async () => {
  const paths: string[] = [];
  server.use(http.get("*/api/v1/topics/*", ({ request }) => {
    const url = new URL(request.url);
    paths.push(url.pathname + url.search);
    return HttpResponse.json({});
  }));
  await getTopic("synthetic-world");
  await getRelatedTopics("synthetic-world");
  expect(paths).toEqual(["/api/v1/topics/synthetic-world", "/api/v1/topics/synthetic-world/related?limit=25"]);
});

it("forwards cancellation to both requests", async () => {
  const signal = AbortSignal.abort();
  for (const fetcher of [getTopic, getRelatedTopics]) {
    await expect(fetcher("synthetic-world", signal)).rejects.toMatchObject({ name: "AbortError" });
  }
});
