@echo off
set DIR=%~dp0
if exist "%DIR%gradle\wrapper\gradle-wrapper.jar" (java -classpath "%DIR%gradle\wrapper\gradle-wrapper.jar" org.gradle.wrapper.GradleWrapperMain %*) else (echo Gradle wrapper JAR is not bundled. Open the project in Android Studio and allow it to configure Gradle.)
