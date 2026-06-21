<#
.SYNOPSIS
    Builds the plugin and runs it on a local Paper dev server for testing.

.DESCRIPTION
    Builds the jar via build.ps1, copies it into debug-server\plugins,
    then starts the Paper server in the foreground. Stop the server with
    the in-console "stop" command (or Ctrl+C) before rebuilding -- copying
    a new jar over a running server's plugins folder corrupts its
    classloader and will crash it.
#>

$ProjectRoot = $PSScriptRoot
$ServerDir = Join-Path $ProjectRoot "debug-server"
$PluginsDir = Join-Path $ServerDir "plugins"
$ServerJar = Join-Path $ServerDir "paper.jar"

if (-not (Test-Path $ServerJar)) {
    Write-Error "No Paper server jar found at $ServerJar. Download one first (see PaperMC downloads) and place it there as paper.jar."
    exit 1
}

& (Join-Path $ProjectRoot "build.ps1")
if ($LASTEXITCODE -ne 0) {
    exit $LASTEXITCODE
}

if (-not (Test-Path $PluginsDir)) {
    New-Item -ItemType Directory -Path $PluginsDir | Out-Null
}

Get-ChildItem -Path $PluginsDir -Filter "TrixSMP-Menu*.jar" -ErrorAction SilentlyContinue | Remove-Item -Force
Copy-Item -Path (Join-Path $ProjectRoot "target\TrixSMP-Menu.jar") -Destination $PluginsDir

Push-Location $ServerDir
try {
    & "java" -Xms1G -Xmx2G -jar paper.jar --nogui
} finally {
    Pop-Location
}
