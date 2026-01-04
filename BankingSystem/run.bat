@echo off
echo ========================================
echo SecureBank - Banking System Launcher
echo ========================================
echo.

:: Use Maven wrapper (no need to install Maven)
echo Running application with Maven wrapper...
call mvnw.cmd clean javafx:run

echo.
pause
