# SecureBank - Banking System Launcher (PowerShell)
Write-Host "========================================"
Write-Host "SecureBank - Banking System Launcher"
Write-Host "========================================"
Write-Host ""

# Use Maven wrapper (no need to install Maven)
Write-Host "Running application with Maven wrapper..." -ForegroundColor Green
& .\mvnw.cmd clean javafx:run

Write-Host ""
Read-Host "Press Enter to exit"
