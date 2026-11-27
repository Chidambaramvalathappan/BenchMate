param(
    [string]$s4Serial = "08ebe4e5"
)

$adb = "F:\Android\SDK\platform-tools\adb.exe"

Write-Host "Checking for connected Samsung Galaxy S4 Mini ($s4Serial)..."
$devices = & $adb devices -l

if ($devices -match $s4Serial) {
    Write-Host "S4 Mini detected! Deploying database..." -ForegroundColor Green
    & $adb -s $s4Serial push "deploy_payload/benchmate.db" "/data/local/tmp/benchmate.db"
    & $adb -s $s4Serial shell "chmod 777 /data/local/tmp/benchmate.db"
    & $adb -s $s4Serial shell "run-as com.chida.benchmate cp /data/local/tmp/benchmate.db databases/benchmate.db"
    & $adb -s $s4Serial shell "run-as com.chida.benchmate rm -f databases/benchmate.db-journal databases/benchmate.db-wal"
    & $adb -s $s4Serial shell "am force-stop com.chida.benchmate"
    & $adb -s $s4Serial shell "am start -n com.chida.benchmate/.activity.MainActivity"
    Write-Host "Database successfully deployed to Samsung Galaxy S4 Mini ($s4Serial)!" -ForegroundColor Green
} else {
    Write-Host "S4 Mini ($s4Serial) is currently not connected via USB." -ForegroundColor Yellow
    Write-Host "Connect your S4 Mini and run: .\deploy_to_s4mini.ps1" -ForegroundColor Cyan
}

