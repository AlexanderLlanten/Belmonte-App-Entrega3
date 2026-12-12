param([switch]$ConDatosDemo)
$ErrorActionPreference = 'Stop'
Push-Location (Split-Path $PSScriptRoot -Parent)
try {
  if (Test-Path -LiteralPath '.env') { throw '.env ya existe. No se sobrescribe. Conserva tus credenciales.' }
  $pub = Test-Path -LiteralPath '.secrets/jwt-public.pem'
  $priv = Test-Path -LiteralPath '.secrets/jwt-private.pem'
  if ($pub -xor $priv) { throw 'Hay un par JWT incompleto. Restablece el par antes de continuar.' }
  if (!$pub) {
    & java scripts/GenerarClaves.java
    if ($LASTEXITCODE -ne 0) { throw 'No se generaron las claves JWT.' }
  }
  function NuevaClave {
    $bytes = New-Object byte[] 32
    $rng = [Security.Cryptography.RandomNumberGenerator]::Create()
    try { $rng.GetBytes($bytes) } finally { $rng.Dispose() }
    return [Convert]::ToBase64String($bytes)
  }
  $seed = 'false'
  $password = ''
  if ($ConDatosDemo) { $seed = 'true'; $password = '0123456789' }
  $content = @"
PG_USUARIOS_PASS=$(NuevaClave)
PG_TRASLADOS_PASS=$(NuevaClave)
PG_QR_PASS=$(NuevaClave)
SPRING_PROFILES_ACTIVE=dev
BELMONTE_SEED_USERS=$seed
BELMONTE_SEED_PASSWORD=$password
"@
  [IO.File]::WriteAllText((Join-Path (Get-Location) '.env'), $content, [Text.UTF8Encoding]::new($false))
  Write-Host 'Entorno creado. Las contraseñas están en .env; no se muestran en consola.'
  if ($ConDatosDemo) { Write-Host 'Tres roles demo habilitados. Consulta BELMONTE_SEED_PASSWORD en tu .env para iniciar sesión.' }
} finally { Pop-Location }