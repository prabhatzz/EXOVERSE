import { execFileSync } from "node:child_process";

/**
 * The end-to-end tests use their own database, `exoverse_e2e`, in the local MySQL container from
 * infrastructure/docker/docker-compose.yml. The development database `exoverse` is never touched.
 * The defaults below are the Compose file's local development defaults; override them through the
 * same environment variables if your setup differs.
 */
export const E2E_DATABASE = "exoverse_e2e";
const container = process.env.EXOVERSE_MYSQL_CONTAINER ?? "exoverse-mysql";
export const rootPassword = process.env.MYSQL_ROOT_PASSWORD ?? "exoverse_root_password";
const port = process.env.MYSQL_PORT ?? "3306";

/** JDBC URL for the backend started by Playwright. The database is created on first connection. */
export const e2eJdbcUrl = `jdbc:mysql://localhost:${port}/${E2E_DATABASE}?createDatabaseIfNotExist=true`
  + "&useUnicode=true&characterEncoding=utf8&connectionTimeZone=UTC&forceConnectionTimeZoneToSession=true";

/** Runs SQL in the e2e database through the container's own mysql client: no extra Node dependency. */
export function runSql(sql: string): void {
  execFileSync("docker", ["exec", "-i", "-e", `MYSQL_PWD=${rootPassword}`, container,
    "mysql", "-uroot", "--default-character-set=utf8mb4", E2E_DATABASE], { input: sql, stdio: ["pipe", "inherit", "inherit"] });
}
