#!/usr/bin/env sh
set -eu

PORT="${1:-8080}"
PLATFORM="${2:-}"

export APP_PORT="$PORT"

if [ -n "$PLATFORM" ]; then
  export DOCKER_DEFAULT_PLATFORM="$PLATFORM"
fi

docker compose up --build -d