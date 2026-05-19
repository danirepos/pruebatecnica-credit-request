#!/usr/bin/env sh
set -eu

if command -v mvn >/dev/null 2>&1; then
  exec mvn "$@"
fi

if ! command -v docker >/dev/null 2>&1; then
  echo "Maven is not installed and Docker was not found. Install Maven or Docker to run this wrapper." >&2
  exit 1
fi

exec docker run --rm \
  -v "$PWD:/workspace" \
  -w /workspace \
  -v "$HOME/.m2:/root/.m2" \
  -v /var/run/docker.sock:/var/run/docker.sock \
  -e DOCKER_HOST=unix:///var/run/docker.sock \
  -e TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/var/run/docker.sock \
  -e TESTCONTAINERS_HOST_OVERRIDE=host.docker.internal \
  maven:3.9-eclipse-temurin-17 mvn "$@"
