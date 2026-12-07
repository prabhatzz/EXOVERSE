const API_BASE = "/api/v1";

/** Spring's RFC 9457 problem body (GlobalExceptionHandler). Every field is optional on the wire. */
export interface ProblemDetail {
  type?: string;
  title?: string;
  detail?: string;
  status?: number;
  errors?: { field: string; message: string }[];
}

/** `status` is null when no HTTP response arrived (network failure). */
export class ApiError extends Error {
  readonly status: number | null;
  readonly problem: ProblemDetail | null;

  constructor(message: string, status: number | null, problem: ProblemDetail | null, cause?: unknown) {
    super(message, { cause });
    this.name = "ApiError";
    this.status = status;
    this.problem = problem;
  }
}

async function readProblem(response: Response): Promise<ProblemDetail | null> {
  if (!response.headers.get("Content-Type")?.includes("json")) return null;
  try {
    return (await response.json()) as ProblemDetail;
  } catch {
    return null;
  }
}

/**
 * GET {API_BASE}{path} and parse the JSON body as T. Aborting through `signal` rethrows the
 * original abort error so callers (TanStack Query) can tell cancellation from failure.
 */
export async function apiGet<T>(
  path: string,
  params: Record<string, string | number>,
  signal?: AbortSignal,
): Promise<T> {
  const url = new URL(API_BASE + path, window.location.origin);
  for (const [key, value] of Object.entries(params)) {
    url.searchParams.set(key, String(value));
  }

  let response: Response;
  try {
    response = await fetch(url, { headers: { Accept: "application/json" }, signal });
  } catch (cause) {
    if (signal?.aborted) throw cause;
    throw new ApiError("Network request failed", null, null, cause);
  }

  if (!response.ok) {
    const problem = await readProblem(response);
    throw new ApiError(problem?.title ?? `Request failed with status ${response.status}`, response.status, problem);
  }
  return (await response.json()) as T;
}
