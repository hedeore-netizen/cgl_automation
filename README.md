# CGL Automation: Java microservices starter

This repository runs a Java/Spring Boot web frontend, a Java/Spring Boot REST backend, and PostgreSQL using Docker Compose. The frontend fetches messages from the backend; the backend persists them in PostgreSQL.

## Requirements

- Docker Engine with the Compose plugin
- Docker Compose v2 (`docker compose ...`)

## Run

```sh
# Optional: set a non-default database password before starting
export POSTGRES_PASSWORD='use-a-strong-local-password'
docker compose up --build
```

Open <http://localhost:8080> for the frontend. The backend API is available at <http://localhost:8081/api/messages> and its health endpoint at <http://localhost:8081/actuator/health>. PostgreSQL is available to other Compose services on `database:5432`; it is not published to the host.

To stop the services, run `docker compose down`. To also delete the local database volume, run `docker compose down -v` (this permanently removes stored data).

## Services

| Service | Technology | Purpose | Host access |
| --- | --- | --- | --- |
| `frontend` | Java 21, Spring Boot, Thymeleaf | Server-rendered page calling backend API | `http://localhost:8080` |
| `backend` | Java 21, Spring Boot, Spring Data JPA | REST API and database persistence | `http://localhost:8081` |
| `database` | PostgreSQL 16 | Persistent application data | Internal Compose network only |

The database password defaults to a development-only value so the project starts locally without setup. Set `POSTGRES_PASSWORD` to a strong value for local use, and use managed secrets rather than committed/default credentials in production. The sample config enables Hibernate schema updates for development; use versioned migrations and a production-grade configuration before deploying.

## Run a service outside Docker

The backend and frontend are independent Maven projects. Run PostgreSQL separately, then start each app from its directory with Java 21 and Maven installed. Configure the backend datasource as needed; set `BACKEND_BASE_URL` for the frontend (defaults to `http://localhost:8081`).

```sh
cd backend && ./mvnw spring-boot:run
# in another terminal
cd frontend && ./mvnw spring-boot:run
```
