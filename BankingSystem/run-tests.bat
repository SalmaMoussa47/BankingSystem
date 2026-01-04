@echo off
echo ========================================
echo Banking System Test Runner
echo ========================================
echo.

if "%1"=="" (
    echo Running all tests...
    call mvnw.cmd test
    goto :coverage
)

if "%1"=="unit" (
    echo Running Unit Tests...
    call mvnw.cmd test -Dtest="com.bankingsystem.unit.*"
    goto :end
)

if "%1"=="blackbox" (
    echo Running Black-Box Tests...
    call mvnw.cmd test -Dtest="com.bankingsystem.blackbox.*"
    goto :end
)

if "%1"=="whitebox" (
    echo Running White-Box Tests...
    call mvnw.cmd test -Dtest="com.bankingsystem.whitebox.*"
    goto :end
)

if "%1"=="integration" (
    echo Running Integration Tests...
    call mvnw.cmd test -Dtest="com.bankingsystem.integration.*"
    goto :end
)

if "%1"=="gui" (
    echo Running GUI Tests...
    call mvnw.cmd test -Dtest="com.bankingsystem.gui.*" -Dtestfx.robot=glass -Dtestfx.headless=true -Dprism.order=sw
    goto :end
)

if "%1"=="coverage" (
    echo Running tests with coverage report...
    call mvnw.cmd verify
    echo.
    echo Coverage report generated at: target/site/jacoco/index.html
    goto :end
)

echo Unknown test type: %1
echo.
echo Usage: run-tests.bat [type]
echo   (no args)   - Run all tests
echo   unit        - Run unit tests only
echo   blackbox    - Run black-box tests only
echo   whitebox    - Run white-box tests only
echo   integration - Run integration tests only
echo   gui         - Run GUI tests (headless)
echo   coverage    - Run all tests with coverage report
goto :end

:coverage
echo.
echo Generating coverage report...
call mvnw.cmd verify -DskipTests
echo Coverage report: target/site/jacoco/index.html

:end
echo.
pause
