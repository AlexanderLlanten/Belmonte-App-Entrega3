param([string]$BaseUrl='http://localhost:8080',[int]$Intentos=30)
$ErrorActionPreference='Stop'
for($i=1;$i -le $Intentos;$i++) {
  try {
    $health=Invoke-RestMethod "$BaseUrl/actuator/health" -TimeoutSec 3
    if($health.status -eq 'UP') {
      # Login inválido debe alcanzar ms-usuarios y devolver 401, no 502/503.
      try { Invoke-RestMethod "$BaseUrl/api/auth/login" -Method Post -ContentType application/json -Body '{"correo":"health@example.test","password":"invalid-health-check"}' -TimeoutSec 3 | Out-Null }
      catch {
        if([int]$_.Exception.Response.StatusCode -eq 401) { Write-Host 'Gateway y autenticación disponibles.'; exit 0 }
      }
    }
  } catch {}
  Start-Sleep -Seconds 2
}
throw 'El Gateway o ms-usuarios todavía no está disponible. Revisa docker compose ps y logs.'
