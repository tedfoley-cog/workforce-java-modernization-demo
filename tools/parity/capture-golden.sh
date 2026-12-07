#!/usr/bin/env bash
# Regenerates modern-app golden-master fixtures from the LEGACY business logic (JDK 8).
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
JAVA8_HOME="${JAVA8_HOME:-${JAVA_HOME_8_X64:-/usr/lib/jvm/java-8-openjdk-amd64}}"
OUT="$ROOT/modern-app/src/test/resources/golden"
BUILD="$(mktemp -d)"
trap 'rm -rf "$BUILD"' EXIT

(cd "$ROOT/legacy-app" && JAVA_HOME="$JAVA8_HOME" mvn -B -ntp -q -DskipTests compile)
CP="$ROOT/legacy-app/target/classes"
"$JAVA8_HOME/bin/javac" -d "$BUILD" -cp "$CP" "$ROOT/tools/parity/LegacyGoldenMaster.java"
mkdir -p "$OUT"
TZ="${TZ:-America/New_York}" "$JAVA8_HOME/bin/java" -cp "$BUILD:$CP" LegacyGoldenMaster "$OUT"
