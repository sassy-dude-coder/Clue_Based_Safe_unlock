#!/usr/bin/env bash
# ============================================================
#  Clue-Based Safe Unlock – build and run script (macOS/Linux)
# ============================================================
#  Requirements: JDK 17+ on your PATH.
#  Usage:   ./build_run.sh          (compile + run)
#           ./build_run.sh test     (compile + run tests only)
# ============================================================

set -e

SRC_DIR="src"
OUT_DIR="out"
MAIN_CLASS="safe.Main"
TEST_CLASS="safe.tests.SafeTests"

mkdir -p "$OUT_DIR"

echo "Compiling..."
find "$SRC_DIR" -name "*.java" > _sources.txt
javac --release 17 -d "$OUT_DIR" @_sources.txt
rm -f _sources.txt
echo "Build successful."

if [ "$1" = "test" ]; then
    echo ""
    echo "Running tests..."
    java -cp "$OUT_DIR" "$TEST_CLASS"
else
    echo ""
    echo "Launching game..."
    java -cp "$OUT_DIR" "$MAIN_CLASS"
fi
