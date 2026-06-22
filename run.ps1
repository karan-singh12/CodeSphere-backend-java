$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
$env:PATH = "C:\maven\apache-maven-3.9.6\bin;$env:PATH"

# Load .env file
$envFile = Join-Path $PSScriptRoot ".env"
if (Test-Path $envFile) {
    Get-Content $envFile | ForEach-Object {
        # Skip comments and blank lines
        if ($_ -match '^\s*#' -or $_ -match '^\s*$') { return }
        $parts = $_ -split '=', 2
        if ($parts.Length -eq 2) {
            $key   = $parts[0].Trim()
            $value = $parts[1].Trim().Trim('"').Trim("'")
            [System.Environment]::SetEnvironmentVariable($key, $value, "Process")
            Write-Host "  Loaded: $key" -ForegroundColor DarkGray
        }
    }
    Write-Host ".env loaded successfully" -ForegroundColor Green
} else {
    Write-Host "WARNING: .env file not found, using application.properties defaults" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "Starting KsCode AI Java Backend on http://localhost:8080..." -ForegroundColor Cyan
Write-Host ""

& mvn clean spring-boot:run
