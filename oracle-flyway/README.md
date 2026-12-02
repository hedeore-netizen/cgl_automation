# Oracle 19c + Flyway example

This directory provides an **Oracle 19c + Flyway** example alongside the repository's existing PostgreSQL setup. It does not switch the existing Java backend to Oracle; that would additionally require the Oracle JDBC dependency and Oracle datasource configuration in the backend.

## What the multi-stage Dockerfile does

`oracle-flyway/Dockerfile` has two stages:

1. `migration-files` gathers versioned SQL files into a clean build layer.
2. The Flyway CLI runtime image receives those files under `/flyway/sql` and runs `migrate` when started.

Oracle Database is not a Dockerfile build stage. It is a stateful service container in `docker-compose.oracle.yml`; databases should run as independent containers rather than being baked into an application/migration image.

## Prerequisites and start

1. Sign in to [Oracle Container Registry](https://container-registry.oracle.com/), accept the terms for the Oracle Database 19c Enterprise image, and make sure your Docker account is allowed to pull it.
2. Configure credentials in a local `.env` file (do not commit it):

```dotenv
ORACLE_PWD=UseAnOracleAdminPassword1
APP_DB_USER=CGL_APP
APP_DB_PASSWORD=UseAnAppPassword1
```

3. Start the database and migration service:

```bash
docker compose -f docker-compose.oracle.yml up --build
```

Oracle's first initialization can take several minutes. Flyway uses connection retries while Oracle starts, creates/updates its schema, and exits after migration completes. The Oracle app-user setup script runs on initial database setup; the named `oracle_data` volume preserves the database files across container recreation.

## Verify and stop

```bash
# View service status and logs
docker compose -f docker-compose.oracle.yml ps
docker compose -f docker-compose.oracle.yml logs -f oracle
docker compose -f docker-compose.oracle.yml logs flyway

# Stop containers but preserve Oracle data
docker compose -f docker-compose.oracle.yml down

# Destructive: also delete the Oracle data volume
docker compose -f docker-compose.oracle.yml down -v
```

The database listener is published on host port `1521`; Compose services use `oracle:1521`. The PDB service is `ORCLPDB1`. Flyway connects as the least-privilege `CGL_APP` user and owns that user's application schema. It records applied migrations in `flyway_schema_history`.

Add future migrations as `oracle-flyway/migrations/V2__description.sql`, `V3__description.sql`, etc. Applied versioned migrations should be treated as immutable; create a new migration for schema changes. The example init script validates environment values, but `.env` is still a development convenience—not a production secrets manager. Oracle image availability and use are subject to Oracle's registry terms and license.

## Current application limitation

The existing backend still uses the PostgreSQL JDBC driver and PostgreSQL datasource URL in the default `docker-compose.yml`. This Oracle Compose example provisions the Oracle database and runs Flyway migrations, but the backend does not yet connect to that Oracle database.
