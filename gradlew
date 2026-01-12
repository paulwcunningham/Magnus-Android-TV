#!/bin/sh
# Simple gradle wrapper
GRADLE_HOME="/usr/local/opt/gradle"
if [ -d "$GRADLE_HOME" ]; then
    exec "$GRADLE_HOME/bin/gradle" "$@"
else
    # Try to find gradle
    if command -v gradle >/dev/null 2>&1; then
        exec gradle "$@"
    else
        echo "Gradle not found. Please install: brew install gradle"
        exit 1
    fi
fi
