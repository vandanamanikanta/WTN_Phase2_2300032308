$Root = Split-Path -Parent $MyInvocation.MyCommand.Path
$LogsDir = Join-Path $Root "logs"

if (-not (Test-Path $LogsDir)) {
    Write-Host "No running service PID files found." -ForegroundColor Yellow
    exit 0
}

Get-ChildItem $LogsDir -Filter "*.pid" | ForEach-Object {
    $pidVal = Get-Content $_.FullName -ErrorAction SilentlyContinue
    $name = $_.BaseName
    if ($pidVal) {
        try {
            Stop-Process -Id ([int]$pidVal) -Force -ErrorAction Stop
            Write-Host "  [STOPPED] $name (PID $pidVal)" -ForegroundColor Green
        } catch {
            Write-Host "  [SKIP] $name (PID $pidVal already stopped)" -ForegroundColor DarkGray
        }
    }
    Remove-Item $_.FullName -Force -ErrorAction SilentlyContinue
}
