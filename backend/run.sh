#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
if [[ -f "$ROOT/backend/.env.local" ]]; then
  set -a
  source "$ROOT/backend/.env.local"
  set +a
fi
DRIVER="$ROOT/backend/lib/mysql-connector-j-26.10.0.jar"
OUT="$ROOT/backend/out"
if [[ ! -f "$DRIVER" ]]; then
  echo "MySQL Connector/J jar is missing: $DRIVER" >&2
  exit 1
fi
mkdir -p "$OUT"
find "$ROOT/backend/src" -name '*.java' -print0 | xargs -0 javac --release 17 -cp "$DRIVER" -d "$OUT"
exec java -cp "$OUT:$DRIVER" cinemood.CineMood "$@"
