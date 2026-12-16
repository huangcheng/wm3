#!/usr/bin/env bash
set -euo pipefail

if [[ $# -lt 1 ]]; then
  echo "usage: $0 <apk>" >&2
  exit 2
fi

APK="$1"
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
OUT="$ROOT/reference"

mkdir -p "$OUT"
cp "$APK" "$OUT/apk.zip"
rm -rf "$OUT/decoded" "$OUT/sources" "$OUT/jadx"
apktool d -f -s "$OUT/apk.zip" -o "$OUT/decoded"
jadx -d "$OUT/jadx" --show-bad-code -q "$OUT/apk.zip" || rc=$?
if [[ ${rc:-0} -ne 0 && ! -d "$OUT/jadx/sources" ]]; then exit "$rc"; fi
echo "reference extraction complete: $OUT"
