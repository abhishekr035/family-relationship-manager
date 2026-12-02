
$ErrorActionPreference = "Stop"

# Resolve the backend root directory
$BackendRoot = Split-Path -Parent $PSScriptRoot
$EnvFile = Join-Path $BackendRoot ".env"

# Check whether .env exists
if (-not (Test-Path $EnvFile)) {
    throw ".env file not found in backend root: $EnvFile"
}

# Load environment variables
Get-Content $EnvFile | ForEach-Object {

    $Line = $_.Trim()

    # Skip empty lines and comments
    if ([string]::IsNullOrWhiteSpace($Line) -or $Line.StartsWith("#")) {
        return
    }

    # Split at the first equals sign
    $Separator = $Line.IndexOf("=")

    if ($Separator -lt 1) {
        throw "Invalid .env entry."
    }

    $Name = $Line.Substring(0, $Separator).Trim()
    $Value = $Line.Substring($Separator + 1).Trim()

    # Remove optional surrounding quotes
    if (
        ($Value.StartsWith('"') -and $Value.EndsWith('"')) -or
        ($Value.StartsWith("'") -and $Value.EndsWith("'"))
    ) {
        $Value = $Value.Substring(1, $Value.Length - 2)
    }

    [Environment]::SetEnvironmentVariable(
        $Name,
        $Value,
        "Process"
    )
}

# Validate required environment variables
if ([string]::IsNullOrWhiteSpace($env:DB_PASSWORD)) {
    throw "DB_PASSWORD is missing from .env"
}

if ([string]::IsNullOrWhiteSpace($env:JWT_SECRET)) {
    throw "JWT_SECRET is missing from .env"
}

# Force the test profile for this process
$env:SPRING_PROFILES_ACTIVE = "test"

Write-Host "Environment variables loaded successfully." -ForegroundColor Green
Write-Host "Active profile: test" -ForegroundColor Cyan
Write-Host "Running backend test suite..." -ForegroundColor Cyan

Set-Location $BackendRoot

# Execute Maven tests
& .\mvnw.cmd clean test

$TestExitCode = $LASTEXITCODE

if ($TestExitCode -eq 0) {
    Write-Host "All backend tests completed successfully." -ForegroundColor Green
} else {
    Write-Host "Backend tests failed. Check the Maven output." -ForegroundColor Red
}

exit $TestExitCode
