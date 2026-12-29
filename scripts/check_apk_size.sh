#!/usr/bin/env bash
# My Painter: Release APK size & permission guardrail check.
# Copyright (C) 2026 Yasin Adnan
# Licensed under the GNU Affero General Public License v3.0 or later.

set -euo pipefail

WARN_BYTES=$((6 * 1024 * 1024))
MAX_BYTES=$((9 * 1024 * 1024))

APK_PATH="${1:-}"
if [[ -z "${APK_PATH}" ]]; then
    APK_PATH="$(find app/build/outputs/apk/release -maxdepth 2 -name '*.apk' | head -n 1 || true)"
fi

if [[ -z "${APK_PATH}" || ! -f "${APK_PATH}" ]]; then
    echo "ERROR: Release APK not found. Run './gradlew :app:assembleRelease' first." >&2
    exit 1
fi

SIZE_BYTES="$(stat -c%s "${APK_PATH}")"
SIZE_MB="$(awk -v b="${SIZE_BYTES}" 'BEGIN { printf "%.2f", b / (1024 * 1024) }')"

echo "Release APK: ${APK_PATH}"
echo "Size: ${SIZE_BYTES} bytes (${SIZE_MB} MB)"

# Verify no INTERNET permission in merged release manifest or APK
AAPT2_BIN=""
if [[ -n "${ANDROID_HOME:-}" && -d "${ANDROID_HOME}/build-tools" ]]; then
    AAPT2_BIN="$(find "${ANDROID_HOME}/build-tools" -name aapt2 | sort -V | tail -n 1 || true)"
fi

if [[ -n "${AAPT2_BIN}" && -x "${AAPT2_BIN}" ]]; then
    PERMS="$("${AAPT2_BIN}" dump permissions "${APK_PATH}")"
    if echo "${PERMS}" | grep -q "android.permission.INTERNET"; then
        echo "FAIL: Forbidden permission android.permission.INTERNET found in ${APK_PATH}!" >&2
        echo "${PERMS}" >&2
        exit 1
    fi
    echo "Permission check passed (no android.permission.INTERNET)."
else
    MERGED_MANIFEST="$(find app/build/intermediates/merged_manifests/release -name 'AndroidManifest.xml' 2>/dev/null | head -n 1 || true)"
    if [[ -n "${MERGED_MANIFEST}" && -f "${MERGED_MANIFEST}" ]]; then
        if grep -q "android.permission.INTERNET" "${MERGED_MANIFEST}"; then
            echo "FAIL: Forbidden permission android.permission.INTERNET found in ${MERGED_MANIFEST}!" >&2
            exit 1
        fi
        echo "Permission check passed via merged manifest."
    fi
fi

if (( SIZE_BYTES > MAX_BYTES )); then
    echo "FAIL: Release APK (${SIZE_MB} MB) exceeds the 9.00 MB limit!" >&2
    exit 1
elif (( SIZE_BYTES > WARN_BYTES )); then
    echo "WARN: Release APK (${SIZE_MB} MB) exceeds the 6.00 MB warning threshold (limit: 9.00 MB)."
else
    echo "PASS: Release APK (${SIZE_MB} MB) is within the 6.00 MB target threshold."
fi
