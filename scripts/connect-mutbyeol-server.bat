@echo off
setlocal

set SCRIPT_DIR=%~dp0
powershell.exe -ExecutionPolicy Bypass -NoProfile -File "%SCRIPT_DIR%connect-mutbyeol-server.ps1" %*

endlocal
