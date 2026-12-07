import { setupServer } from "msw/node";

/** No default handlers: every test declares the responses it needs, and unhandled requests fail. */
export const server = setupServer();
