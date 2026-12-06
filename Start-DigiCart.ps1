param(
    [int]$StartupTimeoutSeconds = 90
)

$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$backendDir = Join-Path $projectRoot 'Backend'
$frontendDir = Join-Path $projectRoot 'Frontend'
$envFile = Join-Path $backendDir '.env.local.properties'
$logDir = Join-Path $env:TEMP 'digicart-logs'
$backendOut = Join-Path $logDir 'backend.out.log'
$backendErr = Join-Path $logDir 'backend.err.log'
$frontendOut = Join-Path $logDir 'frontend.out.log'
$frontendErr = Join-Path $logDir 'frontend.err.log'
$backendUrl = 'http://127.0.0.1:8080/api/health'
$frontendUrl = 'http://127.0.0.1:5173/login'

function Test-Endpoint([string]$Url) {
    try { $null = Invoke-WebRequest -Uri $Url -TimeoutSec 2 -UseBasicParsing; return $true }
    catch { return $false }
}

function Wait-Endpoint([string]$Url, [int]$TimeoutSeconds, [string]$Name) {
    $deadline = (Get-Date).AddSeconds($TimeoutSeconds)
    while ((Get-Date) -lt $deadline) {
        if (Test-Endpoint $Url) { return }
        Start-Sleep -Seconds 2
    }
    $logs = @()
    foreach ($file in @($backendOut, $backendErr, $frontendOut, $frontendErr)) {
        if (Test-Path $file) { $logs += "--- $([IO.Path]::GetFileName($file)) ---"; $logs += Get-Content $file -Tail 30 }
    }
    throw "$Name did not become ready in $TimeoutSeconds seconds. Logs are in $logDir`n$($logs -join "`n")"
}

if (-not (Test-Path $envFile)) { throw "Missing backend configuration: $envFile" }
if (-not (Test-Path (Join-Path $frontendDir 'node_modules'))) { throw 'Frontend dependencies are missing. Run npm.cmd install in Frontend first.' }
if (-not (Get-Command mvn.cmd -ErrorAction SilentlyContinue)) { throw 'Maven is not on PATH. Install Maven and reopen PowerShell.' }
if (-not (Get-Command npm.cmd -ErrorAction SilentlyContinue)) { throw 'Node.js/npm is not on PATH. Install Node.js and reopen PowerShell.' }

$dbSettings = @{}
foreach ($line in Get-Content $envFile) {
    if ($line -match '^\s*(DB_HOST|DB_PORT)\s*=\s*(.*?)\s*$') { $dbSettings[$Matches[1]] = $Matches[2] }
}
$dbHost = if ($dbSettings.DB_HOST) { $dbSettings.DB_HOST } else { 'localhost' }
$dbPort = if ($dbSettings.DB_PORT -match '^\d+$') { [int]$dbSettings.DB_PORT } else { 3306 }
$tcp = [System.Net.Sockets.TcpClient]::new()
try {
    $pending = $tcp.BeginConnect($dbHost, $dbPort, $null, $null)
    if (-not $pending.AsyncWaitHandle.WaitOne(1200)) { throw 'MySQL is not responding on port 3306.' }
    $tcp.EndConnect($pending)
} catch {
    throw "MySQL is not reachable at $dbHost`:$dbPort. Check the DB_HOST and DB_PORT values in Backend/.env.local.properties and confirm MySQL is accepting TCP connections."
} finally { $tcp.Dispose() }

New-Item -ItemType Directory -Path $logDir -Force | Out-Null
Remove-Item -LiteralPath @($backendOut, $backendErr, $frontendOut, $frontendErr) -Force -ErrorAction SilentlyContinue

if (-not (Test-Endpoint $backendUrl)) {
    $command = "Set-Location '$backendDir'; `$env:SPRING_PROFILES_ACTIVE='database'; mvn.cmd -o spring-boot:run"
    Start-Process -FilePath 'powershell.exe' -WindowStyle Hidden -PassThru -ArgumentList @('-NoProfile','-ExecutionPolicy','Bypass','-Command',$command) -RedirectStandardOutput $backendOut -RedirectStandardError $backendErr | Out-Null
    Wait-Endpoint $backendUrl $StartupTimeoutSeconds 'DigiCart backend'
}

if (-not (Test-Endpoint $frontendUrl)) {
    $command = "Set-Location '$frontendDir'; npm.cmd run dev -- --host 127.0.0.1 --strictPort --bypass-lock"
    Start-Process -FilePath 'powershell.exe' -WindowStyle Hidden -PassThru -ArgumentList @('-NoProfile','-ExecutionPolicy','Bypass','-Command',$command) -RedirectStandardOutput $frontendOut -RedirectStandardError $frontendErr | Out-Null
    Wait-Endpoint $frontendUrl $StartupTimeoutSeconds 'DigiCart frontend'
}

Start-Process $frontendUrl
Write-Host 'DigiCart is running: http://localhost:5173/login' -ForegroundColor Green
Write-Host "Startup logs: $logDir"
