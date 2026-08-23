@echo off
title JARVIS Assistant Host
cd /d "%~dp0"
echo ===================================================
echo           STARTING JARVIS ASSISTANT HOST
echo ===================================================
echo.
if exist ".venv\Scripts\python.exe" (
    ".venv\Scripts\python.exe" main.py
) else (
    python main.py
)
pause
