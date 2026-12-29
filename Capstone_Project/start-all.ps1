# Starts all 8 backend microservices + React Vite frontend locally
# Supports either MySQL 8 (default) or instant zero-setup H2 demo mode (-UseH2Demo)
param(
    [string]$DbPassword = $env:DB_PASSWORD,
    [string]$DbUsername = $(if ($env:DB_USERNAME) { $env:DB_USERNAME } else { "root" }),
    [int]$GatewayPort = 8080,
    [string]$KafkaEnabled = "false",
    [switch]$UseH2Demo
)

$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent $MyInvocation.MyCommand.Path
$Java = if (Test-Path "C:\Program Files\Java\jdk-21\bin\java.exe") { "C:\Program Files\Java\jdk-21\bin\java.exe" } else { "java" }
$LogsDir = Join-Path $Root "logs"
New-Item -ItemType Directory -Force -Path $LogsDir | Out-Null

$env:DB_USERNAME = $DbUsername
$env:DB_PASSWORD = if ($null -eq $DbPassword) { "" } else { $DbPassword }
$env:KAFKA_ENABLED = $KafkaEnabled

$DbExtraArgs = @()
if ($UseH2Demo) {
    $H2Jar = "$env:USERPROFILE\.m2\repository\com\h2database\h2\2.3.232\h2-2.3.232.jar"
    $H2Dir = Join-Path $LogsDir "h2-data"
    New-Item -ItemType Directory -Force -Path $H2Dir | Out-Null
    $h2Proc = Start-Process -FilePath $Java -ArgumentList "-cp", "`"$H2Jar`"", "org.h2.tools.Server", "-tcp", "-tcpPort", "9095", "-ifNotExists", "-baseDir", "`"$H2Dir`"" `
        -RedirectStandardOutput (Join-Path $LogsDir "h2.out.log") -RedirectStandardError (Join-Path $LogsDir "h2.err.log") -PassThru -WindowStyle Hidden
    "$($h2Proc.Id)" | Set-Content (Join-Path $LogsDir "h2-server.pid")
    Write-Host "  [STARTED] H2 TCP Demo Database (PID $($h2Proc.Id), Port 9095)" -ForegroundColor Yellow
    Start-Sleep -Seconds 2
    $DbExtraArgs = @(
        "`"--spring.datasource.url=jdbc:h2:tcp://localhost:9095/./exam_system_db;MODE=MySQL;DATABASE_TO_LOWER=TRUE;CASE_INSENSITIVE_IDENTIFIERS=TRUE;DB_CLOSE_DELAY=-1`"",
        "--spring.datasource.driver-class-name=org.h2.Driver",
        "--spring.datasource.username=sa",
        "--spring.datasource.password=",
        "--spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect"
    )
}

$Services = @(
    @{ Name = "eureka-server";        Port = 8761; Wait = 8; Extra = @("--eureka.server.response-cache-update-interval-ms=3000") },
    @{ Name = "auth-service";         Port = 8081; Wait = 4; Extra = $DbExtraArgs },
    @{ Name = "question-service";     Port = 8082; Wait = 2; Extra = $DbExtraArgs },
    @{ Name = "exam-service";         Port = 8083; Wait = 2; Extra = $DbExtraArgs },
    @{ Name = "assessment-service";   Port = 8084; Wait = 2; Extra = $DbExtraArgs },
    @{ Name = "result-service";       Port = 8085; Wait = 2; Extra = $DbExtraArgs },
    @{ Name = "notification-service"; Port = 8086; Wait = 2; Extra = $DbExtraArgs },
    @{ Name = "api-gateway";          Port = $GatewayPort; Wait = 3; Extra = @("--server.port=$GatewayPort", "--eureka.client.registry-fetch-interval-seconds=5") }
)

Write-Host "Starting ExamSphere Microservices..." -ForegroundColor Cyan
foreach ($svc in $Services) {
    $jar = Join-Path $Root "backend\$($svc.Name)\target\$($svc.Name)-1.0.0.jar"
    if (-not (Test-Path $jar)) {
        Write-Host "JAR missing: $jar — run 'mvn -f backend/pom.xml install -DskipTests' first." -ForegroundColor Red
        exit 1
    }
    $outLog = Join-Path $LogsDir "$($svc.Name).out.log"
    $errLog = Join-Path $LogsDir "$($svc.Name).err.log"
    $argsList = @("-Xmx256m", "-jar", "`"$jar`"") + $svc.Extra
    $proc = Start-Process -FilePath $Java -ArgumentList $argsList `
        -RedirectStandardOutput $outLog -RedirectStandardError $errLog -PassThru -WindowStyle Hidden
    "$($proc.Id)" | Set-Content (Join-Path $LogsDir "$($svc.Name).pid")
    Write-Host "  [STARTED] $($svc.Name) (PID $($proc.Id), Port $($svc.Port))" -ForegroundColor Green
    Start-Sleep -Seconds $svc.Wait
}

Write-Host "Starting React Frontend (Vite on port 5173 -> Gateway $GatewayPort)..." -ForegroundColor Cyan
$env:VITE_PROXY_TARGET = "http://localhost:$GatewayPort"
$feOut = Join-Path $LogsDir "frontend.out.log"
$feErr = Join-Path $LogsDir "frontend.err.log"
$feProc = Start-Process -FilePath "npm.cmd" -ArgumentList "run", "dev" `
    -WorkingDirectory (Join-Path $Root "frontend") `
    -RedirectStandardOutput $feOut -RedirectStandardError $feErr -PassThru -WindowStyle Hidden
"$($feProc.Id)" | Set-Content (Join-Path $LogsDir "frontend.pid")

Write-Host ""
Write-Host "ExamSphere is launching!" -ForegroundColor Green
Write-Host "  Frontend:       http://localhost:5173"
Write-Host "  API Gateway:    http://localhost:$GatewayPort"
Write-Host "  Eureka Console: http://localhost:8761"
Write-Host "  Logs folder:    $LogsDir"
Write-Host "Run .\stop-all.ps1 to stop all services."
