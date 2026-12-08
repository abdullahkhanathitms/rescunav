@echo off
if not exist bin mkdir bin
javac -d bin src\rescuenav\*.java
if %ERRORLEVEL% NEQ 0 (
    echo Compilation failed.
    exit /b %ERRORLEVEL%
)
echo Compilation successful!
