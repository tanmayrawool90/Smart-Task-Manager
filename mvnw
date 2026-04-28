#!/bin/sh
# ----------------------------------------------------------------------------
# Licensed to the Apache Software Foundation (ASF)
# Maven Wrapper startup script (Unix)
# ----------------------------------------------------------------------------
set -e

MAVEN_PROJECTBASEDIR="${MAVEN_BASEDIR:-.}"
exec "$MAVEN_PROJECTBASEDIR/.mvn/wrapper/mvnw-launcher.sh" "$@" 2>/dev/null || \
  mvn "$@"
