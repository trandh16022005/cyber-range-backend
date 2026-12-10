[CmdletBinding()]
param()

$ErrorActionPreference = "Stop"

$projectRoot = $PSScriptRoot
$mavenWrapper = Join-Path $projectRoot "mvnw.cmd"

if (-not (Test-Path -LiteralPath $mavenWrapper -PathType Leaf)) {
    throw "Maven Wrapper was not found: $mavenWrapper"
}

if (-not (Test-Path -LiteralPath (Join-Path $projectRoot "pom.xml"))) {
    throw "Cyber Range project configuration was not found."
}

$previousManagedMode = [Environment]::GetEnvironmentVariable(
    "CYBER_RANGE_MANAGED",
    "Process"
)

$exitCode = 1

Push-Location $projectRoot

try {
    [Environment]::SetEnvironmentVariable(
        "CYBER_RANGE_MANAGED",
        "true",
        "Process"
    )

    Write-Host ""
    Write-Host "============================================" -ForegroundColor Cyan
    Write-Host "          CYBER RANGE PLATFORM" -ForegroundColor Cyan
    Write-Host "============================================" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "Startup mode : Adaptive Managed Runtime"
    Write-Host "Backend      : http://127.0.0.1:8080"
    Write-Host "Frontend     : http://127.0.0.1:5173"
    Write-Host ""
    Write-Host "Starting Cyber Range through Maven Wrapper..."
    Write-Host "Press Ctrl+C to stop the application."
    Write-Host ""

    & $mavenWrapper "spring-boot:run"

    $exitCode = $LASTEXITCODE
}
finally {
    [Environment]::SetEnvironmentVariable(
        "CYBER_RANGE_MANAGED",
        $previousManagedMode,
        "Process"
    )

    Pop-Location
}

if ($exitCode -ne 0) {
    throw "Cyber Range exited with Maven exit code $exitCode."
}
