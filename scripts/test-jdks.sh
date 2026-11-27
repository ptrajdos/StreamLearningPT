#!/usr/bin/env bash
# Run the Maven build against several JDKs, like tox does for Python versions.
# Usage: scripts/test-jdks.sh [maven goals...]   (default goals: clean test)
# JDK versions come from $JDKS (default "11 17 21 25").
# Override where a version lives with JDK_<version>, e.g. JDK_17=/path/to/jdk17.
set -u

JDKS=${JDKS:-"11 17 21 25"}
MVN=${MVN:-mvn}
MVN_FLAGS=${MVN_FLAGS:-"-B -Dgpg.skip"}
GOALS=${*:-"clean test"}

spec_version() {
  "$1/bin/java" -XshowSettings:properties -version 2>&1 |
    sed -n 's/^ *java\.specification\.version = //p'
}

find_jdk() {
  local v=$1 override="JDK_$1" c
  local candidates=()
  [ -n "${!override:-}" ] && candidates+=("${!override}")
  candidates+=(
    /opt/homebrew/opt/openjdk@"$v"/libexec/openjdk.jdk/Contents/Home
    /usr/local/opt/openjdk@"$v"/libexec/openjdk.jdk/Contents/Home
    /Library/Java/JavaVirtualMachines/*/Contents/Home
    "$HOME"/.sdkman/candidates/java/*
    /usr/lib/jvm/*
  )
  for c in "${candidates[@]}"; do
    [ -x "$c/bin/java" ] || continue
    [ "$(spec_version "$c")" = "$v" ] && { echo "$c"; return 0; }
  done
  return 1
}

declare -a results
status=0
for v in $JDKS; do
  echo "================ Java $v ================"
  if ! home=$(find_jdk "$v"); then
    echo "Java $v not found (set JDK_$v=/path/to/jdk)"
    results+=("Java $v: NOT FOUND"); status=1; continue
  fi
  echo "JAVA_HOME=$home"
  if JAVA_HOME="$home" $MVN $MVN_FLAGS $GOALS; then
    results+=("Java $v: OK")
  else
    results+=("Java $v: FAILED"); status=1
  fi
done

echo "================ Summary ================"
printf '%s\n' "${results[@]}"
exit $status
