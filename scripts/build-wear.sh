#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")/.."
if [ -z "${JAVA_HOME:-}" ]; then
  if [ -d "/Applications/Android Studio.app/Contents/jbr/Contents/Home" ]; then
    export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
  else
    export JAVA_HOME="$(/usr/libexec/java_home -v 21)"
  fi
fi
export GRADLE_USER_HOME="${GRADLE_USER_HOME:-$PWD/../.gradle-wear}"
if [ "$#" -eq 0 ]; then set -- :wear:assembleDebug :wear:testDebugUnitTest :wear:lintDebug :core:data:testDebugUnitTest :core:player:testDebugUnitTest :core:network:testDebugUnitTest :core:model:test; fi
exec ./gradlew "$@" --no-configuration-cache
