#!/bin/bash
set -euo pipefail

# Oracle's setup scripts run on first database initialization. The app user is
# created in the pluggable database so Flyway can own its application schema.
: "${APP_DB_USER:?APP_DB_USER must be configured}"
: "${APP_DB_PASSWORD:?APP_DB_PASSWORD must be configured}"

if [[ ! "$APP_DB_USER" =~ ^[A-Za-z][A-Za-z0-9_]{0,29}$ ]]; then
  echo "APP_DB_USER must start with a letter and contain only letters, digits, or underscores (max 30 chars)." >&2
  exit 1
fi
if [[ ! "$APP_DB_PASSWORD" =~ ^[A-Za-z0-9_#@\$]+$ ]]; then
  echo "APP_DB_PASSWORD may contain only letters, digits, underscore, #, @, or $." >&2
  exit 1
fi

APP_DB_USER="$(printf '%s' "$APP_DB_USER" | tr '[:lower:]' '[:upper:]')"

sqlplus -s / as sysdba <<SQL
WHENEVER SQLERROR EXIT SQL.SQLCODE
ALTER SESSION SET CONTAINER = ORCLPDB1;
CREATE USER ${APP_DB_USER} IDENTIFIED BY "${APP_DB_PASSWORD}";
GRANT CREATE SESSION, CREATE TABLE, CREATE SEQUENCE, CREATE VIEW, CREATE PROCEDURE TO ${APP_DB_USER};
ALTER USER ${APP_DB_USER} QUOTA UNLIMITED ON USERS;
EXIT;
SQL
