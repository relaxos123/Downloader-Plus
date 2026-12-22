#!/bin/sh
# Zkratka pro sestavení: volá build-source.sh se stejnými proměnnými prostředí
# (ANDROID_JAR, SIGNING_KEY, PASSWORD_FILE).
set -eu
cd "$(dirname "$0")"
exec sh ./build-source.sh "$@"
