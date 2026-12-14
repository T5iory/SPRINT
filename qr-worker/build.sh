#!/bin/bash
set -e
cd "$(dirname "$0")"
JAVA_BIN="${JAVA_HOME:-/usr/lib/jvm/java-17-openjdk-amd64}/bin"
[ -x "$JAVA_BIN/javac" ] || JAVA_BIN="."
JAVA_PREFIX="$JAVA_BIN"
mkdir -p build/classes
$JAVA_PREFIX/javac -cp "lib/*" -d build/classes src/qrworker/*.java
echo "qr-worker compile dans qr-worker/build/classes"
