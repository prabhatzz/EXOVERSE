# Exoverse web image, in two stages: Node builds the single-page app, then Nginx serves the built files and
# forwards API calls to Spring Boot. Only the last stage becomes the image, so Node, the sources and
# node_modules never ship.

# Build stage. Debian (glibc), not Alpine (musl): frontend CI proves npm ci and the build on glibc, while the
# native binaries that Rolldown (Vite 8), Tailwind 4 and TypeScript 7 install are untested on musl.
FROM node:22-trixie-slim AS build
WORKDIR /app

# Manifests first: this layer and the install below are reused until package.json or the lockfile changes.
COPY package.json package-lock.json ./
# npm ci installs exactly what the lockfile pins, dev dependencies included (the build needs TypeScript,
# Vite and vitest/config). The cache mount keeps npm's download cache between builds, outside any layer.
# A network that inspects TLS (a corporate proxy) re-signs npm's downloads with its own certificate
# authority. Its PEM file can be passed as the optional build secret extra_ca, which is never stored in a
# layer: docker build --secret id=extra_ca,src=<ca.pem> ... Without it, npm uses the image's own CA store.
RUN --mount=type=cache,target=/root/.npm --mount=type=secret,id=extra_ca \
    if [ -s /run/secrets/extra_ca ]; then export NODE_EXTRA_CA_CERTS=/run/secrets/extra_ca; fi \
    && npm ci --no-audit --no-fund

# Then the sources; .dockerignore keeps out node_modules, dist, the end-to-end tests and local files.
COPY . .
# tsc --noEmit type-checks, then vite build writes dist/ (index.html plus content-hashed files in assets/).
RUN npm run build

# Runtime stage: the official Nginx image, stable line. Its user model is kept: the master process runs as
# root to bind port 80, and the worker processes that serve requests run as the unprivileged nginx user.
FROM nginx:1.30-alpine
# Replaces the image's default server; nginx.conf explains each route.
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist /usr/share/nginx/html
EXPOSE 80
