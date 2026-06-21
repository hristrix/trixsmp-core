<#
.SYNOPSIS
    Builds the TrixSMP-Menu plugin jar.
#>

$ProjectRoot = $PSScriptRoot

function Find-Maven {
    $onPath = Get-Command mvn -ErrorAction SilentlyContinue
    if ($onPath) {
        return $onPath.Source
    }

    $bundled = Get-ChildItem -Path "C:\Program Files\JetBrains" -Recurse -Filter "mvn.cmd" -ErrorAction SilentlyContinue |
        Select-Object -First 1 -ExpandProperty FullName
    if ($bundled) {
        return $bundled
    }

    return $null
}

$mvn = Find-Maven
if (-not $mvn) {
    Write-Error "Maven was not found on PATH or bundled with IntelliJ IDEA. Install Maven or open the project in IntelliJ once so it downloads its bundled copy."
    exit 1
}

Push-Location $ProjectRoot
try {
    & $mvn -q clean package
    if ($LASTEXITCODE -ne 0) {
        Write-Error "Build failed (exit code $LASTEXITCODE)."
        exit $LASTEXITCODE
    }
} finally {
    Pop-Location
}

$jar = Get-ChildItem -Path (Join-Path $ProjectRoot "target") -Filter "*.jar" | Select-Object -First 1
if ($jar) {
    Write-Host "Built: $($jar.FullName)" -ForegroundColor Green
} else {
    Write-Error "Build succeeded but no jar was found in target\."
    exit 1
}
