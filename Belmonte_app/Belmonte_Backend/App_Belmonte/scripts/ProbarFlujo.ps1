# Prueba de integración a través del Gateway: requiere Docker y datos DEV.
param(
  [string]$BaseUrl = "http://localhost:8080",
  [string]$Password = ""
)
$ErrorActionPreference = "Stop"
if ([string]::IsNullOrWhiteSpace($Password)) {
  $secure = Read-Host "Clave de cuentas demostración (BELMONTE_SEED_PASSWORD)" -AsSecureString
  $ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
  try { $Password = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr) }
  finally { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr) }
}
function Json($value) { return ConvertTo-Json -InputObject $value -Depth 8 -Compress }
function PostJson($url,$token,$body) {
  $headers = @{}
  if($token) {$headers.Authorization = "Bearer $token"}
  return Invoke-RestMethod -Method Post -Uri "$BaseUrl$url" -Headers $headers -ContentType 'application/json' -Body (Json $body)
}
function GetJwt($mail) {
  return (PostJson '/api/auth/login' '' @{correo=$mail;password=$Password}).token
}
$sol = GetJwt 'solicitante@belmonte.local'
$adm = GetJwt 'administrador@belmonte.local'
$con = GetJwt 'conductor@belmonte.local'
Write-Host 'OK: JWT de 3 roles obtenidos'
$authSol = @{ Authorization = "Bearer $sol" }
$authAdm = @{ Authorization = "Bearer $adm" }
$authCon = @{ Authorization = "Bearer $con" }
$usuarios = Invoke-RestMethod "$BaseUrl/api/usuarios/conductores" -Headers $authAdm
$conductor = $usuarios | Where-Object correo -eq 'conductor@belmonte.local' | Select-Object -First 1
if(-not $conductor) {throw 'Conductor de demostración no encontrado'}
$fecha = Get-Date -Format 'yyyy-MM-dd'
$viaje = PostJson '/api/traslados' $sol @{
  pasajero='Pasajero de prueba E3';fecha=$fecha;hora='12:00';origen='Santiago Centro';destino='Aeropuerto SCL';
  numeroVuelo='TEST-E3';latitudOrigen=-33.4489;longitudOrigen=-70.6693;latitudDestino=-33.3930;longitudDestino=-70.7858
}
if($viaje.estado -ne 'PENDIENTE') {throw 'Estado inicial incorrecto'}
$id = $viaje.id
$asignado = Invoke-RestMethod -Method Put -Uri "$BaseUrl/api/traslados/$id/asignacion" -Headers $authAdm -ContentType 'application/json' -Body (Json @{ conductorId = $conductor.id })
if($asignado.estado -ne 'ASIGNADO') {throw 'No se asignó el traslado'}
$iniciado = PostJson "/api/traslados/$id/iniciar" $con @{}
if($iniciado.estado -ne 'EN_CURSO') {throw 'No se inició el traslado'}
$codigo = Invoke-RestMethod "$BaseUrl/api/traslados/$id/codigo-qr" -Headers $authSol
if(-not $codigo.codigo) {throw 'No se obtuvo QR'}
$validado = PostJson '/api/qr/validaciones' $con @{ solicitudId = $id; codigo = $codigo.codigo }
$terminado = PostJson "/api/traslados/$id/finalizar" $con @{}
if($terminado.estado -ne 'FINALIZADO') {throw 'No se finalizó el traslado'}
$historial = Invoke-RestMethod "$BaseUrl/api/traslados/$id/historial" -Headers $authAdm
if(@($historial).Count -lt 4) {throw "Historial incompleto: $(@($historial).Count) registros"}
if($null -eq $terminado.latitudOrigen -or $null -eq $terminado.latitudDestino) {throw 'Faltan coordenadas en DTO'}
Write-Host "OK: flujo PENDIENTE → ASIGNADO → EN_CURSO → FINALIZADO · viaje $id" -ForegroundColor Green
Write-Host 'OK: QR registrado en ms-qr, historial completo y coordenadas retornadas' -ForegroundColor Green
