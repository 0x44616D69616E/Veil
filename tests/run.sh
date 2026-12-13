#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
T=$(mktemp -d)
trap 'rm -rf "$T"' EXIT
javac --release 17 -d "$T" browser/src/main/java/org/veil/browser/{AddressPolicy,PrivacySettings,StartPages}.java tests/PolicyTest.java
java -cp "$T" PolicyTest
javac --release 17 -cp "$T" -d "$T" tests/AdvancedBrowserTest.java
java -cp "$T" AdvancedBrowserTest
javac -d "$T" tests/Parse.java
mapfile -t SRC < <(find browser/src -name '*.java' | sort)
java -cp "$T" Parse "${SRC[@]}"
