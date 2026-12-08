@echo off
if not exist bin (
    call compile.bat
    if %ERRORLEVEL% NEQ 0 exit /b %ERRORLEVEL%
)
java -cp bin rescuenav.Main
