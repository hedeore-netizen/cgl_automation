# Stage 1: collect migration scripts into a clean image layer.
FROM alpine:3.20 AS migration-files
WORKDIR /migrations
COPY migrations/ ./

# Stage 2: use Flyway CLI to run migrations against Oracle at runtime.
# Oracle Database itself runs as a separate Compose service; it is not built here.
FROM flyway/flyway:10.22.0
COPY --from=migration-files /migrations/ /flyway/sql/
CMD ["migrate"]
