#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"

PACKAGE="com.example.telelax"
ACTIVITY="$PACKAGE/.MainActivity"
POLL_SECONDS=2

usage() {
    cat <<EOF
Usage: ./run.sh [--watch]

  ./run.sh          Build, install, and launch the app on the connected device.
  ./run.sh --watch  Do that once, then repeat automatically when source files change.
EOF
}

device_serial() {
    adb devices | awk '$2 == "device" { print $1; exit }'
}

on_device() {
    local serial
    serial=$(device_serial)
    if [[ -z "$serial" ]]; then
        echo "No ADB device found. Connect it first, e.g.:" >&2
        echo "  adb connect 192.168.100.4:41851" >&2
        return 1
    fi
    adb -s "$serial" "$@"
}

deploy() {
    echo "==> Building and installing debug APK..."
    ./gradlew installDebug

    echo "==> Relaunching $PACKAGE"
    on_device shell am force-stop "$PACKAGE"
    on_device shell am start -n "$ACTIVITY" >/dev/null
    echo "==> Done at $(date +%H:%M:%S)"
}

source_hash() {
    find \
        app/src \
        app/build.gradle.kts \
        build.gradle.kts \
        settings.gradle.kts \
        gradle.properties \
        gradle/libs.versions.toml \
        gradle/wrapper/gradle-wrapper.properties \
        -type f -print0 \
        | xargs -0 sha256sum \
        | sort \
        | sha256sum \
        | cut -d' ' -f1
}

watch() {
    local previous current
    current=$(source_hash)
    echo "Watching sources for changes (poll every ${POLL_SECONDS}s). Press Ctrl-C to stop."
    while true; do
        sleep "$POLL_SECONDS"
        previous=$current
        current=$(source_hash)
        if [[ "$current" != "$previous" ]]; then
            echo
            echo "==> Change detected"
            if ! deploy; then
                echo "==> Build/install failed; will retry after the next change."
            fi
        fi
    done
}

case "${1:-}" in
    --watch|-w)
        if [[ -z "$(device_serial)" ]]; then
            echo "No ADB device found. Connect it first, e.g.:" >&2
            echo "  adb connect 192.168.100.4:41851" >&2
            exit 1
        fi
        deploy
        watch
        ;;
    -h|--help)
        usage
        ;;
    "")
        deploy
        ;;
    *)
        echo "Unknown option: $1" >&2
        usage >&2
        exit 2
        ;;
esac
