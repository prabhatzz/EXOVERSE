# Exoverse API image (Technical Blueprint v0.3, "Docker (taught in M1)").
# Multi-stage build: stage 1 compiles the jar with a full JDK and Maven, stage 2 runs it on a
# slim JRE, so the final image holds no compiler, no Maven and no source code.
#
# Build from the repository root:  docker build --tag exoverse-api backend
# All configuration comes from the environment at run time (DB_URL, DB_USERNAME, DB_PASSWORD,
# SERVER_PORT, CORS_ALLOWED_ORIGINS). The image sets no defaults and holds no credentials.

# ---- Stage 1: build the executable jar ----
FROM eclipse-temurin:21-jdk-noble AS build
WORKDIR /workspace

# Build files go in before the source. Docker caches each step, so these layers are reused
# while only Java code changes.
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
# Windows checkouts give mvnw CRLF line endings, and Git stores it without the execute bit.
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw

# The wrapper downloads Maven itself on the first build. That one download has no retry of its own, and without
# MVNW_VERBOSE its error is hidden, so a brief network failure used to end the build with no explanation.
# Same cache mount as the build below, which then finds Maven already there.
RUN --mount=type=cache,target=/root/.m2 \
    for attempt in 1 2 3 4; do \
      if MVNW_VERBOSE=true ./mvnw --version; then exit 0; fi; \
      echo "Maven could not be downloaded (attempt $attempt of 4)" >&2; \
      if [ "$attempt" -lt 4 ]; then sleep $((attempt * 10)); fi; \
    done; \
    exit 1

# Application code only: tests are not compiled here because CI runs them.
COPY src/main/ src/main/

# The cache mount keeps /root/.m2 (Maven itself and the downloaded dependencies) between local
# builds without putting it in the image. maven.test.skip skips compiling the tests too.
# The jar's name carries the version, so cp gives it a fixed name; cp fails unless exactly one
# jar matches (the repackaged original is named *.jar.original, so it does not).
RUN --mount=type=cache,target=/root/.m2 \
    ./mvnw --batch-mode --no-transfer-progress -Dmaven.test.skip=true package \
    && cp target/*.jar app.jar

# ---- Stage 2: run the jar on a slim JRE ----
FROM eclipse-temurin:21-jre-alpine

# An unprivileged system user (no password, no home directory), so the API never runs as root.
# Fixed IDs keep file ownership predictable on any host.
RUN addgroup -S -g 10001 exoverse \
    && adduser -S -H -u 10001 -G exoverse exoverse

WORKDIR /app
# Owned by root: the app user can read the jar but cannot change it.
COPY --from=build /workspace/app.jar /app/app.jar

USER 10001:10001
# Documentation only: the port the API listens on unless SERVER_PORT says otherwise.
EXPOSE 8080

# Exec form makes java PID 1, so docker stop's SIGTERM reaches it and Spring shuts down
# gracefully. The heap may use up to 75% of the container's memory limit.
# Pass extra JVM flags with the JAVA_TOOL_OPTIONS environment variable.
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "/app/app.jar"]
