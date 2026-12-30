# Starts a dedicated MySQL 8 instance on loopback for the Final Clothing demo.
# Run this script in the same PowerShell window as Maven.
param(
    [string]$MySqlBin = "$env:ProgramFiles\MySQL\MySQL Server 8.0\bin",
    [int]$Port = 13327,
    [string]$StateDir = "$env:LOCALAPPDATA\FinalClothing\demo-db"
)
$ErrorActionPreference = 'Stop'
$server = Join-Path $MySqlBin 'mysqld.exe'
$client = Join-Path $MySqlBin 'mysql.exe'
$seed = Join-Path $PSScriptRoot '..\database\create_database_final_clothing.sql'
if (!(Test-Path $server) -or !(Test-Path $client)) { throw 'Install MySQL Server 8 or provide -MySqlBin.' }
$null = New-Item -ItemType Directory -Path $StateDir -Force
$data = Join-Path $StateDir 'data'
$keyFile = Join-Path $StateDir 'user.xml'
$init = Join-Path $StateDir 'first-start.sql'
$marker = Join-Path $StateDir 'seeded'
$listener = Get-NetTCPConnection -LocalPort $Port -State Listen -ErrorAction SilentlyContinue | Select-Object -First 1
if ($listener) {
    $owner = Get-CimInstance Win32_Process -Filter "ProcessId=$($listener.OwningProcess)"
    if ($owner.Name -ne 'mysqld.exe' -or !$owner.CommandLine -or !$owner.CommandLine.Contains($data)) {
        throw "Port $Port is already in use. Choose a free port and a separate -StateDir."
    }
}
if (!(Test-Path $keyFile)) {
    if (Test-Path $data) { throw "A database already exists in $StateDir without its saved login. Choose a new -StateDir." }
    $appPassword = [Guid]::NewGuid().ToString('N') + [Guid]::NewGuid().ToString('N')
    $login = [PSCredential]::new('final_demo',(ConvertTo-SecureString $appPassword -AsPlainText -Force))
    $login | Export-Clixml $keyFile
}
$login = Import-Clixml $keyFile
$appPassword = $login.GetNetworkCredential().Password
if (!(Test-Path (Join-Path $data 'mysql'))) {
    & $server --no-defaults --initialize-insecure "--datadir=$data" --console *> (Join-Path $StateDir 'initialize.log')
    if ($LASTEXITCODE) { throw "MySQL initialization failed. See $StateDir\initialize.log." }
}
if (!$listener) {
    $arguments = @('--no-defaults', "--datadir=""$data""", '--bind-address=127.0.0.1', "--port=$Port", '--mysqlx=OFF', '--skip-log-bin')
    if (!(Test-Path $marker)) {
        $rootPassword = [Guid]::NewGuid().ToString('N') + [Guid]::NewGuid().ToString('N')
        @(
            "ALTER USER 'root'@'localhost' IDENTIFIED BY '$rootPassword';",
            'CREATE DATABASE IF NOT EXISTS clothingstore;',
            "CREATE USER IF NOT EXISTS 'final_demo'@'localhost' IDENTIFIED BY '$appPassword';",
            "GRANT ALL ON clothingstore.* TO 'final_demo'@'localhost';"
        ) | Set-Content $init -Encoding ascii
        $arguments += "--init-file=""$init"""
    }
    Start-Process $server -ArgumentList $arguments -WindowStyle Hidden | Out-Null
}
$oldPassword = $env:MYSQL_PWD
try {
    $env:MYSQL_PWD = $appPassword
    $connection = @('--no-defaults','--protocol=tcp','-h127.0.0.1',"-P$Port",'-ufinal_demo','--connect-timeout=2','--batch','--skip-column-names')
    $ready = $false
    for ($attempt = 0; $attempt -lt 50; $attempt++) {
        $null = & $client @connection -e 'SELECT 1' 2>$null
        if ($LASTEXITCODE -eq 0) { $ready = $true; break }
        Start-Sleep -Milliseconds 500
    }
    if (!$ready) { throw "The demo database did not become available. Check the .err log in $data." }
    if (Test-Path $init) { Remove-Item -LiteralPath $init }
    if (!(Test-Path $marker)) {
        $tables = & $client @connection -e "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='clothingstore'"
        if ([int]$tables -ne 0) { throw 'This demo schema already contains tables. Choose a new -StateDir and port for a fresh demo.' }
        $sql = Get-Content -Raw $seed
        $sql = $sql -replace '(?im)^\s*USE sys;\s*$','' -replace '(?im)^\s*DROP DATABASE IF EXISTS clothingstore;\s*$',''
        $sql | & $client @connection --default-character-set=utf8mb4 clothingstore
        if ($LASTEXITCODE) { throw 'Import failed. The previous demo data is available for inspection.' }
        'ready' | Set-Content $marker
    }
    $fashionMarker = Join-Path $StateDir 'final-fashion-v2'
    if (!(Test-Path $fashionMarker)) {
        $fashionUpdate = Join-Path $PSScriptRoot '..\database\update_final_clothing_catalog.sql'
        Get-Content -Raw $fashionUpdate | & $client @connection --default-character-set=utf8mb4 clothingstore
        if ($LASTEXITCODE) { throw 'Final Fashion catalog update failed.' }
        'ready' | Set-Content $fashionMarker
    }
} finally { $env:MYSQL_PWD = $oldPassword }
$env:DB_NAME='clothingstore'
$env:DB_USERNAME='final_demo'
$env:DB_PASSWORD=$appPassword
$env:DB_PORT=[string]$Port
Write-Host "Final Clothing demo database ready on localhost:$Port. This PowerShell session can now run Maven."
