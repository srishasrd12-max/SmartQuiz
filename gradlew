#!/bin/sh
DIR=$(cd "$(dirname "$0")" && pwd)
if [ -f "$DIR/gradle/wrapper/gradle-wrapper.jar" ]; then exec java -classpath "$DIR/gradle/wrapper/gradle-wrapper.jar" org.gradle.wrapper.GradleWrapperMain "$@"; else echo "Gradle wrapper JAR is not bundled. Open the project in Android Studio and allow it to configure Gradle."; exit 1; fi
