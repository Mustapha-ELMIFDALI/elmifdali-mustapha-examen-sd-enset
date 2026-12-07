# Lance Axon Server (docker) puis tous les micro-services en local
$root = Split-Path $PSScriptRoot -Parent
New-Item -ItemType Directory -Force "$root\.run" | Out-Null

docker start axonserver 2>$null
if ($LASTEXITCODE -ne 0) {
    docker run -d --name axonserver -p 8024:8024 -p 8124:8124 `
        -e AXONIQ_AXONSERVER_STANDALONE=true -e AXONIQ_AXONSERVER_DEVMODE_ENABLED=true `
        axoniq/axonserver:latest-jdk-17
}

$services = @(
    @{ name = "discovery-service"; wait = 15 },
    @{ name = "config-service"; wait = 15 },
    @{ name = "beneficiary-service"; wait = 5 },
    @{ name = "transfer-service"; wait = 25 },
    @{ name = "chat-bot-service"; wait = 5 },
    @{ name = "gateway-service"; wait = 0 }
)
foreach ($s in $services) {
    $n = $s.name
    $p = Start-Process java -ArgumentList "-jar", "$root\$n\target\$n-1.0.0.jar" -WorkingDirectory "$root\$n" `
        -RedirectStandardOutput "$root\.run\$n.log" -RedirectStandardError "$root\.run\$n.err.log" -PassThru -WindowStyle Hidden
    Set-Content "$root\.run\$n.pid" $p.Id
    Write-Host "$n demarre (pid $($p.Id))"
    Start-Sleep $s.wait
}
Write-Host "Frontend : cd frontend ; npm start"
