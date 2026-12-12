import { http, HttpResponse } from "msw";
import { expect, it } from "vitest";
import { ApiError } from "../../lib/apiClient";
import { experienceDetail, experienceUrl } from "../../test/experienceFixtures";
import { server } from "../../test/msw/server";
import { problemResponse } from "../../test/searchFixtures";
import { EXPERIENCE_NOT_FOUND, getExperience } from "./api";
import type { ExperienceDetail } from "./types";

it("reads the experience detail endpoint, URL-encoded and without extra parameters", async () => {
  const paths: string[] = [];
  server.use(http.get("*/api/v1/experiences/*", ({ request }) => {
    const url = new URL(request.url);
    paths.push(url.pathname + url.search);
    return HttpResponse.json(experienceDetail);
  }));

  const detail: ExperienceDetail = await getExperience("synthetic-experience");
  await getExperience("a/b");

  expect(detail).toEqual(experienceDetail);
  expect(paths).toEqual(["/api/v1/experiences/synthetic-experience", "/api/v1/experiences/a%2Fb"]);
});

it("forwards cancellation through the abort signal", async () => {
  await expect(getExperience("synthetic-experience", AbortSignal.abort())).rejects.toMatchObject({ name: "AbortError" });
});

it.each([
  [404, EXPERIENCE_NOT_FOUND],
  [503, "urn:exoverse:error:synthetic-server-error"],
])("turns a %s problem response into an ApiError with its status and problem type", async (status, type) => {
  server.use(http.get(experienceUrl, () => problemResponse(status, type, "Synthetic problem")));

  const error = await getExperience("synthetic-experience").catch((e: unknown) => e);

  expect(error).toBeInstanceOf(ApiError);
  expect(error).toMatchObject({ status, problem: { type } });
});

it("reports a network failure as an ApiError without a status", async () => {
  server.use(http.get(experienceUrl, () => HttpResponse.error()));

  await expect(getExperience("synthetic-experience")).rejects.toMatchObject({ name: "ApiError", status: null });
});
