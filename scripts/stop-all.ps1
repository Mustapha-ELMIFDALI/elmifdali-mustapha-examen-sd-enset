# Arrete les micro-services lances par start-all.ps1
$root = Split-Path $PSScriptRoot -Parent
Get-ChildItem "$root\.run\*.pid" -ErrorAction SilentlyContinue | ForEach-Object {
    $id = Get-Content $_
    Stop-Process -Id $id -Force -ErrorAction SilentlyContinue
    Remove-Item $_
    Write-Host "arrete : $($_.BaseName)"
}
docker stop axonserver 2>$null | Out-Null
