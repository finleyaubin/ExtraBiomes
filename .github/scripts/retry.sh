#!/usr/bin/env bash
# Usage: retry.sh <gradle command...>. Maven servers and Mojang's asset host fail or stall often enough to break CI.
attempts=3
refresh=()
for attempt in $(seq "$attempts"); do
  timeout "${RETRY_TIMEOUT:-8m}" "$@" "${refresh[@]}" && exit 0
  status=$?
  echo "::warning::Download attempt $attempt/$attempts failed (exit $status): $*"
  [ "$attempt" = "$attempts" ] && exit "$status"
  # A stalled daemon keeps Loom's locks, and Gradle remembers a "not found" unless told to look again.
  "$1" --stop
  refresh=(--refresh-dependencies)
  sleep "${RETRY_DELAY:-30}"
done
