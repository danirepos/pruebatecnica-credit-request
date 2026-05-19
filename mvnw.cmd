@echo off
setlocal

where mvn >nul 2>nul
if %ERRORLEVEL%==0 (
  mvn %*
  exit /b %ERRORLEVEL%
)

where docker >nul 2>nul
if not %ERRORLEVEL%==0 (
  echo Maven is not installed and Docker was not found. Install Maven or Docker to run this wrapper.
  exit /b 1
)

docker run --rm ^
  -v "%CD%:/workspace" ^
  -w /workspace ^
  -v maven-repo:/root/.m2 ^
  -v /var/run/docker.sock:/var/run/docker.sock ^
  -e DOCKER_HOST=unix:///var/run/docker.sock ^
  -e TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/var/run/docker.sock ^
  -e TESTCONTAINERS_HOST_OVERRIDE=host.docker.internal ^
  maven:3.9-eclipse-temurin-17 mvn %*
exit /b %ERRORLEVEL%
