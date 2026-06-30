# Smart Banking System - Java 8 Launcher
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Smart Banking System - Java 8" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Set Java 8 path
$env:JAVA_HOME = "C:\Program Files\Java\jdk1.8.0_481"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"

Write-Host "JAVA_HOME set to: $env:JAVA_HOME" -ForegroundColor Green
Write-Host ""

# Verify Java version
Write-Host "Verifying Java version..." -ForegroundColor Yellow
& java -version
Write-Host ""

Write-Host "To run the application:" -ForegroundColor White
Write-Host "1. Open it in your IDE" -ForegroundColor White
Write-Host "2. Or double-click run-with-java8.bat" -ForegroundColor White
Write-Host ""
Write-Host "Then open http://localhost:8080 in Chrome!" -ForegroundColor Green
