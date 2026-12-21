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

/**
 * The container's own mysql client on the e2e database: no extra Node dependency. `-e MYSQL_PWD` has no value,
 * so Docker copies it from the environment below: the password is never in the arguments, which a failed
 * command's error message repeats.
 */
function mysqlArgs(...options: string[]): string[] {
  return ["exec", "-i", "-e", "MYSQL_PWD", container,
    "mysql", "-uroot", "--default-character-set=utf8mb4", ...options, E2E_DATABASE];
}

const mysqlEnv = () => ({ ...process.env, MYSQL_PWD: rootPassword });

/** Runs SQL in the e2e database. */
export function runSql(sql: string): void {
  execFileSync("docker", mysqlArgs(), { input: sql, env: mysqlEnv(), stdio: ["pipe", "inherit", "inherit"] });
}

/** Runs a query in the e2e database and returns its rows, each row's columns joined by a tab. */
export function querySql(sql: string): string[] {
  const output = execFileSync("docker", mysqlArgs("--batch", "--skip-column-names"),
    { input: sql, env: mysqlEnv(), encoding: "utf8", stdio: ["pipe", "pipe", "inherit"] });
  return output.split(/\r?\n/).filter(row => row !== "");
}
