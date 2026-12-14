#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
if [[ -f "$ROOT/backend/.env.local" ]]; then
  set -a
  source "$ROOT/backend/.env.local"
  set +a
fi
if [[ -z "${CINEMOOD_DB_PASSWORD:-}" ]]; then
  read -r -s -p "MySQL root password: " CINEMOOD_DB_PASSWORD
  printf '\n'
fi
export CINEMOOD_DB_PASSWORD
export MYSQL_PWD="$CINEMOOD_DB_PASSWORD"
export CINEMOOD_DB_USER="${CINEMOOD_DB_USER:-root}"
export CINEMOOD_DB_HOST="${CINEMOOD_DB_HOST:-127.0.0.1}"
export CINEMOOD_DB_PORT="${CINEMOOD_DB_PORT:-3306}"
export CINEMOOD_DB_URL="${CINEMOOD_DB_URL:-jdbc:mysql://$CINEMOOD_DB_HOST:$CINEMOOD_DB_PORT/cinemood?useSSL=false&serverTimezone=UTC}"

if ! mysqladmin --protocol=TCP -h "$CINEMOOD_DB_HOST" -P "$CINEMOOD_DB_PORT" -u "$CINEMOOD_DB_USER" ping >/dev/null 2>&1; then
  echo "MySQL is not reachable. Start the MySQL service and run this script again." >&2
  exit 1
fi

mysql --protocol=TCP -h "$CINEMOOD_DB_HOST" -P "$CINEMOOD_DB_PORT" -u "$CINEMOOD_DB_USER" < backend/sql/schema.sql
./backend/run.sh --import-csv backend/data/movies.csv
echo "Schema created and catalogue loaded. Starting CineMood API on port ${CINEMOOD_PORT:-8080}."
./backend/run.sh --api
