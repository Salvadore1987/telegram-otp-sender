#!/bin/bash
# Build script for telegram-sms-sender project
# Uses Java 21 for compatibility

export JAVA_HOME=/opt/homebrew/Cellar/openjdk@21/21.0.7/libexec/openjdk.jdk/Contents/Home

echo "Using Java 21 from: $JAVA_HOME"
java -version

mvn "$@"
