$ErrorActionPreference='Stop'
Push-Location (Split-Path $PSScriptRoot -Parent)
$previous=@{}
try {
  & docker compose -f docker-compose.test.yml up -d --wait
  if($LASTEXITCODE -ne 0) { throw 'No se iniciaron las bases exclusivas de prueba. Comprueba el puerto 55439.' }
  $vars=@{BELMONTE_POSTGRES_IT='true';BELMONTE_TEST_USER='belmonte_test';BELMONTE_TEST_PASSWORD=''}
  foreach($svc in @('usuarios','traslados','qr')) { $vars['BELMONTE_TEST_URL_'+$svc.ToUpper()]="jdbc:postgresql://127.0.0.1:55439/belmonte_${svc}_test" }
  foreach($key in $vars.Keys) { $previous[$key]=[Environment]::GetEnvironmentVariable($key,'Process'); [Environment]::SetEnvironmentVariable($key,$vars[$key],'Process') }
  & mvn -B verify
  if($LASTEXITCODE -ne 0) { throw 'Las pruebas no finalizaron correctamente.' }
} finally {
  foreach($key in $previous.Keys) { [Environment]::SetEnvironmentVariable($key,$previous[$key],'Process') }
  # No detener otros proyectos ni borrar volúmenes. Solo el fixture de este archivo.
  & docker compose -f docker-compose.test.yml stop
  Pop-Location
}
