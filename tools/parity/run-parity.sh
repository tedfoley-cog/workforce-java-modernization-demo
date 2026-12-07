#!/usr/bin/env bash
# Builds both apps, boots legacy (JDK 8) and modern (JDK 21) side by side on fresh
# in-memory databases, replays the parity script, and writes tools/parity/out/parity-report.html.
#   KEEP_RUNNING=1 ./tools/parity/run-parity.sh   # leave both apps up afterwards for a UI walk-through
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
JAVA8_HOME="${JAVA8_HOME:-${JAVA_HOME_8_X64:-/usr/lib/jvm/java-8-openjdk-amd64}}"
JAVA21_HOME="${JAVA21_HOME:-${JAVA_HOME_21_X64:-/usr/lib/jvm/java-21-openjdk-amd64}}"
LEGACY_PORT="${LEGACY_PORT:-8080}"
MODERN_PORT="${MODERN_PORT:-8081}"
OUT="${OUT:-$ROOT/tools/parity/out}"
mkdir -p "$OUT"

if [[ "${SKIP_BUILD:-0}" != 1 ]]; then
  (cd "$ROOT/legacy-app" && JAVA_HOME="$JAVA8_HOME" mvn -B -ntp -q -DskipTests package)
  (cd "$ROOT/modern-app" && JAVA_HOME="$JAVA21_HOME" mvn -B -ntp -q -DskipTests package)
fi

"$JAVA8_HOME/bin/java" -jar "$ROOT/legacy-app/target/workforce-monolith.war" --server.port="$LEGACY_PORT" --server.address=127.0.0.1 >"$OUT/legacy.log" 2>&1 &
LEGACY_PID=$!
"$JAVA21_HOME/bin/java" -jar "$ROOT/modern-app/target/workforce-platform.jar" --server.port="$MODERN_PORT" --server.address=127.0.0.1 >"$OUT/modern.log" 2>&1 &
MODERN_PID=$!
if [[ "${KEEP_RUNNING:-0}" != 1 ]]; then
  trap 'kill $LEGACY_PID $MODERN_PID 2>/dev/null || true' EXIT
fi

wait_for() {
  for _ in $(seq 1 90); do
    curl -fs "http://localhost:$1/api/employees" >/dev/null 2>&1 && return 0
    sleep 1
  done
  echo "app on port $1 did not start; see $OUT" >&2
  return 1
}
wait_for "$LEGACY_PORT"
wait_for "$MODERN_PORT"

python3 "$ROOT/tools/parity/parity.py" compare \
  --legacy "http://localhost:$LEGACY_PORT" --modern "http://localhost:$MODERN_PORT" --out "$OUT"
